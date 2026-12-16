package com.chaaru.taskmanager.service;

import com.chaaru.taskmanager.dto.TaskRequest;
import com.chaaru.taskmanager.dto.TaskResponse;
import com.chaaru.taskmanager.exception.ResourceNotFoundException;
import com.chaaru.taskmanager.model.Task;
import com.chaaru.taskmanager.model.TaskPriority;
import com.chaaru.taskmanager.model.TaskStatus;
import com.chaaru.taskmanager.model.User;
import com.chaaru.taskmanager.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getTasks(User owner, TaskStatus status, TaskPriority priority, Pageable pageable) {
        Page<Task> page;
        if (status != null && priority != null) {
            page = taskRepository.findByOwnerAndStatusAndPriority(owner, status, priority, pageable);
        } else if (status != null) {
            page = taskRepository.findByOwnerAndStatus(owner, status, pageable);
        } else if (priority != null) {
            page = taskRepository.findByOwnerAndPriority(owner, priority, pageable);
        } else {
            page = taskRepository.findByOwner(owner, pageable);
        }
        return page.map(TaskResponse::from);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id, User owner) {
        return TaskResponse.from(findOwnedTask(id, owner));
    }

    public TaskResponse createTask(TaskRequest request, User owner) {
        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status() != null ? request.status() : TaskStatus.TODO);
        task.setPriority(request.priority() != null ? request.priority() : TaskPriority.MEDIUM);
        task.setDueDate(request.dueDate());
        task.setOwner(owner);
        return TaskResponse.from(taskRepository.save(task));
    }

    public TaskResponse updateTask(Long id, TaskRequest request, User owner) {
        Task task = findOwnedTask(id, owner);
        task.setTitle(request.title());
        task.setDescription(request.description());
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        task.setDueDate(request.dueDate());
        return TaskResponse.from(taskRepository.save(task));
    }

    public void deleteTask(Long id, User owner) {
        taskRepository.delete(findOwnedTask(id, owner));
    }

    private Task findOwnedTask(Long id, User owner) {
        // Ownership is enforced here: a task belonging to another user
        // is indistinguishable from a missing task (404, no leakage).
        return taskRepository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id " + id));
    }
}
