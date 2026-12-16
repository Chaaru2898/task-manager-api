package com.chaaru.taskmanager.service;

import com.chaaru.taskmanager.dto.TaskRequest;
import com.chaaru.taskmanager.dto.TaskResponse;
import com.chaaru.taskmanager.exception.ResourceNotFoundException;
import com.chaaru.taskmanager.model.Task;
import com.chaaru.taskmanager.model.TaskPriority;
import com.chaaru.taskmanager.model.TaskStatus;
import com.chaaru.taskmanager.model.User;
import com.chaaru.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    private TaskService taskService;
    private User owner;
    private User otherUser;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository);
        owner = new User("chaaru", "chaaru@example.com", "secret");
        owner.setId(1L);
        otherUser = new User("someone-else", "other@example.com", "secret");
        otherUser.setId(2L);
    }

    @Test
    void createTask_defaultsStatusAndPriority() {
        TaskRequest request = new TaskRequest("Write tests", "Cover the service", null, null, null);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            t.setId(10L);
            return t;
        });

        TaskResponse response = taskService.createTask(request, owner);

        assertEquals(TaskStatus.TODO, response.status());
        assertEquals(TaskPriority.MEDIUM, response.priority());
        assertEquals("chaaru", response.ownerUsername());
        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        assertEquals(owner, captor.getValue().getOwner());
    }

    @Test
    void getTasks_filtersByStatus() {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Done task");
        task.setStatus(TaskStatus.DONE);
        task.setPriority(TaskPriority.LOW);
        task.setOwner(owner);
        when(taskRepository.findByOwnerAndStatus(owner, TaskStatus.DONE, PageRequest.of(0, 20)))
                .thenReturn(new PageImpl<>(List.of(task)));

        Page<TaskResponse> page = taskService.getTasks(owner, TaskStatus.DONE, null, PageRequest.of(0, 20));

        assertEquals(1, page.getTotalElements());
        assertEquals(TaskStatus.DONE, page.getContent().get(0).status());
    }

    @Test
    void getTaskById_throwsWhenTaskBelongsToAnotherUser() {
        when(taskRepository.findByIdAndOwner(99L, owner)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(99L, owner));
    }

    @Test
    void updateTask_updatesFields() {
        Task existing = new Task();
        existing.setId(5L);
        existing.setTitle("Old");
        existing.setStatus(TaskStatus.TODO);
        existing.setPriority(TaskPriority.LOW);
        existing.setOwner(owner);
        when(taskRepository.findByIdAndOwner(5L, owner)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskRequest request = new TaskRequest("New title", "New desc",
                TaskStatus.IN_PROGRESS, TaskPriority.HIGH, null);
        TaskResponse response = taskService.updateTask(5L, request, owner);

        assertEquals("New title", response.title());
        assertEquals(TaskStatus.IN_PROGRESS, response.status());
        assertEquals(TaskPriority.HIGH, response.priority());
    }

    @Test
    void deleteTask_throwsWhenNotOwned() {
        when(taskRepository.findByIdAndOwner(7L, otherUser)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.deleteTask(7L, otherUser));
    }
}
