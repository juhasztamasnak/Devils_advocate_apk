param(
    [string]$Sdk = $(if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }),
    [string]$Java = $(if ($env:JAVA_HOME) { $env:JAVA_HOME } else { 'C:\Program Files\Android\Android Studio\jbr' }),
    [string]$Output = (Join-Path $PSScriptRoot 'dist\Ordog-Ugyvedje-Sprint-4-Narrator.apk'),
    [string]$KeyStore = (Join-Path $PSScriptRoot '.debug-signing.p12')
)

$ErrorActionPreference = 'Stop'
$tools = Join-Path $Sdk 'build-tools\35.0.0'
$androidJar = Join-Path $Sdk 'platforms\android-35\android.jar'
$env:JAVA_HOME = $Java
$outputPath = [IO.Path]::GetFullPath($Output)
$keyPath = [IO.Path]::GetFullPath($KeyStore)
$build = Join-Path ([IO.Path]::GetTempPath()) ('ordog-' + [Guid]::NewGuid().ToString('N'))

function Invoke-BuildTool([string]$Executable, [string[]]$Arguments) {
    & $Executable @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$Executable sikertelen (kilépési kód: $LASTEXITCODE)."
    }
}

try {
    foreach ($directory in @($build, "$build\classes", "$build\dex", [IO.Path]::GetDirectoryName($outputPath))) {
        New-Item -ItemType Directory -Force -Path $directory | Out-Null
    }
    $sources = Get-ChildItem (Join-Path $PSScriptRoot 'android\src') -Recurse -Filter '*.java'
    Invoke-BuildTool "$tools\aapt2.exe" @('compile', '--dir', "$PSScriptRoot\android\res", '-o', "$build\res.zip")
    Invoke-BuildTool "$tools\aapt2.exe" @('link', '-I', $androidJar, '--manifest', "$PSScriptRoot\android\AndroidManifest.xml",
        '-o', "$build\unsigned.apk", "$build\res.zip")
    Invoke-BuildTool "$Java\bin\javac.exe" (@('-encoding', 'UTF-8', '--release', '8', '-Xlint:-options', '-classpath',
        $androidJar, '-d', "$build\classes") + @($sources.FullName))
    $classes = Get-ChildItem "$build\classes" -Recurse -Filter '*.class'
    Invoke-BuildTool "$tools\d8.bat" (@('--min-api', '26', '--lib', $androidJar, '--output', "$build\dex") + @($classes.FullName))
    Add-Type -AssemblyName System.IO.Compression
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [IO.Compression.ZipFile]::Open("$build\unsigned.apk", [IO.Compression.ZipArchiveMode]::Update)
    try {
        $null = [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, "$build\dex\classes.dex", 'classes.dex')
    } finally {
        $archive.Dispose()
    }
    # Windows aapt2 uses backslashes in nested asset names. The Java ZIP tool
    # stores proper forward-slash names and uses ZIP method 0 for openFd().
    if (Test-Path -LiteralPath "$PSScriptRoot\android\assets") {
        Invoke-BuildTool "$Java\bin\jar.exe" @('--update', '--file', "$build\unsigned.apk", '--no-compress', '-C', "$PSScriptRoot\android", 'assets')
    }
    Invoke-BuildTool "$tools\zipalign.exe" @('-f', '4', "$build\unsigned.apk", "$build\aligned.apk")

    if (-not (Test-Path -LiteralPath $keyPath)) {
        Invoke-BuildTool "$Java\bin\keytool.exe" @('-genkeypair', '-keystore', $keyPath, '-alias', 'ordog-debug',
            '-storepass', 'android', '-keypass', 'android', '-keyalg', 'RSA', '-keysize', '2048', '-validity', '3650',
            '-dname', 'CN=Ordog Ugyvedje Debug')
    }
    Invoke-BuildTool "$tools\apksigner.bat" @('sign', '--ks', $keyPath, '--ks-key-alias', 'ordog-debug',
        '--ks-pass', 'pass:android', '--key-pass', 'pass:android', '--v4-signing-enabled', 'false',
        '--out', $outputPath, "$build\aligned.apk")
    Invoke-BuildTool "$tools\apksigner.bat" @('verify', '--verbose', $outputPath)
} finally {
    $expectedRoot = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
    if ($build.StartsWith($expectedRoot, [StringComparison]::OrdinalIgnoreCase) -and (Test-Path -LiteralPath $build)) {
        $resolvedBuild = (Resolve-Path -LiteralPath $build).ProviderPath
        if ($resolvedBuild.Equals($build, [StringComparison]::OrdinalIgnoreCase)) {
            Remove-Item -LiteralPath $resolvedBuild -Recurse -Force
        }
    }
}
