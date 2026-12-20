package com.todolist.Todolist_BE.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.todolist.Todolist_BE.models.Category;

public interface ICategoryRepository extends JpaRepository<Category, UUID> {
    
    /** Danh sách danh mục của một user, sắp theo tên A-Z. */
    @Query("""
            select c from Category c
            where c.user.id = :userId
            order by c.name asc
            """)
    List<Category> findAllByUser(@Param("userId") UUID userId);

    /** Lấy danh mục theo id, chỉ khi nó thuộc về user (chặn truy cập dữ liệu của người khác). */
    @Query("""
            select c from Category c
            where c.id = :id and c.user.id = :userId
            """)
    Optional<Category> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    /** Tên đã tồn tại trong user này chưa (không phân biệt hoa thường)? Dùng khi tạo mới. */
    @Query("""
            select count(c) > 0 from Category c
            where c.user.id = :userId and lower(c.name) = lower(:name)
            """)
    boolean existsByName(@Param("userId") UUID userId, @Param("name") String name);

    /** Như trên nhưng bỏ qua chính danh mục đang sửa. Dùng khi cập nhật. */
    @Query("""
            select count(c) > 0 from Category c
            where c.user.id = :userId and lower(c.name) = lower(:name) and c.id <> :id
            """)
    boolean existsByNameExcludingId(@Param("userId") UUID userId,
                                    @Param("name") String name,
                                    @Param("id") UUID id);
}
