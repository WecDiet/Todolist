package com.todolist.Todolist_BE.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.todolist.Todolist_BE.models.MongoDB.Daily;

public interface IDailyRepository extends MongoRepository<Daily, String>  {
    /**
     * Thống kê của một user trong khoảng ngày [from, to], ngày cũ trước.
     * $gte/$lte = lớn hơn hoặc bằng / nhỏ hơn hoặc bằng. Index 'user_date' (userId, date) phục vụ đúng truy vấn này.
     */
    @Query(value = "{ 'userId': ?0, 'date': { $gte: ?1, $lte: ?2 } }", sort = "{ 'date': 1 }")
    List<Daily> findRange(String userId, LocalDate from, LocalDate to);
}
