package com.example.ticket_server.seat.service;

import com.example.ticket_server.seat.dto.SeatDto;
import com.example.ticket_server.seat.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;

    // 1. cacheNames (또는 value): "seat"라는 이름의 상자에 저장
    // 2. key: 스케줄 ID 별로 따로 저장해야 하므로 key를 설정
    // 3. cacheManager: RedisConfig에서 설정한 매니저 (생략시 기본값)
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "seats", key = "#scheduleId")
    public List<SeatDto> getSeats(Long scheduleId) {
        // 로그를 찍어서 진짜 DB에 가는지 확인해봅시다.
        System.out.println("DB 접근 발생! (캐시 없음) - scheduleId: " + scheduleId);

        return seatRepository.findAllByScheduleId(scheduleId).stream()
                .map(SeatDto::Response)
                .collect(Collectors.toList());
    }
}
