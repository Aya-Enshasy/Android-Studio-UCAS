[CmdletBinding()]
param(
    [string]$CatalogPath,
    [string]$DownloadDirectory,
    [switch]$IncludeApkAnalyzer
)

$ErrorActionPreference = 'Stop'
$catalogUrl = 'https://addons.appdevforall.org/v2/catalog.json'
$baseVersion = [version]'26.49'
$targets = [ordered]@{
    'layout-editor' = 'org.appdevforall.codeonthego.layouteditor'
    'jetpack-compose-preview' = 'org.appdevforall.composepreview'
    'jvm-tools' = 'com.appdevforall.jvm.plugin'
}
if ($IncludeApkAnalyzer) {
    $targets['apk-analyzer'] = 'com.example.apkanalyzer'
}

if ($CatalogPath) {
    $catalog = Get-Content -LiteralPath $CatalogPath -Raw | ConvertFrom-Json
} else {
    $catalog = Invoke-RestMethod -Uri $catalogUrl -TimeoutSec 45
}
if ($catalog.schemaVersion -ne 2) {
    throw 'Expected the official add-ons catalog v2.'
}

function Save-VerifiedArtifact {
    param($Item, [string]$Name, [string]$CatalogDirectory, [string]$Destination)

    $uri = [uri]$Item.url
    if ($uri.Scheme -ne 'https' -or $uri.Host -ne 'addons.appdevforall.org' -or
        $uri.AbsolutePath -ne "/$CatalogDirectory/$Name" -or $Item.sha256 -notmatch '^[0-9a-f]{64}$' -or
        [long]$Item.size -le 0) {
        throw "Unexpected catalog metadata for $Name."
    }
    if ($DownloadDirectory) {
        Copy-Item -LiteralPath (Join-Path $DownloadDirectory $Name) -Destination $Destination
    } else {
        Invoke-WebRequest -Uri $uri -OutFile $Destination -TimeoutSec 180 -UseBasicParsing
    }
    if ((Get-Item -LiteralPath $Destination).Length -ne [long]$Item.size -or
        (Get-FileHash -LiteralPath $Destination -Algorithm SHA256).Hash -ne $Item.sha256) {
        throw "Integrity check failed for $Name."
    }
}

$working = Join-Path $PSScriptRoot 'build/ucas-addons'
$staging = Join-Path $working ([guid]::NewGuid().ToString('N'))
$sourceDir = Join-Path $staging 'source'
New-Item -ItemType Directory -Path $sourceDir -Force | Out-Null
$receipt = foreach ($slug in $targets.Keys) {
    $matchesForSlug = @($catalog.addons | Where-Object { $_.type -eq 'plugin' -and $_.slug -ceq $slug })
    if ($matchesForSlug.Count -ne 1) {
        throw "The official catalog has no unique published package for $slug."
    }
    $entry = $matchesForSlug[0]
    if ($entry.addonId -cne $targets[$slug] -or $entry.origin -ne 'appdevforall' -or
        $entry.license -notin @('AGPL-3.0-or-later', 'GPL-3.0-or-later', 'GPL-3.0-only')) {
        throw "Identity or license metadata changed for $slug. Review the publisher's source before bundling."
    }
    if ([version]$entry.minAppVersion -gt $baseVersion) {
        throw "$slug requires Code on the Go $($entry.minAppVersion) or later."
    }
    if (-not $entry.sourceTarball) {
        throw "The catalog does not identify corresponding source for $slug."
    }

    $packageName = "$slug.cgp"
    $sourceName = "$slug-src.tar.gz"
    Save-VerifiedArtifact -Item $entry.download -Name $packageName -CatalogDirectory dl -Destination (Join-Path $staging $packageName)
    Save-VerifiedArtifact -Item $entry.sourceTarball -Name $sourceName -CatalogDirectory src -Destination (Join-Path $sourceDir $sourceName)
    $entry
}

$assetDir = Join-Path $PSScriptRoot 'app/src/main/assets/ucas-addons'
New-Item -ItemType Directory -Path $assetDir -Force | Out-Null
foreach ($entry in $receipt) {
    $packageName = "$($entry.slug).cgp"
    Copy-Item -LiteralPath (Join-Path $staging $packageName) -Destination (Join-Path $assetDir $packageName) -Force
}
$receipt | ConvertTo-Json -Depth 12 | Set-Content -LiteralPath (Join-Path $staging 'plugin-provenance.json') -Encoding utf8
Write-Output "Verified $($targets.Count) packages. Corresponding sources and provenance: $staging"
