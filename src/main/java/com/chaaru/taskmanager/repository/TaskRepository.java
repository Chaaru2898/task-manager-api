package com.chaaru.taskmanager.repository;

import com.chaaru.taskmanager.model.Task;
import com.chaaru.taskmanager.model.TaskPriority;
import com.chaaru.taskmanager.model.TaskStatus;
import com.chaaru.taskmanager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByOwner(User owner, Pageable pageable);

    Page<Task> findByOwnerAndStatus(User owner, TaskStatus status, Pageable pageable);

    Page<Task> findByOwnerAndPriority(User owner, TaskPriority priority, Pageable pageable);

    Page<Task> findByOwnerAndStatusAndPriority(User owner, TaskStatus status, TaskPriority priority,
                                               Pageable pageable);

    Optional<Task> findByIdAndOwner(Long id, User owner);
}
