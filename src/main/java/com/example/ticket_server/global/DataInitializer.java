package com.example.ticket_server.global;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        // 1. 이미 데이터가 있으면 건너뜀 (중복 생성 방지)
        Integer count = jdbcTemplate.queryForObject("SELECT count(*) FROM concert", Integer.class);
        if (count != null && count > 0) {
            System.out.println("데이터가 이미 존재합니다. 초기화를 건너뜁니다.");
            return;
        }

        System.out.println("대용량 데이터 생성을 시작합니다... (약 5~10초 소요)");
        long startTime = System.currentTimeMillis();

        // 2. 공연(Concert) 생성 - 1개
        jdbcTemplate.update("INSERT INTO concert (title, description) VALUES (?,?)", "아이유 콘서트 2026", "잠실 주경기장");

        // 방금 넣은 공연의 ID 가져오기
        Long concertId = jdbcTemplate.queryForObject("SELECT last_insert_id()", Long.class);

        // 3. 공연 일정(Schedule) 생성 - 50 회차 (오늘부터 50일간)
        String scheduleSql = "INSERT INTO concert_schedule (concert_id, concert_date, available_seats) VALUES (?,?,?)";
        List<Object[]> scheduleArgs = new ArrayList<>();

        for (int i = 1; i <= 50; i++) {
            scheduleArgs.add(new Object[] {
                    concertId,
                    LocalDateTime.now().plusDays(i),
                    4000 // 회차당 4,000석
            });
        }
        jdbcTemplate.batchUpdate(scheduleSql, scheduleArgs);

        List<Long> scheduleIds = jdbcTemplate.queryForList("SELECT id FROM concert_schedule WHERE concert_id = ?", Long.class, concertId);

        // 4. 좌석(Seat) 생성 - 핵심 구간
        // 50 회차 * 4000석 = 200,000건 데이터 생성
        String seatSql = "INSERT INTO seat (schedule_id, seat_no, price, status) VALUES (?,?,?,?)";
        List<Object[]> seatArgs = new ArrayList<>();

        // 배치 사이즈를 1000개로 잡고 끊어서 전송 (메모리 효율 때문)
        int batchSize = 1000;
        int totalCount = 0;

        for (Long scheduleId : scheduleIds) {
            for (int seatNo = 1; seatNo <= 4000; seatNo++) {
                seatArgs.add(new Object[]{scheduleId, seatNo, 100000, "AVAILABLE"});

                //리스트에 1000개 찰 때마다 DB로 발사
                if (seatArgs.size() == batchSize) {
                    jdbcTemplate.batchUpdate(seatSql, seatArgs);
                    seatArgs.clear();
                    totalCount += batchSize;
                }
            }
        }

        // 남은 데이터 마저 넣기
        if (!seatArgs.isEmpty()) {
            jdbcTemplate.batchUpdate(seatSql, seatArgs);
            totalCount += seatArgs.size();
        }

        long endTime = System.currentTimeMillis();
        System.out.println("데이터 생성 완료!");
        System.out.println("총 생성 좌석 수 : " + totalCount + "개");
        System.out.println("걸린 시간: " + (endTime - startTime) + "ms");
    }
}
