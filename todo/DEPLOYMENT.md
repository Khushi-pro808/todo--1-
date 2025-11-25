# Todo Application Deployment Guide

## Hyperledger Fabric Network Deployment

This guide provides step-by-step instructions to deploy the Todo application on an existing Hyperledger Fabric network.

---

## Prerequisites

1. **Hyperledger Fabric Network** running (test-network or production)
2. **Channel `mychannel`** created and peers joined
3. **Java 11+** and **Maven** installed
4. **MySQL Database** running and accessible
5. **Admin Identity** (certificate + private key) available from your Fabric network

---

## Step 1: Prepare Wallet Identity

### Option A: Copy Admin Certificate and Key Manually

```powershell
# From your Fabric network (fabric-samples/test-network)
# Copy Admin@org1.example.com credentials to the wallet directory

$fabricPath = "C:\path\to\fabric-samples\test-network"
$walletDir = "C:\Users\khush\OneDrive\Desktop\New folder\todo (1)\todo\wallet\admin"

# Create wallet directory if it doesn't exist
New-Item -ItemType Directory -Force -Path $walletDir

# Copy certificate (signcert)
Copy-Item -Path "$fabricPath\organizations\peerOrganizations\org1.example.com\users\Admin@org1.example.com\msp\signcerts\*.pem" -Destination "$walletDir\cert.pem" -Force

# Copy private key (keystore)
Copy-Item -Path "$fabricPath\organizations\peerOrganizations\org1.example.com\users\Admin@org1.example.com\msp\keystore\*_sk" -Destination "$walletDir\key.pem" -Force
```

### Option B: Use the Populate Wallet Script

```powershell
cd "C:\Users\khush\OneDrive\Desktop\New folder\todo (1)\todo"
.\scripts\populate_wallet.ps1 -FabricSamplesPath "C:\path\to\fabric-samples" -WalletPath "wallet" -IdentityLabel admin -Execute
```

---

## Step 2: Update Connection Configuration

Verify `config/connection.yaml` matches your Fabric network:

```yaml
# Key sections to verify:
organizations:
  Org1:
    mspid: Org1MSP  # Your organization MSP ID
    peers:
      - peer0.org1.example.com  # Your peer addresses

peers:
  peer0.org1.example.com:
    url: grpcs://localhost:7051  # Adjust port if different
```

---

## Step 3: Update Application Properties

Edit `src/main/resources/application-fabric.properties`:

```properties
# Fabric Network Configuration
fabric.networkConfigPath=config/connection.yaml
fabric.walletPath=wallet
fabric.identityName=admin
fabric.channelName=mychannel
fabric.chaincodeName=TodoChaincode
fabric.chaincodeVersion=1.0.0

# Chaincode Path Configuration
fabric.chaincodePath=com.example.todo.chaincode.TodoChaincode

# Wallet Service
fabric.walletService=com.example.todo.fabric.WalletService
fabric.walletServicePath=src/main/java/com/example/todo/fabric

# Database Configuration
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/todo?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
```

---

## Step 4: Deploy Java Chaincode

### Option A: Using Fabric Test-Network Scripts

```bash
# From fabric-samples/test-network (in Git Bash or WSL)
cd fabric-samples/test-network

# Deploy the chaincode
./network.sh deployCC -ccn TodoChaincode -ccp /absolute/path/to/todo -ccl java
```

### Option B: Manual Chaincode Lifecycle

```bash
# Set environment variables
export CORE_PEER_TLS_ENABLED=true
export CORE_PEER_LOCALMSPID=Org1MSP
export CORE_PEER_MSPCONFIGPATH=${PWD}/organizations/peerOrganizations/org1.example.com/users/Admin@org1.example.com/msp
export CORE_PEER_ADDRESS=localhost:7051
export CORE_PEER_TLS_ROOTCERT_FILE=${PWD}/organizations/peerOrganizations/org1.example.com/peers/peer0.org1.example.com/tls/ca.crt

# 1. Package the chaincode
peer lifecycle chaincode package todo.tar.gz --path /path/to/todo/src/main/java/com/example/todo/chaincode --lang java --label todo_1

# 2. Install on peer
peer lifecycle chaincode install todo.tar.gz

# 3. Approve for organization
peer lifecycle chaincode approveformyorg -C mychannel -n TodoChaincode -v 1.0.0 --package-id <package-id> --sequence 1 --tls --cafile $CORE_PEER_TLS_ROOTCERT_FILE

# 4. Commit to channel
peer lifecycle chaincode commit -C mychannel -n TodoChaincode -v 1.0.0 --sequence 1 --tls --cafile $CORE_PEER_TLS_ROOTCERT_FILE --peerAddresses localhost:7051
```

---

## Step 5: Build and Package the Application

