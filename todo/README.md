# Todo Application with Hyperledger Fabric

This Spring Boot application provides a todo list management system with both JPA and Hyperledger Fabric backends.

## Prerequisites

- Java 21
- Maven
- Hyperledger Fabric network (test-network or your own network)
- Fabric Gateway connection profile
- Enrolled identity in a wallet

## Running the Application

### With JPA (Default)

```bash
mvn spring-boot:run
```

### With Hyperledger Fabric

1. Set up your Fabric network and get the connection profile
2. Create a wallet directory and add your identity
3. Configure the application either via environment variables or application-fabric.properties:

```bash
# Environment variables
export FABRIC_NETWORK_CONFIG=/path/to/connection.yaml
export FABRIC_WALLET_PATH=/path/to/wallet
export FABRIC_IDENTITY=admin
export FABRIC_CHANNEL=mychannel
export FABRIC_CHAINCODE=todocc
```

4. Run the application with the fabric profile:

```bash
mvn spring-boot:run -Dspring.profiles.active=fabric
```

## Configuration

### Fabric Configuration Properties

| Property | Environment Variable | Description | Default |
|----------|---------------------|-------------|---------|
| fabric.networkConfigPath | FABRIC_NETWORK_CONFIG | Path to connection profile | config/connection.yaml |
| fabric.walletPath | FABRIC_WALLET_PATH | Path to wallet directory | wallet |
| fabric.identityName | FABRIC_IDENTITY | Identity to use | admin |
| fabric.channelName | FABRIC_CHANNEL | Channel name | mychannel |
| fabric.chaincodeName | FABRIC_CHAINCODE | Chaincode name | todocc |

## Chaincode Requirements

The Fabric chaincode should implement these functions:

### Task Functions
- `createTask(task)` - Creates a new task
- `updateTask(id, task)` - Updates a task
- `deleteTask(id)` - Deletes a task
- `getAllTasks()` - Returns all tasks
- `getCompletedTasks()` - Returns completed tasks
- `getIncompleteTasks()` - Returns incomplete tasks

### Block Functions
- `appendBlock(operation, taskId, data)` - Appends a new block
- `getAllBlocks()` - Returns all blocks

## Security Notes

1. Never commit sensitive files:
   - Wallet files (.id)
   - Connection profiles with certificates
   - Private keys
   
2. Use environment variables or external configuration for:
   - Network endpoints
   - Certificate paths
   - Identity credentials

## Switching Between JPA and Fabric

The application uses Spring profiles to switch between JPA and Fabric:

- Default profile (JPA):
  ```bash
  mvn spring-boot:run
  ```

- Fabric profile:
  ```bash
  mvn spring-boot:run -Dspring.profiles.active=fabric
  ```