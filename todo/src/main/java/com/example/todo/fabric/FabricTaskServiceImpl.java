package com.example.todo.fabric;

import com.example.todo.entity.Task;
import com.example.todo.service.TaskService;
import org.hyperledger.fabric.gateway.ContractException;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeoutException;

@Service
@Profile("fabric")
@Primary
public class FabricTaskServiceImpl implements TaskService {

    private final FabricClient fabricClient;

    public FabricTaskServiceImpl(FabricClient fabricClient) {
        this.fabricClient = fabricClient;
    }

    @Override
    public List<Task> getAllTask() {
        try {
            return Arrays.asList(fabricClient.evaluateAndUnmarshal(Task[].class, "getAllTasks"));
        } catch (ContractException e) {
            throw new RuntimeException("Error fetching tasks from blockchain", e);
        }
    }

    @Override
    public List<Task> findAllCompletedTask() {
        try {
            return Arrays.asList(fabricClient.evaluateAndUnmarshal(Task[].class, "getCompletedTasks"));
        } catch (ContractException e) {
            throw new RuntimeException("Error fetching completed tasks from blockchain", e);
        }
    }

    @Override
    public List<Task> findAllInCompleteTask() {
        try {
            return Arrays.asList(fabricClient.evaluateAndUnmarshal(Task[].class, "getIncompleteTasks"));
        } catch (ContractException e) {
            throw new RuntimeException("Error fetching incomplete tasks from blockchain", e);
        }
    }

    @Override
    public Task createNewTask(Task task) {
        try {
            return fabricClient.submitAndUnmarshal(Task.class, "createTask", task);
        } catch (ContractException | TimeoutException | InterruptedException e) {
            throw new RuntimeException("Error creating task on blockchain", e);
        }
    }

    @Override
    public Task updateTask(Task task) {
        try {
            return fabricClient.submitAndUnmarshal(Task.class, "updateTask", task.getId().toString(), task);
        } catch (ContractException | TimeoutException | InterruptedException e) {
            throw new RuntimeException("Error updating task on blockchain", e);
        }
    }

    @Override
    public void deleteTask(Long id) {
        try {
            fabricClient.submitTransaction("deleteTask", id.toString());
        } catch (ContractException | TimeoutException | InterruptedException e) {
            throw new RuntimeException("Error deleting task from blockchain", e);
        }
    }
}