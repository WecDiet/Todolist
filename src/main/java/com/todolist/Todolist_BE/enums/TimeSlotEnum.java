package com.todolist.Todolist_BE.enums;

public enum TimeSlotEnum {
    MORNING(6, 11),     // sáng
    NOON(11, 14),       // trưa
    AFTERNOON(14, 18),  // chiều
    EVENING(18, 23);    // tối

    private final int startHour;
    private final int endHour;

    TimeSlotEnum(int startHour, int endHour) {
        this.startHour = startHour;
        this.endHour = endHour;
    }
    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }
}
