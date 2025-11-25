package com.example.todo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.todo.entity.Block;
import com.example.todo.entity.Task;
import com.example.todo.service.TaskService;
import com.example.todo.service.TaskBlockService;

import java.util.List;


@Controller
public class TaskController {

    private final TaskService taskService;
    private final TaskBlockService taskBlockService;

    public TaskController(TaskService taskService, TaskBlockService taskBlockService) {
        this.taskService = taskService;
        this.taskBlockService = taskBlockService;
    }

    @GetMapping("/")
    public String showTodoPage(Model model) {
        model.addAttribute("project", new Task());
        model.addAttribute("blockHash", new Block());
        return "hello";
    }

    @GetMapping(value = "/", produces = "application/json")
    @ResponseBody
    public List<TaskBlockService.TaskWithHash> getAllTasks() {
        return taskBlockService.getAllTasksWithHashes();
    }

    @PostMapping("/createTask")
    @ResponseBody
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        Task savedTask = taskService.createNewTask(task);
        return ResponseEntity.ok(savedTask);
    }

    @GetMapping("/completed")
    @ResponseBody
    public ResponseEntity<List<Task>> getAllCompletedTasks() {
        return ResponseEntity.ok(taskService.findAllCompletedTask());
    }

    @GetMapping("/incomplete")
    @ResponseBody
    public ResponseEntity<List<Task>> getAllIncompleteTasks() {
        return ResponseEntity.ok(taskService.findAllInCompleteTask());
    }

    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody Task task) {
        task.setId(id);
        return ResponseEntity.ok(taskService.updateTask(task));
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Boolean> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(true);
    }
}