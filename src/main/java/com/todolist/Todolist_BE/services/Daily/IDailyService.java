package com.todolist.Todolist_BE.services.Daily;

import java.time.LocalDate;
import java.util.UUID;

import com.todolist.Todolist_BE.responses.DailyStatsResponse;

public interface IDailyService {
    void refreshDaily(UUID userId, LocalDate date);
    DailyStatsResponse range(UUID userId, LocalDate from, LocalDate to);
    int rebuild(UUID userId, LocalDate from, LocalDate to);
}
