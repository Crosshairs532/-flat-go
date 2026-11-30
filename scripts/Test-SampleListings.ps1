param(
    [uri] $Url,
    [string] $Path = (Join-Path $PSScriptRoot '../data/sample-listings.json')
)

$ErrorActionPreference = 'Stop'

if ($Url) {
    if ($Url.Scheme -ne 'https') {
        throw 'Use the HTTPS link to the raw JSON file.'
    }
    $json = (Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 20).Content
} else {
    $json = Get-Content -LiteralPath $Path -Raw
}

$feed = ConvertFrom-Json -InputObject $json
if ($feed.schemaVersion -ne 1 -or $feed.listings -isnot [array] -or $feed.listings.Count -eq 0) {
    throw 'Expected schemaVersion 1 and a nonempty listings array.'
}

$listingIds = @{}
foreach ($listing in $feed.listings) {
    if ([string]::IsNullOrWhiteSpace($listing.id) -or $listingIds.ContainsKey($listing.id)) {
        throw 'Each listing needs a unique ID.'
    }
    $listingIds.Add($listing.id, $true)

    if ([string]::IsNullOrWhiteSpace($listing.title) -or
        [string]::IsNullOrWhiteSpace($listing.area) -or
        $listing.monthlyRentBdt -le 0 -or
        $null -eq $listing.latitude -or $listing.latitude -lt -90 -or $listing.latitude -gt 90 -or
        $null -eq $listing.longitude -or $listing.longitude -lt -180 -or $listing.longitude -gt 180) {
        throw "Invalid title, area, rent or coordinates for '$($listing.id)'."
    }

    Write-Output "$($listing.id) | $($listing.title) | $($listing.area) | BDT $($listing.monthlyRentBdt)/month"
}

Write-Output "Parsed $($feed.listings.Count) sample listing(s)."

