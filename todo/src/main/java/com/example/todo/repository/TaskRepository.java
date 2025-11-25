package com.example.todo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.todo.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    public Optional<Task> findById(Long id);
    // find by name (entity field is 'name')
    public Task findByName(String name);

    // helper methods for status-based queries - project uses status string equals "completed"
    default List<Task> findByCompletedTrue() {
        return findAll().stream().filter(t -> "completed".equals(t.getStatus())).toList();
    }

    default List<Task> findByCompletedFalse() {
        return findAll().stream().filter(t -> !"completed".equals(t.getStatus())).toList();
    }

}