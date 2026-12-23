package com.todolist.Todolist_BE.repositories;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.todolist.Todolist_BE.models.Plan;
import com.todolist.Todolist_BE.models.Task;

/**
 * Task có @SQLRestriction("deleted_at is null") nên mọi truy vấn JPQL tự bỏ qua task đã xóa mềm.
 * Các thao tác cần "nhìn thấy" task đã xóa (xóa mềm, hoàn tác, kiểm tra trùng lịch lặp) dùng native query.
 */
public interface ITaskRepository extends JpaRepository<Task, UUID> , JpaSpecificationExecutor<Task>{

    /** Lấy task theo id, chỉ khi thuộc về user. Nạp sẵn category và plan để tránh truy vấn thừa. */
    @EntityGraph(attributePaths = {"category", "plan"})
    @Query("""
            select t from Task t
            where t.id = :id and t.user.id = :userId
            """)
    Optional<Task> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

            
    @EntityGraph(attributePaths = {"category", "plan"})
    Page<Task> findAll(Specification<Task> spec, Pageable pageable);

    /**
     * Cả tuần bằng một truy vấn. Không order by time_slot trong SQL vì enum lưu dạng chữ
     * (AFTERNOON sẽ đứng trước MORNING); service nhóm theo buổi rồi sắp theo position.
     */
    @EntityGraph(attributePaths = {"category", "plan"})
    @Query("""
            select t from Task t
            where t.user.id = :userId
              and t.scheduledDate between :from and :to
            order by t.scheduledDate, t.position
            """)
    List<Task> findWeek(@Param("userId") UUID userId,
                        @Param("from") LocalDate from,
                        @Param("to") LocalDate to);

    /** Backlog: việc chưa xếp lịch và chưa xong. */
    @EntityGraph(attributePaths = {"category", "plan"})
    @Query("""
            select t from Task t
            where t.user.id = :userId
              and t.scheduledDate is null
              and t.status <> com.todolist.Todolist_BE.enums.TaskEnum.DONE
            order by t.createdAt desc
            """)
    List<Task> findBacklog(@Param("userId") UUID userId);

    @Query("""
            select max(t.position) from Task t
            where t.user.id = :userId and t.scheduledDate = :date and t.timeSlot = :slot
            """)
    Double maxPosition(@Param("userId") UUID userId,
                       @Param("date") LocalDate date,
                       @Param("slot") com.todolist.Todolist_BE.enums.TimeSlotEnum slot);

    @Query("""
            select max(t.position) from Task t
            where t.user.id = :userId and t.scheduledDate = :date and t.timeSlot is null
            """)
    Double maxPositionNoSlot(@Param("userId") UUID userId, @Param("date") LocalDate date);

    /** Mỗi dòng: [planId, tổng task, số task DONE]. */
    @Query("""
            select t.plan.id, count(t),
                   sum(case when t.status = com.todolist.Todolist_BE.enums.TaskEnum.DONE then 1 else 0 end)
            from Task t
            where t.plan.id in :planIds
            group by t.plan.id
            """)
    List<Object[]> progressByPlanIds(@Param("planIds") Collection<UUID> planIds);

    /** Việc đến giờ nhắc, chưa nhắc, chưa xong (cho ReminderJob). */
    @Query("""
            select t from Task t join fetch t.user
            where t.remindAt <= :now
              and t.reminded = false
              and t.status <> com.todolist.Todolist_BE.enums.TaskEnum.DONE
            order by t.remindAt
            """)
    List<Task> findDueReminders(@Param("now") Instant now, Pageable page);

