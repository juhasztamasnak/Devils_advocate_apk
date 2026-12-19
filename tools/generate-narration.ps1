param(
    [string]$VoiceId,
    [string]$Model = 'eleven_flash_v2_5',
    [switch]$Sample,
    [ValidateRange(1,3)][int]$SampleCount = 3,
    [switch]$Plan
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$deck = [IO.File]::ReadAllText("$root/android/src/hu/ordogugyvedje/jatek/Deck.java")
$cards = @([regex]::Matches($deck, 'new Card\(\w+,\s*("(?:\\.|[^"\\])*")\)') | ForEach-Object {
    ConvertFrom-Json -InputObject $_.Groups[1].Value
})
if ($cards.Count -eq 0) { throw 'No cards found.' }
function Get-Hash([string]$value) {
    $sha = [Security.Cryptography.SHA256]::Create()
    try { return ([BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($value)))).Replace('-', '').ToLowerInvariant() }
    finally { $sha.Dispose() }
}
$assets = "$root/android/assets/narration"
$metadata = "$root/android/narration-settings.json"
$count = 0
$characters = 0
foreach ($card in $cards) {
    if (-not (Test-Path "$assets/$(Get-Hash $card).mp3")) { $count++; $characters += $card.Length }
}
Write-Host "Cards: $($cards.Count); missing audio: $count; missing characters: $characters"
if ($Plan) { return }
if (-not $VoiceId) { throw 'Specify -VoiceId with the chosen ElevenLabs voice ID.' }
if ($VoiceId -notmatch '^[A-Za-z0-9_-]+$') { throw 'Invalid voice ID.' }
$key = $env:ELEVENLABS_API_KEY
if (-not $key) {
    $secret = Read-Host 'ElevenLabs API key' -AsSecureString
    $key = [Net.NetworkCredential]::new('', $secret).Password
}
if (-not $key) { throw 'No API key.' }
# Windows PowerShell may reuse a connection that the server has already closed.
[Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12
$format = 'mp3_44100_128'
$settings = [ordered]@{ voice_id = $VoiceId; model_id = $Model; output_format = $format; language_code = 'hu'; voice_profile = 'dramatic-v1' }
$output = $assets
if ($Sample) {
    $output = "$root/dist/narrator-samples/$VoiceId-$Model-dramatic-v1"
    $cards = @(@($cards[0], $cards[8], $cards[20]) | Select-Object -First $SampleCount)
} else {
    if (Test-Path $metadata) {
        $old = Get-Content -Raw -Encoding UTF8 $metadata | ConvertFrom-Json
        foreach ($field in $settings.Keys) {
            if ($old.$field -ne $settings[$field]) { throw 'Voice/model changed. Move the old audio and narration-settings.json aside first.' }
        }
    } elseif (Test-Path "$assets/*.mp3") {
        throw 'Existing audio without provenance; move it aside before generating.'
    }
    $settings | ConvertTo-Json | Set-Content -Encoding UTF8 $metadata
}
New-Item -ItemType Directory -Force $output | Out-Null
$i = 0
foreach ($card in $cards) {
    $i++
    $file = "$output/$(Get-Hash $card).mp3"
    if (Test-Path $file) { continue }
    if (-not $Sample) {
        $sampleFile = "$root/dist/narrator-samples/$VoiceId-$Model-dramatic-v1/$(Get-Hash $card).mp3"
        if ((Test-Path $sampleFile) -and (Get-Item $sampleFile).Length -ge 256) {
            Copy-Item -LiteralPath $sampleFile -Destination $file
            Write-Host "$i/$($cards.Count) reused approved sample"
            continue
        }
    }
    $partial = "$file.part"
    $payload = @{ text = $card; model_id = $Model; language_code = 'hu'; apply_text_normalization = 'on';
        voice_settings = @{ stability = 0.55; similarity_boost = 0.75; speed = 0.9 } }
    $body = $payload | ConvertTo-Json -Depth 5 -Compress
    $maxAttempts = 5
    for ($attempt=1; $attempt -le $maxAttempts; $attempt++) {
        try {
            Invoke-WebRequest -Method Post -Uri "https://api.elevenlabs.io/v1/text-to-speech/${VoiceId}?output_format=$format" -Headers @{ 'xi-api-key' = $key; Accept = 'audio/mpeg' } -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($body)) -OutFile $partial -UseBasicParsing -DisableKeepAlive -TimeoutSec 90
            if ((Get-Item -LiteralPath $partial).Length -lt 256) { throw 'Audio response too short.' }
            break
        } catch {
            if (Test-Path -LiteralPath $partial) { Remove-Item -LiteralPath $partial }
            $status = $null
            $retryAfter = 0
            $response = $_.Exception.Response
            if ($null -ne $response) {
                try { $status = [int]$response.StatusCode } catch { }
                try { $retryAfter = [int]$response.Headers['Retry-After'] } catch { }
            }
            $retryable = ($null -eq $status) -or ($status -in 408, 425, 429, 500, 502, 503, 504)
            if (-not $retryable -or $attempt -eq $maxAttempts) {
                throw "Audio generation interrupted at card $i. Use resume option 5. $($_.Exception.Message)"
            }
            $delay = [Math]::Max([Math]::Min(60, [Math]::Pow(2, $attempt)), [Math]::Min(120, $retryAfter))
            Write-Warning "Card $i/$($cards.Count): connection/API error; retry $($attempt+1)/$maxAttempts in $delay seconds. $($_.Exception.Message)"
            Start-Sleep -Seconds $delay
        }
    }
    Move-Item -LiteralPath $partial -Destination $file
    Write-Host "$i/$($cards.Count) generated"
    Start-Sleep -Milliseconds 250
}