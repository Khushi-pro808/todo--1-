package com.example.todo.chaincode;

import org.hyperledger.fabric.contract.Context;

/**
 * TodoInterface defines the contract for blockchain-based todo task management.
 * Implementations must provide methods for CRUD operations, filtering, and history tracking.
 */
public interface TodoInterface {

    /**
     * Initialize the ledger with default values (task counter).
     * @param ctx The chaincode context
     * @return Initialization status message
     */
    String initLedger(final Context ctx);

    /**
     * Create a new task and store it on the ledger.
     * @param ctx The chaincode context
     * @param name Task name (required)
     * @param description Task description (optional)
     * @param startDate Task start date (optional)
     * @param endDate Task end date (optional)
     * @param priority Task priority level (optional)
     * @param status Task status (optional)
     * @return JSON representation of the created task
     */
    String createTask(final Context ctx, String name, String description, 
                      String startDate, String endDate, String priority, String status);

    /**
     * Retrieve a task by its ID.
     * @param ctx The chaincode context
     * @param taskId The ID of the task to retrieve
     * @return JSON representation of the task
     */
    String getTask(final Context ctx, long taskId);

    /**
     * Retrieve all tasks from the ledger.
     * @param ctx The chaincode context
     * @return JSON array of all tasks
     */
    String getAllTasks(final Context ctx);

    /**
     * Update an existing task with new values.
     * @param ctx The chaincode context
     * @param taskId The ID of the task to update
     * @param name Updated task name
     * @param description Updated task description
     * @param startDate Updated task start date
     * @param endDate Updated task end date
     * @param priority Updated task priority
     * @param status Updated task status
     * @return JSON representation of the updated task
     */
    String updateTask(final Context ctx, long taskId, String name, String description,
                      String startDate, String endDate, String priority, String status);

    /**
     * Delete a task from the ledger.
     * @param ctx The chaincode context
     * @param taskId The ID of the task to delete
     * @return Deletion confirmation message
     */
    String deleteTask(final Context ctx, long taskId);

    /**
     * Retrieve all tasks filtered by status.
     * @param ctx The chaincode context
     * @param status The status to filter by
     * @return JSON array of tasks matching the status
     */
    String getTasksByStatus(final Context ctx, String status);

    /**
     * Retrieve all tasks filtered by priority.
     * @param ctx The chaincode context
     * @param priority The priority level to filter by
     * @return JSON array of tasks matching the priority
     */
    String getTasksByPriority(final Context ctx, String priority);

    /**
     * Mark a task as completed.
     * @param ctx The chaincode context
     * @param taskId The ID of the task to mark as completed
     * @return JSON representation of the updated task
     */
    String markTaskCompleted(final Context ctx, long taskId);

    /**
     * Retrieve the transaction history of a task.
     * @param ctx The chaincode context
     * @param taskId The ID of the task to retrieve history for
     * @return JSON representation of the task history
     */
    String getTaskHistory(final Context ctx, long taskId);
}