    // ---------- xóa mềm / hoàn tác (native để không bị @SQLRestriction và không kích hoạt cascade) ----------

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            update tasks set deleted_at = now(), version = coalesce(version, 0) + 1
            where id = :id and user_id = :userId and deleted_at is null
            """, nativeQuery = true)
    int softDelete(@Param("id") UUID id, @Param("userId") UUID userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            update tasks set deleted_at = null, version = coalesce(version, 0) + 1
            where id = :id and user_id = :userId and deleted_at is not null
            """, nativeQuery = true)
    int restore(@Param("id") UUID id, @Param("userId") UUID userId);

    // ---------- gỡ liên kết trước khi xóa danh mục / kế hoạch / rule ----------

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "update tasks set category_id = null where category_id = :categoryId", nativeQuery = true)
    int detachCategory(@Param("categoryId") UUID categoryId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "update tasks set plan_id = null where plan_id = :planId", nativeQuery = true)
    int detachPlan(@Param("planId") UUID planId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "update tasks set recurrence_rule_id = null where recurrence_rule_id = :ruleId", nativeQuery = true)
    int detachRule(@Param("ruleId") UUID ruleId);

    /** Chuyển các việc chưa xong từ kế hoạch này sang kế hoạch khác. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Task t set t.plan = :target
            where t.plan = :source
              and t.status <> com.todolist.Todolist_BE.enums.TaskEnum.DONE
            """)
    int moveUnfinished(@Param("source") Plan source, @Param("target") Plan target);

    // ---------- việc lặp ----------

    /** Đếm cả bản đã xóa mềm: người dùng đã xóa một lần lặp thì job không sinh lại. */
    @Query(value = """
            select count(*) from tasks
            where recurrence_rule_id = :ruleId and scheduled_date = :date
            """, nativeQuery = true)
    long countOccurrences(@Param("ruleId") UUID ruleId, @Param("date") LocalDate date);

    String FUTURE_OCCURRENCES = """
            select id from tasks
            where recurrence_rule_id = :ruleId and scheduled_date > :today
              and status = 'TODO' and deleted_at is null
            """;

    /** Ba lệnh dưới xóa cứng các lần lặp TƯƠNG LAI chưa làm (lần đã người dùng xóa mềm vẫn giữ làm dấu). */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "delete from sub_tasks where task_id in (" + FUTURE_OCCURRENCES + ")", nativeQuery = true)
    int purgeFutureSubtasks(@Param("ruleId") UUID ruleId, @Param("today") LocalDate today);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "delete from task_tags where task_id in (" + FUTURE_OCCURRENCES + ")", nativeQuery = true)
    int purgeFutureTags(@Param("ruleId") UUID ruleId, @Param("today") LocalDate today);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            delete from tasks
            where recurrence_rule_id = :ruleId and scheduled_date > :today
              and status = 'TODO' and deleted_at is null
            """, nativeQuery = true)
    int purgeFutureTasks(@Param("ruleId") UUID ruleId, @Param("today") LocalDate today);



    /**
    * Các truy vấn đếm phục vụ thống kê. Khoảng thời gian là nửa mở [from, to).
    * Task đã xóa mềm tự bị loại nhờ @SQLRestriction trên entity Task.
    */

    /** Số task NGƯỜI DÙNG tạo trong khoảng. Bỏ qua task do rule lặp sinh ra trước 14 ngày, nếu không số "đã tạo" bị phình. */
    @Query("""
            select count(t) from Task t
            where t.user.id = :userId
              and t.recurrenceRule is null
              and t.createdAt >= :from and t.createdAt < :to
            """)
    long countCreated(@Param("userId") UUID userId,
                      @Param("from") Instant from,
                      @Param("to") Instant to);

    /** Số task hoàn thành trong khoảng (tính theo completedAt, không phải ngày tạo hay ngày dự định). */
    @Query("""
            select count(t) from Task t
            where t.user.id = :userId
              and t.completedAt >= :from and t.completedAt < :to
            """)
    long countCompleted(@Param("userId") UUID userId,
                        @Param("from") Instant from,
                        @Param("to") Instant to);

    /** Mỗi dòng: [PriorityEnum, Long]. */
    @Query("""
            select t.priority, count(t) from Task t
            where t.user.id = :userId
              and t.completedAt >= :from and t.completedAt < :to
            group by t.priority
            """)
    List<Object[]> completedByPriority(@Param("userId") UUID userId,
                                       @Param("from") Instant from,
                                       @Param("to") Instant to);

    /** Mỗi dòng: [TimeSlotEnum, Long]. Task không có buổi thì bỏ qua. */
    @Query("""
            select t.timeSlot, count(t) from Task t
            where t.user.id = :userId
              and t.timeSlot is not null
              and t.completedAt >= :from and t.completedAt < :to
            group by t.timeSlot
            """)
    List<Object[]> completedBySlot(@Param("userId") UUID userId,
                                   @Param("from") Instant from,
                                   @Param("to") Instant to);

    /**
     * Tồn kho: số task đã quá hạn tính đến cuối ngày mà vẫn chưa xong.
     * Khác với created/completed (dòng chảy), không được cộng dồn qua nhiều ngày.
     */
    @Query("""
            select count(t) from Task t
            where t.user.id = :userId
              and t.status <> com.todolist.Todolist_BE.enums.TaskEnum.DONE
              and t.dueDate < :endOfDay
            """)
    long countOverdue(@Param("userId") UUID userId, @Param("endOfDay") Instant endOfDay);
}
