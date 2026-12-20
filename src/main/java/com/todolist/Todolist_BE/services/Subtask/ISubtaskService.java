package com.todolist.Todolist_BE.services.Subtask;

import java.util.UUID;

import com.todolist.Todolist_BE.requests.SubtaskRequest;
import com.todolist.Todolist_BE.responses.SubtaskResponse;

public interface ISubtaskService {
    SubtaskResponse addSubtask(UUID userId, UUID taskId, SubtaskRequest request);

    SubtaskResponse updateSubtask(UUID userId, UUID taskId, UUID subtaskId, SubtaskRequest request);

    SubtaskResponse toggleSubtask(UUID userId, UUID taskId, UUID subtaskId);

    boolean deleteSubtask(UUID userId, UUID taskId, UUID subtaskId);
}
