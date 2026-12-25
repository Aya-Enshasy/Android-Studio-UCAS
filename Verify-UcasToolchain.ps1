# Check the UCAS reference input set without changing caches or fetching dependencies.
$ErrorActionPreference = 'Stop'
$issues = @()
foreach ($line in Get-Content -LiteralPath (Join-Path $PSScriptRoot 'audit/toolchain.sha256')) {
    $expected, $relative = $line -split '  ', 2
    $path = Join-Path $PSScriptRoot $relative
    if (!(Test-Path -LiteralPath $path -PathType Leaf)) { $issues += "Missing $relative"; continue }
    if ((Get-FileHash -Algorithm SHA256 -LiteralPath $path).Hash -ne $expected) {
        $issues += "Changed $relative"
    }
}
if ($issues.Count) { throw ($issues -join [Environment]::NewLine) }
Write-Output 'UCAS source catalog, Gradle wrapper configuration and tool inputs match the archived reference.'
