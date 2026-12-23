package com.todolist.Todolist_BE.utils;

import java.time.LocalDate;

import com.todolist.Todolist_BE.exceptions.BadRequestException;

public final class DateRanges {
    /**
     * Khoảng [from, to] phải hợp lệ và không dài quá MỘT NĂM THEO LỊCH.
     * Dùng plusYears thay vì một con số cố định (365/366) nên tự đúng với năm nhuận:
     * 20/12/2027 -> 20/12/2028 vẫn hợp lệ dù khoảng này có tới 367 ngày (có 29/2/2028).
     */
    public static void requireWithinOneYear(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BadRequestException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc");
        }
        if (to.isAfter(from.plusYears(1))) {
            throw new BadRequestException("Khoảng thống kê tối đa 1 năm");
        }
    }
}
