package com.todolist.Todolist_BE.utils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.todolist.Todolist_BE.enums.PriorityEnum;
import com.todolist.Todolist_BE.enums.TimeSlotEnum;
import com.todolist.Todolist_BE.models.MongoDB.Daily;
import com.todolist.Todolist_BE.responses.DailyResponse;
import com.todolist.Todolist_BE.responses.DailyStatsResponse;

/**
 * Biến danh sách document Daily (chỉ có những ngày job đã ghi) thành đủ MỌI ngày trong khoảng,
 * ngày thiếu điền số 0, rồi cộng tổng.
 */
public final class DailyStatsAssembler {


    public static DailyStatsResponse assemble(LocalDate from, LocalDate to, List<Daily> docs) {
        Map<LocalDate, Daily> byDate = new HashMap<>();
        for (Daily d : docs) {
            byDate.putIfAbsent(d.getDate(), d);
        }

        Map<String, Integer> totalByPriority = zeros(priorityKeys());
        Map<String, Integer> totalBySlot = zeros(slotKeys());
        List<DailyResponse> days = new ArrayList<>();
        int created = 0;
        int completed = 0;
        int overdueNow = 0;

        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            Daily doc = byDate.get(date);
            DailyResponse day = DailyResponse.builder()
                    .date(date)
                    .created(doc == null ? 0 : doc.getCreated())
                    .completed(doc == null ? 0 : doc.getCompleted())
                    .overdue(doc == null ? 0 : doc.getOverdue())
                    .completedByPriority(fill(doc == null ? null : doc.getCompletedByPriority(), priorityKeys()))
                    .completedBySlot(fill(doc == null ? null : doc.getCompletedBySlot(), slotKeys()))
                    .build();
            days.add(day);

            created += day.getCreated();
            completed += day.getCompleted();
            overdueNow = day.getOverdue(); // lấy giá trị của ngày cuối cùng
            day.getCompletedByPriority().forEach((k, v) -> totalByPriority.merge(k, v, Integer::sum));
            day.getCompletedBySlot().forEach((k, v) -> totalBySlot.merge(k, v, Integer::sum));
        }

        long dayCount = ChronoUnit.DAYS.between(from, to) + 1;
        double average = dayCount <= 0 ? 0 : Math.round(completed * 10.0 / dayCount) / 10.0;

        TimeSlotEnum best = null;
        int max = 0;
        for (TimeSlotEnum slot : TimeSlotEnum.values()) {
            int v = totalBySlot.getOrDefault(slot.name(), 0);
            if (v > max) {
                max = v;
                best = slot;
            }
        }

        return DailyStatsResponse.builder()
                .from(from)
                .to(to)
                .days(days)
                .totalCreated(created)
                .totalCompleted(completed)
                .averageCompletedPerDay(average)
                .overdueNow(overdueNow)
                .completedByPriority(totalByPriority)
                .completedBySlot(totalBySlot)
                .bestSlot(best)
                .build();
    }

    private static List<String> priorityKeys() {
        List<String> keys = new ArrayList<>();
        for (PriorityEnum p : PriorityEnum.values()) {
            keys.add(p.name());
        }
        return keys;
    }

    private static List<String> slotKeys() {
        List<String> keys = new ArrayList<>();
        for (TimeSlotEnum s : TimeSlotEnum.values()) {
            keys.add(s.name());
        }
        return keys;
    }

    private static Map<String, Integer> zeros(List<String> keys) {
        Map<String, Integer> map = new LinkedHashMap<>();
        keys.forEach(k -> map.put(k, 0));
        return map;
    }

    /** Mongo chỉ lưu key có giá trị, ở đây bổ sung key thiếu bằng 0 để frontend không phải kiểm tra null. */
    private static Map<String, Integer> fill(Map<String, Integer> stored, List<String> keys) {
        Map<String, Integer> map = zeros(keys);
        if (stored != null) {
            stored.forEach((k, v) -> {
                if (map.containsKey(k)) {
                    map.put(k, v == null ? 0 : v);
                }
            });
        }
        return map;
    }
}
