package com.todolist.Todolist_BE.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.todolist.Todolist_BE.enums.PlanStatusEnum;
import com.todolist.Todolist_BE.models.Plan;

public interface IPlanRepository extends JpaRepository<Plan, UUID>{
        /** Mọi kế hoạch của user, mới tạo nằm trên. */
    @Query("""
            select p from Plan p
            where p.user.id = :userId
            order by p.createdAt desc
            """)
    List<Plan> findAllByUser(@Param("userId") UUID userId);

    /** Kế hoạch của user theo trạng thái (ACTIVE, COMPLETED...). */
    @Query("""
            select p from Plan p
            where p.user.id = :userId and p.status = :status
            order by p.createdAt desc
            """)
    List<Plan> findAllByUserAndStatus(@Param("userId") UUID userId, @Param("status") PlanStatusEnum status);

    @Query("""
            select p from Plan p
            where p.id = :id and p.user.id = :userId
            """)
    Optional<Plan> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);
}
