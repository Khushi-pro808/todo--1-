package com.example.todo.service;

import org.springframework.stereotype.Service;
import com.example.todo.entity.Task;
import com.example.todo.entity.Block;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TaskBlockService {
    private final TaskService taskService;
    private final BlockService blockService;

    public TaskBlockService(TaskService taskService, BlockService blockService) {
        this.taskService = taskService;
        this.blockService = blockService;
    }

    public Map<Long, String> getTaskHashes() {
        List<Block> blocks = blockService.getAllBlocks();
        return blocks.stream()
                .collect(Collectors.groupingBy(
                    Block::getTaskId,
                    Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> list.get(list.size() - 1).getHash()
                    )
                ));
    }

    public List<TaskWithHash> getAllTasksWithHashes() {
        List<Task> tasks = taskService.getAllTask();
        Map<Long, String> taskHashes = getTaskHashes();
        
        return tasks.stream()
                .map(task -> new TaskWithHash(task, taskHashes.get(task.getId())))
                .collect(Collectors.toList());
    }

    public static class TaskWithHash {
        private final Task task;
        private final String hash;

        public TaskWithHash(Task task, String hash) {
            this.task = task;
            this.hash = hash;
        }

        public Task getTask() {
            return task;
        }

        public String getHash() {
            return hash != null ? hash : "No blocks yet";
        }
    }
}