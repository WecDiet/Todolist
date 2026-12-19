package com.todolist.Todolist_BE.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.todolist.Todolist_BE.models.Category;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    
}
