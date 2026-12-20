package com.todolist.Todolist_BE.services.Category;

import java.util.List;
import java.util.UUID;

import com.todolist.Todolist_BE.requests.CategoryRequest;
import com.todolist.Todolist_BE.responses.CategoryResponse;

public interface ICategoryService {
    List<CategoryResponse> listCategory(UUID userId);
    CategoryResponse createCategory(UUID userId, CategoryRequest request);
    CategoryResponse updateCategory(UUID userId, UUID id, CategoryRequest request);
    boolean deleteCategory(UUID userId, UUID id);
}
