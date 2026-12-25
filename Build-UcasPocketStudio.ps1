[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$SdkPath,
    [Parameter(Mandatory)][string]$JavaHome,
    [string]$GradlePath,
    [ValidateSet('Debug', 'Release', 'Bundle')][string]$Artifact = 'Debug',
    [switch]$Offline
)

$ErrorActionPreference = 'Stop'
$sdk = (Resolve-Path -LiteralPath $SdkPath).Path
$jdk = (Resolve-Path -LiteralPath $JavaHome).Path
if (!(Test-Path -LiteralPath (Join-Path $sdk 'platforms/android-36/android.jar') -PathType Leaf)) {
    throw 'Android SDK Platform 36 is required for Code on the Go 26.49.'
}
if (!(Test-Path -LiteralPath (Join-Path $jdk 'bin/javac.exe') -PathType Leaf)) {
    throw 'JavaHome must point to a JDK containing javac.exe.'
}
$gradle = if ($GradlePath) { (Resolve-Path -LiteralPath $GradlePath).Path } else { Join-Path $PSScriptRoot 'gradlew.bat' }
$task = @{
    'Debug' = ':app:assembleV8Debug'
    'Release' = ':app:assembleV8Release'
    'Bundle' = ':app:bundleV8Release'
}[$Artifact]

$env:JAVA_HOME = $jdk
$env:ANDROID_HOME = $sdk
$env:ANDROID_SDK_ROOT = $sdk
$arguments = @($task, '--no-daemon', '--max-workers=2', '--console=plain')
if ($Offline) { $arguments += '--offline' }

Push-Location -LiteralPath $PSScriptRoot
try {
    & $gradle @arguments
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed (exit $LASTEXITCODE)." }
} finally {
    Pop-Location
}