```powershell
cd "C:\Users\khush\OneDrive\Desktop\New folder\todo (1)\todo"

# Clean build
.\mvnw.cmd -DskipTests=false clean package

# Verify JAR was created
Get-ChildItem target\*.jar
```

---

## Step 6: Run the Application

### Option A: Direct JAR Execution (Foreground)

```powershell
cd "C:\Users\khush\OneDrive\Desktop\New folder\todo (1)\todo"

java -jar target\todo-0.0.1-SNAPSHOT.jar --spring.profiles.active=fabric
```

### Option B: Background Execution

```powershell
cd "C:\Users\khush\OneDrive\Desktop\New folder\todo (1)\todo"

# Start in background
$p = Start-Process -FilePath 'java' -ArgumentList '-jar','target\todo-0.0.1-SNAPSHOT.jar','--spring.profiles.active=fabric' -WindowStyle Hidden -PassThru
Write-Host "App started with PID: $($p.Id)"

# Wait for startup
Start-Sleep -Seconds 15

# Test connectivity
try { 
    $r = Invoke-WebRequest -Uri 'http://localhost:8080/' -UseBasicParsing -TimeoutSec 5
    Write-Host "App is running! Status: $($r.StatusCode)"
} catch { 
    Write-Host "App not yet responding: $_"
}
```

---

## Step 7: Verify Deployment

### Test API Endpoints

```powershell
# 1. Create a task
$body = @{
    name = "First Task"
    description = "Test task on blockchain"
    priority = "high"
    status = "pending"
} | ConvertTo-Json

curl -X POST http://localhost:8080/createTask `
  -H "Content-Type: application/json" `
  -d $body

# 2. List all tasks (JSON API)
curl http://localhost:8080/ -H "Accept: application/json"

# 3. Get completed tasks
curl http://localhost:8080/completed -H "Accept: application/json"

# 4. Get incomplete tasks
curl http://localhost:8080/incomplete -H "Accept: application/json"

# 5. Update a task
curl -X PUT http://localhost:8080/1 `
  -H "Content-Type: application/json" `
  -d '{"name":"Updated Task","status":"completed"}'

# 6. Delete a task
curl http://localhost:8080/1
```

### Open Web UI

```powershell
Start-Process "http://localhost:8080/"
```

---

## Step 8: Wallet Management (Optional)

### Add a New Identity via REST API

```powershell
# Initialize wallet
curl -X POST http://localhost:8080/api/wallet/init

# Add identity
curl -X POST http://localhost:8080/api/wallet/identities `
  -F "label=user1" `
  -F "certificate=<cert-content>" `
  -F "privateKey=<key-content>"

# List identities
curl http://localhost:8080/api/wallet/identities

# Check if identity exists
curl http://localhost:8080/api/wallet/identities/admin/exists
```

---

## Troubleshooting

### Connection Refused (localhost:8080)
- **Cause**: App not running or still initializing
- **Solution**: Wait 30-60 seconds for Fabric Gateway initialization, then retry

### Chaincode Not Found
- **Cause**: Chaincode not installed/committed on peers
- **Solution**: Re-run chaincode deployment (Step 4)

### Certificate/Key Not Found
- **Cause**: Wallet identity missing or invalid path
- **Solution**: Verify wallet directory has `admin/cert.pem` and `admin/key.pem`

### Database Connection Failed
- **Cause**: MySQL not running or credentials incorrect
- **Solution**: Check MySQL is running and `application-fabric.properties` has correct credentials

### Fabric Gateway Connection Failed
- **Cause**: Network config path or peer addresses incorrect
- **Solution**: Verify `config/connection.yaml` matches your network topology

---

## Deployment Checklist

- [ ] Fabric network running (test-network or production)
- [ ] Channel `mychannel` created and peers joined
- [ ] Admin identity copied to `wallet/admin/`
- [ ] `config/connection.yaml` updated with correct network details
- [ ] `application-fabric.properties` configured
- [ ] TodoChaincode deployed on all peers
- [ ] MySQL database running
- [ ] Project built: `.\mvnw.cmd clean package`
- [ ] Application started: `java -jar target/todo-0.0.1-SNAPSHOT.jar --spring.profiles.active=fabric`
- [ ] Web UI accessible: http://localhost:8080/
- [ ] API endpoints tested (create, list, update, delete tasks)

---

## Production Deployment Notes

For production deployment:
1. Use TLS certificates from a trusted CA
2. Configure secure database credentials (not hardcoded)
3. Use environment variables for sensitive data
4. Enable audit logging
5. Set up monitoring and alerting
6. Use a reverse proxy (nginx/Apache) for SSL termination
7. Deploy with Docker Compose or Kubernetes
8. Implement backup strategy for wallet and database

---

## Support & Documentation

- [Hyperledger Fabric Documentation](https://hyperledger-fabric.readthedocs.io/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Fabric Java SDK](https://github.com/hyperledger/fabric-sdk-java)

