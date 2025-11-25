<#
  create_channel.ps1
  Helper to create a Fabric channel (`mychannel`) using the Fabric test-network scripts.

  Features:
  - Attempts to find `fabric-samples/test-network` in likely locations.
  - Prints exact commands to run if bash is not available.
  - Optionally executes the commands via bash (WSL or Git Bash) when `-Execute` is provided.
  - Optionally deploys chaincode using `network.sh deployCC` when `-DeployChaincode` is provided.

  Usage (PowerShell):
    # Dry-run (prints commands):
    ./scripts/create_channel.ps1

    # Execute using bash (WSL / Git Bash):
    ./scripts/create_channel.ps1 -Execute

    # Execute and deploy chaincode (path must be absolute or relative to current dir):
    ./scripts/create_channel.ps1 -Execute -DeployChaincode -ChaincodePath "C:\path\to\todo" -ChaincodeName TodoChaincode

#>
param(
    [string]$ChannelName = "mychannel",
    [switch]$Execute = $false,
    [switch]$DeployChaincode = $false,
    [string]$ChaincodePath = "",
    [string]$ChaincodeName = "TodoChaincode",
    [string]$FabricSamplesPath = ""
)

function Find-FabricSamples {
    param([string]$hint)
    $candidates = @()
    if ($hint -and (Test-Path $hint)) { $candidates += $hint }

    # Common places
    $home = $env:USERPROFILE
    $candidates += @(
        (Join-Path $home 'fabric-samples'),
        (Join-Path $PWD 'fabric-samples'),
        (Join-Path $PWD '..\fabric-samples'),
        (Join-Path $home 'go\src\github.com\hyperledger\fabric-samples'),
        'C:\fabric-samples'
    )

    foreach ($c in $candidates) {
        if ($c -and (Test-Path (Join-Path $c 'test-network' 'network.sh'))) {
            return (Resolve-Path $c).Path
        }
    }
    return $null
}

Write-Host "Searching for fabric-samples/test-network..."
$fs = Find-FabricSamples -hint $FabricSamplesPath
if (-not $fs) {
    Write-Host "Could not locate fabric-samples/test-network automatically."
    Write-Host "Please provide the path via -FabricSamplesPath or ensure fabric-samples is available." -ForegroundColor Yellow
    Write-Host "Typical location: C:\\path\\to\\fabric-samples"
    Write-Host "Example commands to run inside fabric-samples/test-network (bash):"
    Write-Host "  ./network.sh up createChannel -c $ChannelName -ca"
    if ($DeployChaincode) {
        Write-Host "  ./network.sh deployCC -ccn $ChaincodeName -ccp /absolute/path/to/chaincode -ccl java"
    }
    exit 0
}

$networkScript = Join-Path $fs 'test-network' 'network.sh'
Write-Host "Found fabric-samples at: $fs"
Write-Host "network.sh path: $networkScript"

$createCmd = "./network.sh up createChannel -c $ChannelName -ca"
$deployCmd = "./network.sh deployCC -ccn $ChaincodeName -ccp $ChaincodePath -ccl java"

if (-not $Execute) {
    Write-Host "\nDry-run. Commands to run inside bash (from $fs/test-network):" -ForegroundColor Cyan
    Write-Host "  $createCmd"
    if ($DeployChaincode -and $ChaincodePath) { Write-Host "  $deployCmd" }
    Write-Host "\nTo execute these commands from PowerShell, re-run with -Execute (requires WSL or Git Bash)." -ForegroundColor Green
    exit 0
}

# If Execute requested, try to use bash (WSL or Git Bash)
$bashPath = 'bash'
try {
    Write-Host "Attempting to run commands via bash. Ensure WSL or Git Bash is available." -ForegroundColor Cyan
    # Build the full bash command (change directory then run)
    $cdTo = "cd '$fs/test-network'"
    $fullCreate = "$cdTo; $createCmd"
    Write-Host "Running: $fullCreate"
    & $bashPath -lc $fullCreate

    if ($DeployChaincode -and $ChaincodePath) {
        $fullDeploy = "$cdTo; $deployCmd"
        Write-Host "Running: $fullDeploy"
        & $bashPath -lc $fullDeploy
    }

    Write-Host "Finished executing network commands." -ForegroundColor Green
} catch {
    Write-Host "Failed to execute via bash: $_" -ForegroundColor Red
    Write-Host "You can run the printed commands manually inside a bash shell in $fs/test-network." -ForegroundColor Yellow
}
