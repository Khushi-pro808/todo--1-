package com.example.todo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.todo.entity.Task;
import com.example.todo.service.BlockService;
import com.example.todo.service.TaskService;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class ApiTaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private BlockService blockService;

    @GetMapping
    public ResponseEntity<List<Task>> list() {
        return ResponseEntity.ok(taskService.getAllTask());
    }

    @PostMapping
    public ResponseEntity<Task> create(@RequestBody Task task) {
        Task saved = taskService.createNewTask(task);
        blockService.appendBlock("CREATE", saved.getId(), taskToString(saved));
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> get(@PathVariable Long id) {
        return ResponseEntity.of(taskService.getAllTask().stream().filter(t -> t.getId().equals(id)).findFirst());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> update(@PathVariable Long id, @RequestBody Task task) {
        task.setId(id);
        Task updated = taskService.updateTask(task);
        blockService.appendBlock("UPDATE", updated.getId(), taskToString(updated));
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> delete(@PathVariable Long id) {
        taskService.deleteTask(id);
        blockService.appendBlock("DELETE", id, "deleted");
        return ResponseEntity.ok(true);
    }

    private String taskToString(Task t) {
        if (t == null) return "";
        return "Task[id=" + t.getId() + ",name=" + t.getName() + ",desc=" + t.getDescription() + ",status=" + t.getStatus() + "]";
    }
}
