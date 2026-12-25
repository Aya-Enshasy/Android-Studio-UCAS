param(
    [Parameter(Mandatory = $true)][string]$ApkPath,
    [string]$ProjectPath = (Split-Path $PSScriptRoot -Parent)
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$toolsPath = Join-Path $ProjectPath 'app/build/outputs/assets/assets-arm64-v8a.zip'
$apk = [System.IO.Compression.ZipFile]::OpenRead((Resolve-Path -LiteralPath $ApkPath))
$tools = [System.IO.Compression.ZipFile]::OpenRead($toolsPath)
$results = [System.Collections.Generic.List[object]]::new()

function Get-EntryHash($Entry) {
    $stream = $Entry.Open()
    $hasher = [System.Security.Cryptography.SHA256]::Create()
    try {
        return [BitConverter]::ToString($hasher.ComputeHash($stream)).Replace('-', '').ToLowerInvariant()
    } finally {
        $hasher.Dispose()
        $stream.Dispose()
    }
}

try {
    foreach ($entry in $tools.Entries) {
        if ($entry.Name -eq '') { continue }
        $bundled = $apk.GetEntry('assets/ucas-tools/' + $entry.FullName)
        if (!$bundled -or $bundled.Length -ne $entry.Length) {
            throw "Missing or truncated integrated tool $($entry.FullName)"
        }
        $hash = Get-EntryHash $entry
        if ((Get-EntryHash $bundled) -ne $hash) {
            throw "Integrated tool hash mismatch $($entry.FullName)"
        }
        $results.Add([pscustomobject]@{file=$bundled.FullName; bytes=$bundled.Length; sha256=$hash})
    }
    $receiptPath = Join-Path $ProjectPath 'app/src/main/assets/ucas-addons/addon-provenance.json'
    $receipt = Get-Content -LiteralPath $receiptPath -Raw -Encoding UTF8 | ConvertFrom-Json
    foreach ($addon in $receipt.addons) {
        $entry = $apk.GetEntry("assets/ucas-addons/$($addon.slug).cgp")
        if (!$entry -or $entry.Length -ne $addon.download.size) {
            throw "Missing or truncated add-on $($addon.slug)"
        }
        $hash = Get-EntryHash $entry
        if ($hash -ne $addon.download.sha256) { throw "Add-on hash mismatch $($addon.slug)" }
        $results.Add([pscustomobject]@{file=$entry.FullName; bytes=$entry.Length; sha256=$hash})
    }
    foreach ($slug in @('layout-editor', 'jetpack-compose-preview', 'jvm-tools')) {
        if ($slug -notin $receipt.addons.slug) { throw "Required add-on missing $slug" }
    }
    $compiledInstallerFound = $false
    foreach ($entry in $apk.Entries | Where-Object { $_.FullName -match '^classes\d*\.dex$' }) {
        $stream = $entry.Open()
        $buffer = [IO.MemoryStream]::new()
        try {
            $stream.CopyTo($buffer)
            if ([Text.Encoding]::ASCII.GetString($buffer.ToArray()).Contains('assets/ucas-tools/')) {
                $compiledInstallerFound = $true
            }
        } finally {
            $buffer.Dispose()
            $stream.Dispose()
        }
    }
    if (!$compiledInstallerFound) { throw 'Integrated installer string absent from compiled DEX' }
    $results | ConvertTo-Json -Depth 5
} finally {
    $tools.Dispose()
    $apk.Dispose()
}
