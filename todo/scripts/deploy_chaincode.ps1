<#
  deploy_chaincode.ps1
  - Builds the Java project (using mvnw.cmd or mvn) and invokes fabric-samples/test-network `network.sh deployCC`
  - Requires Fabric `fabric-samples` to be present and bash available (Git Bash or WSL)

  Usage examples:
    # Dry run (prints commands):
    ./scripts/deploy_chaincode.ps1 -ChaincodePath "C:\path\to\todo" -ChaincodeName TodoChaincode

    # Execute (runs maven build then network.sh deployCC):
    ./scripts/deploy_chaincode.ps1 -ChaincodePath "C:\path\to\todo" -ChaincodeName TodoChaincode -Execute

#>
param(
    [string]$ChaincodePath = "",
    [string]$ChaincodeName = "TodoChaincode",
    [string]$FabricSamplesPath = "",
    [switch]$Execute = $false
)

if (-not $ChaincodePath -or -not (Test-Path $ChaincodePath)) {
    Write-Host "Chaincode path is required and must exist. Provide -ChaincodePath pointing to the project root." -ForegroundColor Red
    exit 1
}

function Find-FabricSamples {
    param([string]$hint)
    $candidates = @()
    if ($hint -and (Test-Path $hint)) { $candidates += $hint }

    $home = $env:USERPROFILE
    $candidates += @(
        (Join-Path $home 'fabric-samples'),
        (Join-Path $PWD 'fabric-samples'),
        (Join-Path $PWD '..\fabric-samples'),
        'C:\fabric-samples'
    )

    foreach ($c in $candidates) {
        if ($c -and (Test-Path (Join-Path $c 'test-network' 'network.sh'))) {
            return (Resolve-Path $c).Path
        }
    }
    return $null
}

$fs = Find-FabricSamples -hint $FabricSamplesPath
if (-not $fs) {
    Write-Host "Could not locate fabric-samples/test-network automatically. Please provide -FabricSamplesPath." -ForegroundColor Yellow
    exit 1
}

$networkScript = Join-Path $fs 'test-network' 'network.sh'
Write-Host "Found fabric-samples at: $fs"
Write-Host "Preparing to build Java project at: $ChaincodePath"

# Build the Java project (package) so the chaincode is ready
$useMvnw = Test-Path (Join-Path $ChaincodePath 'mvnw.cmd')
if ($useMvnw) {
    Write-Host "Using mvnw.cmd to package the project"
    Push-Location $ChaincodePath
    & .\mvnw.cmd -DskipTests package
    $mvnExit = $LASTEXITCODE
    Pop-Location
} else {
    Write-Host "Using mvn (system) to package the project"
    Push-Location $ChaincodePath
    mvn -DskipTests package
    $mvnExit = $LASTEXITCODE
    Pop-Location
}

if ($mvnExit -ne 0) {
    Write-Host "Maven build failed (exit $mvnExit). Aborting deploy." -ForegroundColor Red
    exit $mvnExit
}

# Build the deploy command
$deployCmd = "./network.sh deployCC -ccn $ChaincodeName -ccp $ChaincodePath -ccl java"
Write-Host "Deploy command (to run inside $fs/test-network): $deployCmd"

if (-not $Execute) {
    Write-Host "Dry-run completed. Re-run with -Execute to perform deployment via bash (WSL/Git Bash)." -ForegroundColor Cyan
    exit 0
}

# Execute the deployment via bash
try {
    $bash = 'bash'
    $cdTo = "cd '$fs/test-network'"
    $full = "$cdTo; $deployCmd"
    Write-Host "Executing: $full"
    & $bash -lc $full
    Write-Host "Chaincode deployment finished." -ForegroundColor Green
} catch {
    Write-Host "Failed to execute deploy command via bash: $_" -ForegroundColor Red
    exit 1
}
