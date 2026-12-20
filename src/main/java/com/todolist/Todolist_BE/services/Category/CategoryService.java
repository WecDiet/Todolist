package com.todolist.Todolist_BE.services.Category;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.todolist.Todolist_BE.exceptions.ConflictException;
import com.todolist.Todolist_BE.exceptions.ResourceNotFoundException;
import com.todolist.Todolist_BE.models.Category;
import com.todolist.Todolist_BE.repositories.ICategoryRepository;
import com.todolist.Todolist_BE.repositories.IRecurrenceRuleRepository;
import com.todolist.Todolist_BE.repositories.ITaskRepository;
import com.todolist.Todolist_BE.repositories.IUserRepository;
import com.todolist.Todolist_BE.requests.CategoryRequest;
import com.todolist.Todolist_BE.responses.CategoryResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService implements ICategoryService {

    private final ICategoryRepository iCategoryRepository;

    private final IUserRepository iUserRepository;

    private final ITaskRepository iTaskRepository;

    private final IRecurrenceRuleRepository iRecurrenceRuleRepository;


    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategory(UUID userId) {
        return iCategoryRepository.findAllByUser(userId).stream()
                .map(CategoryResponse::from).toList();
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(UUID userId, CategoryRequest request) {
        if (iCategoryRepository.existsByName(userId, request.getName().trim())) {
            throw new ConflictException("Danh mục '" + request.getName().trim() + "' đã tồn tại");
        }

        Category category = Category.builder()
                .user(iUserRepository.getReferenceById(userId))
                .name(request.getName().trim())
                .color(request.getColor())
                .build();
        return CategoryResponse.from(iCategoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(UUID userId, UUID id, CategoryRequest request) {
        Category category = iCategoryRepository.findByIdAndUserId(id, userId).orElseThrow(
            () -> new ResourceNotFoundException("Category not found")
        );

        if (iCategoryRepository.existsByNameExcludingId(userId, request.getName().trim(), id)) {
            throw new ConflictException("Danh mục '" + request.getName().trim() + "' đã tồn tại");
        }

        category.setName(request.getName().trim());
        category.setColor(request.getColor());
        return CategoryResponse.from(category);
    }

    @Override
    @Transactional
    public boolean deleteCategory(UUID userId, UUID id) {
        Category category = iCategoryRepository.findByIdAndUserId(id, userId).orElseThrow(
            () -> new ResourceNotFoundException("Category not found")
            
        );

        iTaskRepository.detachCategory(id);
        iRecurrenceRuleRepository.detachCategory(id);
        iCategoryRepository.delete(category);
        return true;
    }
    
}
