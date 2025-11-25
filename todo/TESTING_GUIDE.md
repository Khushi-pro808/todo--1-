# Testing & Troubleshooting Guide

## Table of Contents
1. [Health Checks](#health-checks)
2. [Database Verification](#database-verification)
3. [Fabric Network Verification](#fabric-network-verification)
4. [API Testing](#api-testing)
5. [Common Issues](#common-issues)
6. [Debugging](#debugging)

---

## Health Checks

### 1. Application Health Endpoint

```powershell
# Check if app is running
Invoke-RestMethod -Uri http://localhost:8080/actuator/health -Method Get
```

Expected response:
```json
{
  "status": "UP"
}
```

### 2. Database Connection

```powershell
# Test database connectivity via app
Invoke-RestMethod -Uri http://localhost:8080/api/tasks -Method Get
```

If successful, returns JSON array (empty or with tasks).

### 3. Port Availability

```powershell
# Check if port 8080 is available
netstat -ano | findstr :8080

# Check if MySQL port 3306 is available
netstat -ano | findstr :3306
```

If ports are in use, kill processes:
```powershell
# Kill process using port 8080
Get-Process | Where-Object { $_.Name -eq "java" } | Stop-Process -Force

# Or find specific PID and kill
$pid = (Get-NetTCPConnection -LocalPort 8080).OwningProcess
Stop-Process -Id $pid -Force
```

---

## Database Verification

### 1. Check MySQL Connection

```powershell
# Connect to MySQL
mysql -u root -p

# Inside MySQL shell
USE todoapp;
SHOW TABLES;
SELECT * FROM task;
```

### 2. Create Test Database and User

```sql
-- Create database
CREATE DATABASE IF NOT EXISTS todoapp;

-- Create user (if needed)
CREATE USER IF NOT EXISTS 'todo_user'@'localhost' IDENTIFIED BY 'todo_password';

-- Grant privileges
GRANT ALL PRIVILEGES ON todoapp.* TO 'todo_user'@'localhost';

-- Verify
SHOW GRANTS FOR 'todo_user'@'localhost';
```

### 3. Check Table Schema

```sql
USE todoapp;
DESCRIBE task;
DESCRIBE block;
```

Expected output should show columns: id, title, description, status, priority, startDate, endDate, createdAt, updatedAt

### 4. Verify Hibernate DDL Creation

If tables don't exist, application creates them on startup (because `spring.jpa.hibernate.ddl-auto=update`).

Check application logs for:
```
Hibernate: CREATE TABLE task
Hibernate: CREATE TABLE block
```

---

## Fabric Network Verification

### 1. Check Docker Containers

```bash
# List running containers
docker ps

# Expected containers for test-network:
# - fabric-peer (peer0.org1, peer1.org1, peer0.org2, peer1.org2)
# - fabric-orderer (orderer)
# - fabric-ca (ca_peerOrg1, ca_peerOrg2)
```

### 2. Verify Network Status

```bash
# In fabric-samples/test-network directory
./network.sh down
./network.sh up createChannel
./network.sh deployCC -ccn TodoChaincode -ccp /path/to/todo -ccl java
```

### 3. Check Channel and Chaincode

```bash
# Using peer CLI
export FABRIC_CFG_PATH=$PWD/../config/
export CORE_PEER_TLS_ENABLED=true
export CORE_PEER_LOCALMSPID="Org1MSP"
export CORE_PEER_TLS_ROOTCERT_FILE=${PWD}/organizations/peerOrganizations/org1.example.com/peers/peer0.org1.example.com/tls/ca.crt
export CORE_PEER_MSPCONFIGPATH=${PWD}/organizations/peerOrganizations/org1.example.com/users/Admin@org1.example.com/msp
export CORE_PEER_ADDRESS=localhost:7051

# Query chaincode
peer chaincode query -C mychannel -n TodoChaincode -c '{"function":"getAllTasks","Args":[]}'
```

### 4. Verify Wallet Identity

```powershell
# Check wallet directory
Get-ChildItem wallet/admin/

# Should contain:
# - admin.id
# - certificate.pem
# - private-key.pem (or similar)

# Verify certificate
openssl x509 -in wallet/admin/certificate.pem -text -noout
```

---

## API Testing

### Test Scenario 1: Create and Retrieve Task

```powershell
# Create task
$createPayload = @{
    title = "Buy groceries"
    description = "Milk, eggs, bread"
    priority = "HIGH"
    status = "TODO"
    startDate = "2024-01-15"
    endDate = "2024-01-20"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri http://localhost:8080/api/tasks/create `
    -Method Post `
    -Headers @{"Content-Type"="application/json"} `
    -Body $createPayload

Write-Host "Created Task ID: $($response.id)"
$taskId = $response.id

# Retrieve task
$task = Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/$taskId" -Method Get
Write-Host "Retrieved Task: $($task | ConvertTo-Json)"

# Verify in database
mysql -u root -p -e "USE todoapp; SELECT * FROM task WHERE id = $taskId;"
```

### Test Scenario 2: Update Task Status

```powershell
# Get all tasks first
$tasks = Invoke-RestMethod -Uri http://localhost:8080/api/tasks -Method Get
$taskId = $tasks[0].id

# Update task
$updatePayload = @{
    id = $taskId
    title = "Buy groceries"
    description = "Milk, eggs, bread"
    priority = "HIGH"
    status = "IN_PROGRESS"
    startDate = "2024-01-15"
    endDate = "2024-01-20"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/$taskId" `
    -Method Put `
    -Headers @{"Content-Type"="application/json"} `
    -Body $updatePayload

# Verify update
$updated = Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/$taskId" -Method Get
Write-Host "Updated Status: $($updated.status)"
```

### Test Scenario 3: Filter Tasks

```powershell
# Get tasks by status
$todoTasks = Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/status/TODO" -Method Get
Write-Host "TODO Tasks: $($todoTasks.Count)"

# Get tasks by priority
$highPriority = Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/priority/HIGH" -Method Get
Write-Host "High Priority Tasks: $($highPriority.Count)"
```

### Test Scenario 4: Delete Task

```powershell
# Get a task
$tasks = Invoke-RestMethod -Uri http://localhost:8080/api/tasks -Method Get
$taskId = $tasks[-1].id  # Get last task

# Delete task
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/$taskId" -Method Delete

# Verify deletion
$remaining = Invoke-RestMethod -Uri http://localhost:8080/api/tasks -Method Get
Write-Host "Tasks after deletion: $($remaining.Count)"
```

### Test Scenario 5: Blockchain Operations (Fabric Mode Only)

```powershell
# When running with --spring.profiles.active=fabric

# Create task on blockchain
$createPayload = @{
    title = "Blockchain Task"
    description = "Task stored on Hyperledger Fabric"
    priority = "MEDIUM"
    status = "TODO"
    startDate = "2024-01-15"
    endDate = "2024-01-20"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri http://localhost:8080/api/tasks/create `
    -Method Post `
    -Body $createPayload

# Get task history (Fabric-specific)
$taskId = $response.id
$history = Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/$taskId/history" -Method Get
Write-Host "Task History: $($history | ConvertTo-Json)"

# Verify in blockchain
peer chaincode query -C mychannel -n TodoChaincode -c "{\"function\":\"getTask\",\"Args\":[\"$taskId\"]}"
```

---

## Common Issues

### Issue 1: Connection Refused on Port 8080

**Symptoms**: `Connection refused` when accessing http://localhost:8080/

**Solutions**:
1. Verify app is running:
```powershell
Get-Process java | Where-Object { $_.CommandLine -like "*todo*" }
```

2. Check application logs for startup errors
3. Verify port 8080 is not in use:
```powershell
netstat -ano | findstr :8080
```

4. Restart application:
```powershell
Get-Process java | Stop-Process -Force
java -jar target\todo-0.0.1-SNAPSHOT.jar --spring.profiles.active=fabric
```

---

### Issue 2: Database Connection Error

**Symptoms**: `Cannot get a connection, pool error`

**Solutions**:
1. Verify MySQL is running:
```powershell
Get-Service MySQL80 | Format-Table Name, Status
```

2. Check credentials in `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/todoapp
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

3. Create database if missing:
```sql
CREATE DATABASE IF NOT EXISTS todoapp;
```

4. Test connection manually:
```powershell
mysql -u root -p -h localhost -e "USE todoapp; SHOW TABLES;"
```

---

### Issue 3: Fabric Gateway Connection Failed

**Symptoms**: `Failed to connect to Fabric network` or `Wallet not found`

**Solutions**:
1. Verify network is running:
```bash
docker ps | grep fabric
```

2. Verify wallet exists:
```powershell
Test-Path wallet/admin
Get-ChildItem wallet/admin/
```

3. Verify connection.yaml has correct paths:
```powershell
Get-Content config/connection.yaml | Select-String "host:"
```

4. Check Fabric network endpoints are accessible:
```bash
ping peer0.org1.example.com
curl -k https://localhost:7051/
```

---

### Issue 4: Build Failure

**Symptoms**: `BUILD FAILURE` in Maven output

**Solutions**:
1. Check Java version (require 17+):
```powershell
java -version
```

2. Kill running Java processes:
```powershell
Get-Process java | Stop-Process -Force
```

3. Clean Maven cache:
```powershell
.\mvnw.cmd clean purge-local-repository
.\mvnw.cmd -DskipTests=false clean package
```

4. Check for file lock issues:
```powershell
# Windows sometimes locks files - try running as Administrator
# Or use WSL for Maven build
```

---

### Issue 5: Bean Disambiguation Error

**Symptoms**: `UnsatisfiedDependencyException: expected single matching bean but found 2`

**Solution**: This is already fixed in `FabricTaskServiceImpl.java` with `@Primary` annotation.

Verify the fix:
```powershell
grep -n "@Primary" src/main/java/com/example/todo/fabric/FabricTaskServiceImpl.java
```

---

## Debugging

### Enable Debug Logging

Create `application-debug.properties`:
```properties
logging.level.root=DEBUG
logging.level.com.example.todo=DEBUG
logging.level.org.hyperledger.fabric.gateway=DEBUG
logging.level.org.springframework.web=DEBUG
```

Start app with debug profile:
```powershell
java -jar target\todo-0.0.1-SNAPSHOT.jar --spring.profiles.active=fabric,debug
```

### Check Detailed Logs

```powershell
# Capture application output to file
java -jar target\todo-0.0.1-SNAPSHOT.jar --spring.profiles.active=fabric > app.log 2>&1

# Monitor logs in real-time (PowerShell)
Get-Content app.log -Tail 50 -Wait
```

### Debug API Calls

```powershell
# Add verbose logging to REST calls
$ProgressPreference = 'SilentlyContinue'
$VerbosePreference = 'Continue'

$response = Invoke-RestMethod -Uri http://localhost:8080/api/tasks `
    -Method Get `
    -Verbose
```

### Monitor Database Queries

```sql
-- Enable query logging in MySQL
SET GLOBAL general_log = 'ON';
SET GLOBAL log_output = 'TABLE';

-- View queries
SELECT * FROM mysql.general_log ORDER BY event_time DESC LIMIT 20;

-- Disable logging
SET GLOBAL general_log = 'OFF';
```

### Network Traffic Analysis

```powershell
# Use netstat to monitor connections
netstat -ano -p TCP | findstr "8080|3306"

# Or use Wireshark (install via: choco install wireshark)
# Filter for: tcp.port == 8080 or tcp.port == 3306
```

---

## Performance Testing

### Load Testing with Apache JMeter

```powershell
# Install JMeter
choco install jmeter

# Create test plan
# 1. Thread Group: 10 users, 100 requests
# 2. HTTP Request: GET /api/tasks
# 3. View Results Tree

# Run test
jmeter -n -t test_plan.jmx -l results.jtl
```

### Simple Load Test (PowerShell)

```powershell
# Create 100 tasks
for ($i = 1; $i -le 100; $i++) {
    $payload = @{
        title = "Task $i"
        description = "Load test task"
        priority = "LOW"
        status = "TODO"
        startDate = "2024-01-15"
        endDate = "2024-01-20"
    } | ConvertTo-Json
    
    Invoke-RestMethod -Uri http://localhost:8080/api/tasks/create `
        -Method Post `
        -Body $payload | Out-Null
    
    Write-Progress -Activity "Creating tasks" -Status "Task $i" -PercentComplete ($i/100)*100
}

# Query all tasks
$sw = [System.Diagnostics.Stopwatch]::StartNew()
$tasks = Invoke-RestMethod -Uri http://localhost:8080/api/tasks -Method Get
$sw.Stop()

Write-Host "Retrieved $($tasks.Count) tasks in $($sw.ElapsedMilliseconds)ms"
```

---

## Verification Checklist

Before marking deployment as successful:

- [ ] Application starts without errors
- [ ] Web UI loads at http://localhost:8080/
- [ ] Database connection established (check logs)
- [ ] Can create a new task via API
- [ ] Can retrieve task via API
- [ ] Can update task status
- [ ] Can delete task
- [ ] Fabric network is running (if using blockchain mode)
- [ ] Wallet contains admin identity (if using blockchain mode)
- [ ] Chaincode deployed on peers (if using blockchain mode)
- [ ] Blockchain transactions succeed (if using blockchain mode)

