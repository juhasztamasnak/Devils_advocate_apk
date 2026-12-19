$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$generator = Join-Path $PSScriptRoot 'generate-narration.ps1'
$priorKey = $env:ELEVENLABS_API_KEY
try {
    & $generator -Plan
    if (-not $env:ELEVENLABS_API_KEY) {
        $secret = Read-Host 'ElevenLabs API key (hidden; not saved)' -AsSecureString
        $env:ELEVENLABS_API_KEY = [Net.NetworkCredential]::new('', $secret).Password
    }
    if (-not $env:ELEVENLABS_API_KEY) { throw 'No API key.' }
    $voices = @(
        [pscustomobject]@{ Name='Sawyer - Midnight Storyteller'; Id='8dEUmyPMdDdK91vboYih' },
        [pscustomobject]@{ Name='Wyatt - Seasoned Mentor'; Id='FrS6cKLB1wg4WYgPa9GW' },
        [pscustomobject]@{ Name='Finley - Articulate Anchor'; Id='fnYMz3F5gMEDGMWcH1ex' }
    )
    Write-Host 'Selected narrator: M336tBVZHWWiWb4R54ui (Enter = this voice)'
    Write-Host 'Default voice candidates:'
    for ($i=0; $i -lt $voices.Count; $i++) { Write-Host "$($i+1). $($voices[$i].Name)" }
    Write-Host '4. My own ElevenLabs voice ID (recommended if it is native Hungarian)'
    Write-Host '5. Resume previously approved generation'
    Write-Host '6. Preview the three default voices'
    $choice = Read-Host 'Press Enter for selected narrator, or choose 1-6'
    $chosen = $null
    if ($choice -eq '5') {
        $metadata = Join-Path $root 'android/narration-settings.json'
        if (-not (Test-Path $metadata)) { throw 'No previous generation found.' }
        $old = Get-Content -Raw -Encoding UTF8 $metadata | ConvertFrom-Json
        $chosen = $old.voice_id
    } elseif ($choice -eq '6') {
        foreach ($voice in $voices) {
            Write-Host "Generating sample: $($voice.Name)"
            try { & $generator -VoiceId $voice.Id -Sample }
            catch { Write-Warning "Sample for $($voice.Name) failed: $($_.Exception.Message)" }
        }
        Write-Host 'Listen to the three subfolders in dist/narrator-samples:'
        Start-Process explorer.exe -ArgumentList ('"' + (Join-Path $root 'dist/narrator-samples') + '"')
        for ($i=0; $i -lt $voices.Count; $i++) { Write-Host "$($i+1). $($voices[$i].Name) - $($voices[$i].Id)" }
        $selection = Read-Host 'Choose 1-3 after listening, or press Enter to exit'
        if ($selection -notmatch '^[1-3]$') { return }
        $chosen = $voices[([int]$selection)-1].Id
        $sampleDir = Join-Path $root "dist/narrator-samples/$chosen-eleven_flash_v2_5-dramatic-v1"
        if (@(Get-ChildItem -LiteralPath $sampleDir -Filter '*.mp3' -ErrorAction SilentlyContinue).Count -ne 3) { throw 'This voice has no complete sample set.' }
    } else {
        if ([string]::IsNullOrWhiteSpace($choice)) { $chosen = 'M336tBVZHWWiWb4R54ui' }
        elseif ($choice -eq '4') { $chosen = (Read-Host 'Voice ID from your ElevenLabs account').Trim() }
        elseif ($choice -match '^[1-3]$') { $chosen = $voices[([int]$choice)-1].Id }
        else { return }
        & $generator -VoiceId $chosen -Sample
        $sampleDir = Join-Path $root "dist/narrator-samples/$chosen-eleven_flash_v2_5-dramatic-v1"
        Start-Process explorer.exe -ArgumentList ('"' + $sampleDir + '"')
    }
    Write-Host 'Full generation will use the selected voice for all 330 statements.'
    Write-Host 'Only missing files will be requested; this consumes ElevenLabs credits.'
    if ((Read-Host 'Approve the voice and generation? Type IGEN to continue') -ne 'IGEN') { return }
    & $generator -VoiceId $chosen
    $audio = @(Get-ChildItem -LiteralPath (Join-Path $root 'android/assets/narration') -Filter '*.mp3')
    if ($audio.Count -ne 330) { throw "Expected 330 audio clips, got $($audio.Count)." }
    Write-Host 'All 330 audio clips are ready. Building the APK...'
    $keyStore = Join-Path (Split-Path $root -Parent) '.debug-signing.p12'
    if (-not (Test-Path $keyStore)) { throw 'Original APK signing key missing. Build stopped to avoid incompatible updates.' }
    & (Join-Path $root 'build-android.ps1') -KeyStore $keyStore
    if ($LASTEXITCODE -ne 0) { throw 'APK build failed.' }
    Write-Host 'DONE. The narrated Sprint 4 APK is in dist.'
} finally {
    $env:ELEVENLABS_API_KEY = $priorKey
}
