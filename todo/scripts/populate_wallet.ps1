<#
  populate_wallet.ps1
  - Copies admin identity certificate and private key from Fabric test-network into the application `wallet/` directory
  - Optionally posts the certificate and private key to the running application's WalletController endpoint

  Usage examples:
    # Dry-run (prints what it will do):
    ./scripts/populate_wallet.ps1 -FabricSamplesPath "C:\fabric-samples" -WalletPath "wallet" -IdentityLabel admin

    # Execute copy only:
    ./scripts/populate_wallet.ps1 -FabricSamplesPath "C:\fabric-samples" -WalletPath "wallet" -IdentityLabel admin -Execute

    # Execute and POST to running app (WalletController must be active):
    ./scripts/populate_wallet.ps1 -FabricSamplesPath "C:\fabric-samples" -WalletPath "wallet" -IdentityLabel admin -Execute -UseRest -AppUrl "http://localhost:8080"
#>
param(
    [string]$FabricSamplesPath = "",
    [string]$WalletPath = "wallet",
    [string]$IdentityLabel = "admin",
    [switch]$Execute = $false,
    [switch]$UseRest = $false,
    [string]$AppUrl = "http://localhost:8080"
)

function Find-AdminPaths {
    param([string]$fs)
    $orgPath = Join-Path $fs 'test-network' | Join-Path -ChildPath 'organizations' | Join-Path -ChildPath 'peerOrganizations' | Join-Path -ChildPath 'org1.example.com'
    $userBase = Join-Path $orgPath 'users' | Join-Path -ChildPath 'Admin@org1.example.com' | Join-Path -ChildPath 'msp'
    $signcerts = Join-Path $userBase 'signcerts'
    $keystore = Join-Path $userBase 'keystore'
    return @{ signcerts = $signcerts; keystore = $keystore }
}

if (-not $FabricSamplesPath -or -not (Test-Path $FabricSamplesPath)) {
    Write-Host "Fabric samples path is required and must exist. Provide -FabricSamplesPath." -ForegroundColor Red
    exit 1
}

$paths = Find-AdminPaths -fs $FabricSamplesPath
$signcerts = $paths.signcerts
$keystore = $paths.keystore

if (-not (Test-Path $signcerts) -or -not (Test-Path $keystore)) {
    Write-Host "Could not find Admin certificate or keystore in expected location:" -ForegroundColor Red
    Write-Host "  Signcerts: $signcerts" -ForegroundColor Yellow
    Write-Host "  Keystore: $keystore" -ForegroundColor Yellow
    exit 1
}

# Find the first cert and key files
$certFile = Get-ChildItem -Path $signcerts -Filter *.pem -ErrorAction SilentlyContinue | Select-Object -First 1
$keyFile = Get-ChildItem -Path $keystore -File -ErrorAction SilentlyContinue | Select-Object -First 1

if (-not $certFile -or -not $keyFile) {
    Write-Host "Admin certificate or private key not found." -ForegroundColor Red
    exit 1
}

Write-Host "Found admin cert: $($certFile.FullName)" -ForegroundColor Green
Write-Host "Found admin key:  $($keyFile.FullName)" -ForegroundColor Green

# Prepare wallet destination
$walletDir = Resolve-Path -Path $WalletPath -ErrorAction SilentlyContinue
if (-not $walletDir) {
    Write-Host "Wallet path '$WalletPath' does not exist. Creating..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force -Path $WalletPath | Out-Null
    $walletDir = Resolve-Path -Path $WalletPath
}

$identityDir = Join-Path $walletDir.Path $IdentityLabel
if (-not (Test-Path $identityDir)) {
    New-Item -ItemType Directory -Force -Path $identityDir | Out-Null
}

$destCert = Join-Path $identityDir 'cert.pem'
$destKey = Join-Path $identityDir 'key.pem'

Write-Host "Destination identity folder: $identityDir"

if (-not $Execute) {
    Write-Host "Dry-run: will copy certificate and key to:"
    Write-Host "  $destCert"
    Write-Host "  $destKey"
    if ($UseRest) { Write-Host "Will also POST these to $AppUrl/api/wallet/identities" }
    Write-Host "Re-run with -Execute to perform the copy/post." -ForegroundColor Cyan
    exit 0
}

# Copy files
Copy-Item -Path $certFile.FullName -Destination $destCert -Force
Copy-Item -Path $keyFile.FullName -Destination $destKey -Force
Write-Host "Copied cert and key into wallet folder for identity '$IdentityLabel'" -ForegroundColor Green

# Optionally call WalletController REST endpoint to register identity
if ($UseRest) {
    if (-not ($AppUrl)) {
        Write-Host "AppUrl is required when using -UseRest" -ForegroundColor Red
        exit 1
    }
    $certContent = Get-Content -Raw -Path $destCert
    $keyContent = Get-Content -Raw -Path $destKey

    $form = @{ label = $IdentityLabel; certificate = $certContent; privateKey = $keyContent }
    try {
        Write-Host "Posting identity to $AppUrl/api/wallet/identities ..." -ForegroundColor Cyan
        $response = Invoke-RestMethod -Uri (Join-Path $AppUrl 'api/wallet/identities') -Method Post -Body $form -ContentType 'application/x-www-form-urlencoded'
        Write-Host "Server response: $($response | ConvertTo-Json -Depth 2)" -ForegroundColor Green
    } catch {
        Write-Host "Failed to POST identity to WalletController: $_" -ForegroundColor Red
        exit 1
    }
}

Write-Host "populate_wallet completed successfully." -ForegroundColor Green
