package com.todolist.Todolist_BE.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.todolist.Todolist_BE.models.RecurrenceRule;

public interface IRecurrenceRuleRepository extends JpaRepository<RecurrenceRule, UUID> {
    @Query("""
            select r from RecurrenceRule r
            where r.user.id = :userId
            order by r.createdAt desc
            """)
    List<RecurrenceRule> findAllByUser(@Param("userId") UUID userId);

    @Query("""
            select r from RecurrenceRule r
            where r.id = :id and r.user.id = :userId
            """)
    Optional<RecurrenceRule> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    /** Id các rule đang bật và còn việc cần sinh trong cửa sổ đến {@code horizon} (cho RecurrenceJob). */
    @Query("""
            select r.id from RecurrenceRule r
            where r.active = true
              and r.startDate <= :horizon
              and (r.generatedUntil is null or r.generatedUntil < :horizon)
              and (r.endDate is null or r.generatedUntil is null or r.generatedUntil < r.endDate)
            """)
    List<UUID> findIdsToGenerate(@Param("horizon") LocalDate horizon);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "update recurrence_rules set category_id = null where category_id = :categoryId", nativeQuery = true)
    int detachCategory(@Param("categoryId") UUID categoryId);
}
