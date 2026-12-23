package com.todolist.Todolist_BE.services.Daily;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.todolist.Todolist_BE.configurations.Components.ScheduleComponent;
import com.todolist.Todolist_BE.exceptions.BadRequestException;
import com.todolist.Todolist_BE.models.MongoDB.Daily;
import com.todolist.Todolist_BE.repositories.IDailyRepository;
import com.todolist.Todolist_BE.repositories.ITaskRepository;
import com.todolist.Todolist_BE.responses.DailyStatsResponse;
import com.todolist.Todolist_BE.utils.DailyStatsAssembler;
import com.todolist.Todolist_BE.utils.DateRanges;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DailyService implements IDailyService {
    
    private static final int MAX_DAYS = 365;

    private final ITaskRepository iTaskRepository;
    private final IDailyRepository iDailyRepository;
    private final MongoTemplate mongo;
    private final ScheduleComponent scheduleComponent;

    /** Tính lại thống kê của một user trong một ngày (theo múi giờ cấu hình) rồi ghi vào Mongo. */
    @Override
    public void refreshDaily(UUID userId, LocalDate date) {
        ZoneId zone = scheduleComponent.zone();
        Instant from = date.atStartOfDay(zone).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(zone).toInstant();

        int created = (int) iTaskRepository.countCreated(userId, from, to);
        int completed = (int) iTaskRepository.countCompleted(userId, from, to);
        int overdue = (int) iTaskRepository.countOverdue(userId, to);


        Query query = Query.query(Criteria.where("userId").is(userId.toString()).and("date").is(date));
        Update update = new Update()
                .set("created", created)
                .set("completed", completed)
                .set("overdue", overdue)
                .set("completedByPriority", toMap(iTaskRepository.completedByPriority(userId, from, to)))
                .set("completedBySlot", toMap(iTaskRepository.completedBySlot(userId, from, to)));
        mongo.upsert(query, update, Daily.class);
    }

    /**
     * Thống kê một khoảng ngày (mặc định 7 ngày gần nhất). Nếu khoảng có HÔM NAY thì tính lại hôm nay
     * ngay lúc đọc, nên dashboard luôn thấy số mới nhất chứ không chờ job.
     */
    @Override
    public DailyStatsResponse range(UUID userId, LocalDate from, LocalDate to) {
        LocalDate today = scheduleComponent.today();
                LocalDate end = to != null ? to : today;
                LocalDate start = from != null ? from : end.minusDays(6);
                DateRanges.requireWithinOneYear(start, end);

        if (!today.isBefore(start) && !today.isAfter(end)) {
            refreshDaily(userId, today);
        }

        List<Daily> docs = iDailyRepository.findRange(userId.toString(), start, end);
        return DailyStatsAssembler.assemble(start, end, docs);
    }

    /** Dựng lại thống kê cho một khoảng ngày trong quá khứ (khi job lỡ nhịp hoặc sau khi sửa dữ liệu). */
    @Override
    public int rebuild(UUID userId, LocalDate from, LocalDate to) {
        DateRanges.requireWithinOneYear(from, to);
        if (to.isAfter(scheduleComponent.today())) {
            throw new BadRequestException("Không thể dựng thống kê cho ngày trong tương lai");
        }
        int count = 0;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            refreshDaily(userId, d);
            count++;
        }
        return count;
    }

    /** Mỗi dòng truy vấn là [enum, count] -> {"HIGH": 3}. Key Mongo phải là String nên dùng tên enum. */
    private static Map<String, Integer> toMap(List<Object[]> rows) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            map.put(((Enum<?>) row[0]).name(), ((Number) row[1]).intValue());
        }
        return map;
    }
    
}
