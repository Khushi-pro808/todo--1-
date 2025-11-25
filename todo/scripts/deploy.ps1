<#
  deploy.ps1
  Complete deployment script for the Todo application on Hyperledger Fabric network
  
  Usage:
    .\deploy.ps1 -FabricSamplesPath "C:\path\to\fabric-samples" -Environment fabric
#>

param(
    [string]$FabricSamplesPath = "",
    [string]$Environment = "fabric",
    [string]$ProjectRoot = $PSScriptRoot,
    [switch]$SkipBuild = $false,
    [switch]$SkipWallet = $false,
    [switch]$SkipChaincode = $false,
    [switch]$StartApp = $false
)

# Color helpers
function Write-Success { Write-Host $args[0] -ForegroundColor Green }
function Write-Error-Custom { Write-Host $args[0] -ForegroundColor Red }
function Write-Info { Write-Host $args[0] -ForegroundColor Cyan }
function Write-Warning-Custom { Write-Host $args[0] -ForegroundColor Yellow }

Write-Info "=========================================="
Write-Info "Todo Application Deployment Script"
Write-Info "=========================================="
Write-Info "Environment: $Environment"
Write-Info "Project Root: $ProjectRoot"

# Step 0: Verify Prerequisites
Write-Info "`n[STEP 0] Verifying prerequisites..."

$prerequisites = @{
    "Java" = { java -version 2>&1 | Select-String "version" }
    "Maven" = { mvn -version 2>&1 | Select-String "Apache Maven" }
    "MySQL" = { mysql -V 2>&1 | Select-String "Ver" }
}

foreach ($name in $prerequisites.Keys) {
    try {
        & $prerequisites[$name] | Out-Null
        Write-Success "✓ $name found"
    } catch {
        Write-Warning-Custom "⚠ $name not found in PATH"
    }
}

# Step 1: Build the Application
if ($SkipBuild) {
    Write-Info "`n[STEP 1] Skipping build (--SkipBuild)"
} else {
    Write-Info "`n[STEP 1] Building application..."
    Push-Location $ProjectRoot
    
    Write-Info "Stopping any running Java processes..."
    Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
    
    Write-Info "Running: .\mvnw.cmd -DskipTests=false clean package"
    .\mvnw.cmd -DskipTests=false clean package
    
    if ($LASTEXITCODE -ne 0) {
        Write-Error-Custom "✗ Build failed!"
        Pop-Location
        exit 1
    }
    
    # Verify JAR exists
    $jar = Get-Item "target\todo-*.jar" -ErrorAction SilentlyContinue
    if ($jar) {
        Write-Success "✓ Build successful: $($jar.Name)"
    } else {
        Write-Error-Custom "✗ JAR file not found after build"
        Pop-Location
        exit 1
    }
    
    Pop-Location
}

# Step 2: Prepare Wallet
if ($SkipWallet) {
    Write-Info "`n[STEP 2] Skipping wallet setup (--SkipWallet)"
} else {
    Write-Info "`n[STEP 2] Preparing wallet identity..."
    
    if ($FabricSamplesPath -and (Test-Path $FabricSamplesPath)) {
        Write-Info "Using populate_wallet.ps1 script..."
        $walletScript = Join-Path $ProjectRoot "scripts\populate_wallet.ps1"
        
        if (Test-Path $walletScript) {
            & $walletScript -FabricSamplesPath $FabricSamplesPath -WalletPath "wallet" -IdentityLabel admin -Execute
            Write-Success "✓ Wallet identity prepared"
        } else {
            Write-Warning-Custom "⚠ populate_wallet.ps1 not found at $walletScript"
            Write-Info "Please manually copy admin credentials to wallet/admin/"
        }
    } else {
        Write-Warning-Custom "⚠ FabricSamplesPath not provided or invalid"
        Write-Info "Please manually copy admin credentials:"
        Write-Info "  Source: fabric-samples/test-network/organizations/peerOrganizations/org1.example.com/users/Admin@org1.example.com/msp/"
        Write-Info "  Destination: $ProjectRoot\wallet\admin\"
    }
}

# Step 3: Deploy Chaincode (optional)
if ($SkipChaincode) {
    Write-Info "`n[STEP 3] Skipping chaincode deployment (--SkipChaincode)"
} else {
    Write-Info "`n[STEP 3] Chaincode deployment..."
    
    if ($FabricSamplesPath -and (Test-Path $FabricSamplesPath)) {
        Write-Warning-Custom "Chaincode deployment requires manual steps via bash/Git Bash"
        Write-Info "From fabric-samples/test-network, run:"
        Write-Info "  ./network.sh deployCC -ccn TodoChaincode -ccp $ProjectRoot -ccl java"
        Write-Info ""
        Write-Info "Or use deploy_chaincode.ps1:"
        $deployScript = Join-Path $ProjectRoot "scripts\deploy_chaincode.ps1"
        if (Test-Path $deployScript) {
            Write-Info "  $deployScript -ChaincodePath `"$ProjectRoot`" -ChaincodeName TodoChaincode -Execute"
        }
    } else {
        Write-Warning-Custom "⚠ Please deploy chaincode manually or re-run with -FabricSamplesPath"
    }
}

# Step 4: Verify Configuration
Write-Info "`n[STEP 4] Verifying configuration files..."

$configFiles = @{
    "Connection Profile" = "config\connection.yaml"
    "Application Properties" = "src\main\resources\application-fabric.properties"
}

foreach ($name in $configFiles.Keys) {
    $path = Join-Path $ProjectRoot $configFiles[$name]
    if (Test-Path $path) {
        Write-Success "✓ $name found"
    } else {
        Write-Error-Custom "✗ $name not found: $path"
    }
}

# Step 5: Start Application
if ($StartApp) {
    Write-Info "`n[STEP 5] Starting application..."
    Push-Location $ProjectRoot
    
    $jar = Get-Item "target\todo-*.jar" -ErrorAction SilentlyContinue
    if (-not $jar) {
        Write-Error-Custom "✗ JAR file not found. Run build first or remove --SkipBuild"
        Pop-Location
        exit 1
    }
    
    Write-Info "Starting: java -jar $($jar.Name) --spring.profiles.active=$Environment"
    java -jar $jar.FullName --spring.profiles.active=$Environment
    
    Pop-Location
} else {
    Write-Info "`n[STEP 5] To start the application, run:"
    Write-Info "  java -jar $ProjectRoot\target\todo-0.0.1-SNAPSHOT.jar --spring.profiles.active=$Environment"
    Write-Info ""
    Write-Info "Or re-run this script with -StartApp switch"
}

# Summary
Write-Info "`n=========================================="
Write-Success "✓ Deployment steps completed!"
Write-Info "=========================================="
Write-Info ""
Write-Info "Next steps:"
Write-Info "1. Verify Fabric network is running"
Write-Info "2. Ensure TodoChaincode is deployed on peers"
Write-Info "3. Start the application (if not already started)"
Write-Info "4. Access web UI: http://localhost:8080/"
Write-Info "5. Test API endpoints and verify functionality"
Write-Info ""
Write-Info "For detailed deployment guide, see: DEPLOYMENT.md"
Write-Info ""
