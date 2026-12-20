package com.todolist.Todolist_BE.services.Subtask;

import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.todolist.Todolist_BE.exceptions.ResourceNotFoundException;
import com.todolist.Todolist_BE.models.Subtask;
import com.todolist.Todolist_BE.models.Task;
import com.todolist.Todolist_BE.repositories.ITaskRepository;
import com.todolist.Todolist_BE.requests.SubtaskRequest;
import com.todolist.Todolist_BE.responses.SubtaskResponse;

import lombok.RequiredArgsConstructor;

/** Subtask là một phần của Task: luôn đi qua task (đã kiểm tra chủ sở hữu) để thêm/sửa/xóa. */
@Service
@RequiredArgsConstructor
public class SubtaskService implements ISubtaskService {

    private final ITaskRepository iTaskRepository;

    @Override
    @Transactional
    public SubtaskResponse addSubtask(UUID userId, UUID taskId, SubtaskRequest request) {
        Task task = iTaskRepository.findByIdAndUserId(userId, taskId).orElseThrow(
            () -> new ResourceNotFoundException("Subtask not found.")
        );

        int next = task.getSubtasks().stream()
                    .map(Subtask::getPosition)
                    .filter(Objects::nonNull)
                    .max(Integer::compare)
                    .orElse(0) + 1;
        Subtask subtask = Subtask.builder()
                .title(request.getTitle().trim())
                .done(Boolean.TRUE.equals(request.getDone()))
                .position(request.getPosition() != null ? request.getPosition() : next)
                .build();
        task.addSubtask(subtask);
        iTaskRepository.saveAndFlush(task);
        return  SubtaskResponse.from(subtask);
    }

    @Override
    @Transactional
    public SubtaskResponse updateSubtask(UUID userId, UUID taskId, UUID subtaskId, SubtaskRequest request) {
        Task task = iTaskRepository.findByIdAndUserId(userId, taskId).orElseThrow(
            () -> new ResourceNotFoundException("Subtask not found.")
        );

        Subtask subtask = task.getSubtasks().stream()
                .filter(st -> st.getId().equals(subtaskId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Subtask not found"));
        subtask.setTitle(request.getTitle().trim());
        if (request.getDone() != null) {
            subtask.setDone(request.getDone());
        }
        if (request.getPosition() != null) {
            subtask.setPosition(request.getPosition());
        }
        return SubtaskResponse.from(subtask);
    }

    @Override
    @Transactional
    public SubtaskResponse toggleSubtask(UUID userId, UUID taskId, UUID subtaskId) {
        Task task = iTaskRepository.findByIdAndUserId(userId, taskId).orElseThrow(
            () -> new ResourceNotFoundException("Subtask not found.")
        );

        Subtask subtask = task.getSubtasks().stream()
                .filter(st -> st.getId().equals(subtaskId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Subtask not found"));

        subtask.setDone(!subtask.isDone());
        return SubtaskResponse.from(subtask);
    }

    @Override
    @Transactional
    public boolean deleteSubtask(UUID userId, UUID taskId, UUID subtaskId) {
        Task task = iTaskRepository.findByIdAndUserId(userId, taskId).orElseThrow(
            () -> new ResourceNotFoundException("Subtask not found.")
        );

        Subtask subtask = task.getSubtasks().stream()
                .filter(st -> st.getId().equals(subtaskId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Subtask not found"));
        task.removeSubtask(subtask); // orphanRemoval xóa dòng

        return true;
    }


    
}
