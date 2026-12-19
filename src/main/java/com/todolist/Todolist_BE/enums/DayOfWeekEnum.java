package com.todolist.Todolist_BE.enums;

import java.time.DayOfWeek;

public enum DayOfWeekEnum {
    MONDAY,     // thứ hai
    TUESDAY,    // thứ ba
    WEDNESDAY,  // thứ tư
    THURSDAY,   // thứ năm
    FRIDAY,     // thứ sáu
    SATURDAY,   // thứ bảy
    SUNDAY;     // chủ nhật

    // Chuyển từ java.time.DayOfWeek (dùng khi kiểm tra ngày sinh task lặp)
    public static DayOfWeekEnum from(DayOfWeek day) {
        return valueOf(day.name());
    }

    // Chuyển sang java.time.DayOfWeek
    public java.time.DayOfWeek toJavaTime() {
        return java.time.DayOfWeek.valueOf(name());
    }
}
