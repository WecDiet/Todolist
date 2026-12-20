package com.todolist.Todolist_BE.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.todolist.Todolist_BE.models.Tag;

public interface ITagRepository extends JpaRepository<Tag, UUID> {
    @Query("""
            select t from Tag t
            where t.user.id = :userId
            order by t.name asc
            """)
    List<Tag> findAllByUser(@Param("userId") UUID userId);

    @Query("""
            select t from Tag t
            where t.id = :id and t.user.id = :userId
            """)
    Optional<Tag> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    /** Lấy nhiều thẻ theo danh sách id, chỉ các thẻ thuộc user. */
    @Query("""
            select t from Tag t
            where t.user.id = :userId and t.id in :ids
            """)
    List<Tag> findAllByIds(@Param("userId") UUID userId, @Param("ids") Collection<UUID> ids);

    @Query("""
            select count(t) > 0 from Tag t
            where t.user.id = :userId and lower(t.name) = lower(:name)
            """)
    boolean existsByName(@Param("userId") UUID userId, @Param("name") String name);

    @Query("""
            select count(t) > 0 from Tag t
            where t.user.id = :userId and lower(t.name) = lower(:name) and t.id <> :id
            """)
    boolean existsByNameExcludingId(@Param("userId") UUID userId,
                                    @Param("name") String name,
                                    @Param("id") UUID id);

    /** Gỡ thẻ khỏi mọi task (kể cả task đã xóa mềm) trước khi xóa thẻ. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "delete from task_tags where tag_id = :tagId", nativeQuery = true)
    int detachFromTasks(@Param("tagId") UUID tagId);
}
