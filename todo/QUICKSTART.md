# Quick Start Guide - Todo Application Deployment

## Overview
This guide provides a streamlined approach to deploy the Todo application with Hyperledger Fabric integration.

## Prerequisites
Before starting, ensure you have:
- **Java 17+** installed
- **Maven 3.6+** installed
- **MySQL 8.0+** running and accessible
- **Hyperledger Fabric** test-network running (optional, but required for blockchain features)
- **Git Bash** or **WSL** (for Linux commands in Windows)

## Option 1: Quick Deployment (Recommended for Initial Setup)

### Step 1: Navigate to Project Directory
```powershell
cd "C:\Users\khush\OneDrive\Desktop\New folder\todo (1)\todo"
```

### Step 2: Build and Package
```powershell
.\mvnw.cmd clean package -DskipTests=false
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] Total time: 01:08 min
```

### Step 3: Start Application (Database-Only Mode)
```powershell
java -jar target\todo-0.0.1-SNAPSHOT.jar
```

Access web UI at: `http://localhost:8080/`

### Step 4: Access Application
- **Web UI**: http://localhost:8080/
- **API Documentation**: Check REST endpoints in `ApiTaskController.java`

---

## Option 2: Full Deployment with Blockchain (Advanced)

### Step 1-2: Same as Option 1
Build and package the application.

### Step 3: Prepare Fabric Network
Ensure Hyperledger Fabric test-network is running:
```bash
# In fabric-samples/test-network directory
./network.sh up createChannel
./network.sh deployCC -ccn TodoChaincode -ccp /path/to/todo -ccl java
```

### Step 4: Populate Wallet
Copy admin credentials from Fabric network:
```powershell
.\scripts\populate_wallet.ps1 -FabricSamplesPath "C:\path\to\fabric-samples"
```

### Step 5: Start Application with Fabric Profile
```powershell
java -jar target\todo-0.0.1-SNAPSHOT.jar --spring.profiles.active=fabric
```

Expected output:
```
Starting TodoApplication v0.0.1-SNAPSHOT
The following 1 profile is active: "fabric"
Tomcat initialized with port 8080
HikariPool-1 - Added connection
Root WebApplicationContext: initialization completed
```

---

## Using the Deployment Script

### Full Automated Deployment
```powershell
.\scripts\deploy.ps1 -FabricSamplesPath "C:\path\to\fabric-samples" -StartApp
```

### Build Only
```powershell
.\scripts\deploy.ps1 -SkipWallet -SkipChaincode
```

### Skip Build, Start App
```powershell
.\scripts\deploy.ps1 -SkipBuild -StartApp
```

### Options
- `-FabricSamplesPath`: Path to fabric-samples directory
- `-Environment`: Application profile (default: "fabric")
- `-SkipBuild`: Skip Maven build step
- `-SkipWallet`: Skip wallet preparation
- `-SkipChaincode`: Skip chaincode deployment
- `-StartApp`: Immediately start the application after deployment

---

## API Endpoints

### Create Task
```powershell
$body = @{
    title = "Sample Task"
    description = "Task description"
    startDate = "2024-01-01"
    endDate = "2024-01-31"
    priority = "HIGH"
    status = "TODO"
} | ConvertTo-Json

Invoke-RestMethod -Uri http://localhost:8080/api/tasks/create `
    -Method Post `
    -Headers @{"Content-Type"="application/json"} `
    -Body $body
```

### Get All Tasks
```powershell
Invoke-RestMethod -Uri http://localhost:8080/api/tasks -Method Get
```

### Get Task by ID
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/{id}" -Method Get
```

### Update Task
```powershell
$body = @{
    id = 1
    title = "Updated Task"
    status = "IN_PROGRESS"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/{id}" `
    -Method Put `
    -Body $body
```

### Delete Task
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/{id}" -Method Delete
```

### Get Tasks by Status
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/status/TODO" -Method Get
```

### Get Task History (Fabric Only)
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/{id}/history" -Method Get
```

---

## Configuration

### Database Configuration
File: `src/main/resources/application.properties`
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/todoapp
spring.datasource.username=username
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
```

### Fabric Configuration
File: `src/main/resources/application-fabric.properties`
```properties
fabric.networkConfigPath=config/connection.yaml
fabric.walletPath=wallet
fabric.identityName=admin
fabric.channelName=mychannel
fabric.chaincodeName=TodoChaincode
fabric.walletServicePath=wallet
```

### Network Configuration
File: `config/connection.yaml`
Contains:
- Organizations (Org1, Org2)
- Peers (peer0, peer1)
- Orderers
- Certificate Authorities
- Event Hubs

---

## Troubleshooting

### Application won't start
1. Check if port 8080 is already in use:
```powershell
netstat -ano | findstr :8080
```

2. Check if MySQL is running:
```powershell
Get-Service MySQL* | Format-Table Name, Status
```

### Fabric connection issues
1. Verify Fabric network is running:
```bash
docker ps | grep fabric
```

2. Check wallet contains admin identity:
```powershell
Get-ChildItem wallet/admin/
```

3. Verify connection.yaml has correct endpoints

### Build failures
1. Clean and rebuild:
```powershell
.\mvnw.cmd clean package -DskipTests=true
```

2. Check Java version (require 17+):
```powershell
java -version
```

---

## Performance Tips

1. **First Run**: Application startup takes 3-5 seconds (Spring context initialization)
2. **Database Queries**: Use status/priority filters to improve query performance
3. **Fabric Transactions**: Blockchain operations take 2-5 seconds (network dependent)
4. **Connection Pooling**: HikariCP configured with default pool size of 10

---

## Next Steps

1. Review `DEPLOYMENT.md` for detailed deployment guide
2. Check `README.md` for project overview
3. Examine `TodoChaincode.java` for chaincode implementation
4. Review `FabricClient.java` for Fabric Gateway configuration

---

## Support

For detailed information, see:
- `DEPLOYMENT.md` - Comprehensive deployment guide
- `README.md` - Project overview
- `src/main/java/com/example/todo/chaincode/TodoChaincode.java` - Chaincode implementation
- `src/main/java/com/example/todo/fabric/FabricClient.java` - Fabric integration

