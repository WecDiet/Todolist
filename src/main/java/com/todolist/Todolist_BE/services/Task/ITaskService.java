package com.todolist.Todolist_BE.services.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.todolist.Todolist_BE.enums.TaskEnum;
import com.todolist.Todolist_BE.requests.ScheduleRequest;
import com.todolist.Todolist_BE.requests.TaskFilter;
import com.todolist.Todolist_BE.requests.TaskRequest;
import com.todolist.Todolist_BE.responses.PageResponse;
import com.todolist.Todolist_BE.responses.TaskResponse;
import com.todolist.Todolist_BE.responses.WeekResponse;

public interface ITaskService {
    TaskResponse getDetailTask(UUID userId, UUID id);
    PageResponse<TaskResponse> searchTask(UUID userId, TaskFilter filter, int page, int size);
    WeekResponse weekTask(UUID userId, LocalDate anyDayInWeek);
    TaskResponse createTask(UUID userId, TaskRequest request);
    TaskResponse updateTask(UUID userId, UUID id, TaskRequest request);
    boolean deleteTask(UUID userId, UUID id);
    TaskResponse restoreTask(UUID userId, UUID id);
    TaskResponse changeStatus(UUID userId, UUID id, TaskEnum status);
    TaskResponse schedule(UUID userId, UUID id, ScheduleRequest request);
    List<TaskResponse> backlogTask(UUID userId);
    
}
