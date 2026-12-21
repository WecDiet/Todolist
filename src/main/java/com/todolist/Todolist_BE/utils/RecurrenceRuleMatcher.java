package com.todolist.Todolist_BE.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.EnumSet;
import java.util.Set;

import com.todolist.Todolist_BE.models.RecurrenceRule;

/** Ngày d có rơi vào lịch lặp của rule không? */
public final class RecurrenceRuleMatcher {
    
    public static boolean matches(RecurrenceRule r, LocalDate d) {
        LocalDate start = r.getStartDate();
        if (d.isBefore(start) || (r.getEndDate() != null && d.isAfter(r.getEndDate()))) {
            return false;
        }
        int n = Math.max(1, r.getIntervalValue());

        return switch (r.getFrequency()) {
            case DAILY -> ChronoUnit.DAYS.between(start, d) % n == 0;

            case WEEKLY -> {
                LocalDate w0 = start.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate w1 = d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                if (ChronoUnit.WEEKS.between(w0, w1) % n != 0) {
                    yield false;
                }
                // không chọn thứ nào thì lấy thứ của ngày bắt đầu
                Set<DayOfWeek> days = r.getDaysOfWeek().isEmpty()
                        ? EnumSet.of(start.getDayOfWeek())
                        : r.getDaysOfWeek();
                yield days.contains(d.getDayOfWeek());
            }

            case MONTHLY -> {
                long months = ChronoUnit.MONTHS.between(YearMonth.from(start), YearMonth.from(d));
                if (months % n != 0) {
                    yield false;
                }
                int wanted = r.getDayOfMonth() != null ? r.getDayOfMonth() : start.getDayOfMonth();
                // tháng ngắn hơn (vd ngày 31 vào tháng 2) thì lấy ngày cuối tháng
                yield d.getDayOfMonth() == Math.min(wanted, d.lengthOfMonth());
            }
        };
    }
}
