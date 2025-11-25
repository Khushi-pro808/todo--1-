package com.example.todo.chaincode;
import org.hyperledger.fabric.contract.annotation.Contract;
import org.hyperledger.fabric.contract.annotation.Info;
import org.hyperledger.fabric.contract.annotation.License;
import org.hyperledger.fabric.contract.annotation.Transaction;

import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.shim.ChaincodeStub;

import org.hyperledger.fabric.contract.annotation.Contact;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Contract(
    name = "TodoChaincode",
    info = @Info(
        title = "Todo Chaincode",
        description = "A blockchain-based todo list chaincode for task management",
        version = "1.0.0",
        license = @License(
            name = "Apache-2.0",
            url = "http://www.apache.org/licenses/LICENSE-2.0.html"
        ),
        contact = @Contact(
            email = "khushi@123.com",
            name = "Khushi",
            url = "https://example.com"
        )
    )
)
public class TodoChaincode implements TodoInterface {

    private enum ErrorMessages {
        TASK_NOT_FOUND("Task not found"),
        TASK_ALREADY_EXISTS("Task already exists"),
        INVALID_TASK_DATA("Invalid task data"),
        LEDGER_INITIALIZATION_FAILED("Ledger initialization failed");

        private final String message;
        ErrorMessages(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

   
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String initLedger(final Context ctx) {
        ChaincodeStub stub = ctx.getStub();
        
        // Initialize task counter
        stub.putStringState("taskCounter", "0");
        
        return "Ledger initialized successfully";
    }

    
    private long getNextTaskId(ChaincodeStub stub) {
        String counterStr = stub.getStringState("taskCounter");
        long counter = counterStr == null || counterStr.isEmpty() ? 0 : Long.parseLong(counterStr);
        counter++;
        stub.putStringState("taskCounter", Long.toString(counter));
        return counter;
    }

    
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String createTask(final Context ctx, String name, String description, 
                            String startDate, String endDate, String priority, String status) {
        ChaincodeStub stub = ctx.getStub();
        
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException(ErrorMessages.INVALID_TASK_DATA.getMessage());
        }
        
        long taskId = getNextTaskId(stub);
        
        
        String taskKey = "TASK:" + taskId;
        String taskJson = String.format(
            "{\"id\":%d,\"name\":\"%s\",\"description\":\"%s\",\"startDate\":\"%s\",\"endDate\":\"%s\",\"priority\":\"%s\",\"status\":\"%s\",\"createdAt\":\"%s\"}",
            taskId, name, description != null ? description : "", 
            startDate != null ? startDate : "", endDate != null ? endDate : "",
            priority != null ? priority : "medium", status != null ? status : "pending",
            Instant.now().toString()
        );
        
        stub.putStringState(taskKey, taskJson);
        
       
        String indexKey = "TASK_INDEX";
        String indexValue = stub.getStringState(indexKey);
        if (indexValue == null || indexValue.isEmpty()) {
            indexValue = taskId + "";
        } else {
            indexValue = indexValue + "," + taskId;
        }
        stub.putStringState(indexKey, indexValue);
        
        return taskJson;
    }

    
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String getTask(final Context ctx, long taskId) {
        ChaincodeStub stub = ctx.getStub();
        String taskKey = "TASK:" + taskId;
        String taskJson = stub.getStringState(taskKey);
        
        if (taskJson == null || taskJson.isEmpty()) {
            throw new RuntimeException(ErrorMessages.TASK_NOT_FOUND.getMessage());
        }
        
        return taskJson;
    }

    
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String getAllTasks(final Context ctx) {
        ChaincodeStub stub = ctx.getStub();
        String indexValue = stub.getStringState("TASK_INDEX");
        
        if (indexValue == null || indexValue.isEmpty()) {
            return "[]";
        }
        
        String[] taskIds = indexValue.split(",");
        List<String> tasks = new ArrayList<>();
        
        for (String idStr : taskIds) {
            try {
                long taskId = Long.parseLong(idStr.trim());
                String taskKey = "TASK:" + taskId;
                String taskJson = stub.getStringState(taskKey);
                if (taskJson != null && !taskJson.isEmpty()) {
                    tasks.add(taskJson);
                }
            } catch (NumberFormatException e) {
                // Skip invalid IDs
            }
        }
        
        return "[" + String.join(",", tasks) + "]";
    }

    
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String updateTask(final Context ctx, long taskId, String name, String description,
                            String startDate, String endDate, String priority, String status) {
        ChaincodeStub stub = ctx.getStub();
        String taskKey = "TASK:" + taskId;
        String existingTask = stub.getStringState(taskKey);
        
        if (existingTask == null || existingTask.isEmpty()) {
            throw new RuntimeException(ErrorMessages.TASK_NOT_FOUND.getMessage());
        }
        
       
        String updatedTaskJson = String.format(
            "{\"id\":%d,\"name\":\"%s\",\"description\":\"%s\",\"startDate\":\"%s\",\"endDate\":\"%s\",\"priority\":\"%s\",\"status\":\"%s\",\"updatedAt\":\"%s\"}",
            taskId, name, description != null ? description : "",
            startDate != null ? startDate : "", endDate != null ? endDate : "",
            priority != null ? priority : "medium", status != null ? status : "pending",
            Instant.now().toString()
        );
        
        stub.putStringState(taskKey, updatedTaskJson);
        return updatedTaskJson;
    }

    
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String deleteTask(final Context ctx, long taskId) {
        ChaincodeStub stub = ctx.getStub();
        String taskKey = "TASK:" + taskId;
        String existingTask = stub.getStringState(taskKey);
        
        if (existingTask == null || existingTask.isEmpty()) {
            throw new RuntimeException(ErrorMessages.TASK_NOT_FOUND.getMessage());
        }
        
       
        stub.delState(taskKey);
        
       
        String indexKey = "TASK_INDEX";
        String indexValue = stub.getStringState(indexKey);
        if (indexValue != null && !indexValue.isEmpty()) {
            String[] taskIds = indexValue.split(",");
            List<String> updatedIds = new ArrayList<>();
            for (String id : taskIds) {
                if (!id.trim().equals(String.valueOf(taskId))) {
                    updatedIds.add(id);
                }
            }
            stub.putStringState(indexKey, String.join(",", updatedIds));
        }
        
        return "{\"status\":\"deleted\",\"taskId\":" + taskId + "}";
    }

    
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String getTasksByStatus(final Context ctx, String status) {
        ChaincodeStub stub = ctx.getStub();
        String indexValue = stub.getStringState("TASK_INDEX");
        
        if (indexValue == null || indexValue.isEmpty()) {
            return "[]";
        }
        
        String[] taskIds = indexValue.split(",");
        List<String> tasks = new ArrayList<>();
        
        for (String idStr : taskIds) {
            try {
                long taskId = Long.parseLong(idStr.trim());
                String taskKey = "TASK:" + taskId;
                String taskJson = stub.getStringState(taskKey);
                if (taskJson != null && !taskJson.isEmpty() && taskJson.contains("\"status\":\"" + status + "\"")) {
                    tasks.add(taskJson);
                }
            } catch (NumberFormatException e) {
                // Skip invalid IDs
            }
        }
        
        return "[" + String.join(",", tasks) + "]";
    }

   
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String getTasksByPriority(final Context ctx, String priority) {
        ChaincodeStub stub = ctx.getStub();
        String indexValue = stub.getStringState("TASK_INDEX");
        
        if (indexValue == null || indexValue.isEmpty()) {
            return "[]";
        }
        
        String[] taskIds = indexValue.split(",");
        List<String> tasks = new ArrayList<>();
        
        for (String idStr : taskIds) {
            try {
                long taskId = Long.parseLong(idStr.trim());
                String taskKey = "TASK:" + taskId;
                String taskJson = stub.getStringState(taskKey);
                if (taskJson != null && !taskJson.isEmpty() && taskJson.contains("\"priority\":\"" + priority + "\"")) {
                    tasks.add(taskJson);
                }
            } catch (NumberFormatException e) {
                // Skip invalid IDs
            }
        }
        
        return "[" + String.join(",", tasks) + "]";
    }

    
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String markTaskCompleted(final Context ctx, long taskId) {
        return updateTask(ctx, taskId, "", "", "", "", "", "completed");
    }

    
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String getTaskHistory(final Context ctx, long taskId) {
        // Query the history of the task key
        String history = "";
        
        try {
            // Fabric provides historyForKey to get state changes
            // This would need to be implemented based on your Fabric setup
            history = "{\"taskId\":" + taskId + ",\"note\":\"History tracking requires Fabric StateDB configuration\"}";
        } catch (Exception e) {
            throw new RuntimeException("Unable to retrieve task history: " + e.getMessage());
        }
        
        return history;
    }
}
