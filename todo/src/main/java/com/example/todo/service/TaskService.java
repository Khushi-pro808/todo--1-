package com.example.todo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.todo.entity.Task;
@Service
public interface TaskService {
    List<Task> getAllTask();
    List<Task> findAllCompletedTask();
    List<Task> findAllInCompleteTask();
    Task createNewTask(Task task);
    Task updateTask(Task task);
    void deleteTask(Long id);
}