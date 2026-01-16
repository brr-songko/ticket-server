package com.example.ticket_server.booking.service;

import com.example.ticket_server.booking.RedissonLockBookingFacade;
import com.example.ticket_server.booking.repository.BookingRepository;
import com.example.ticket_server.entity.Seat;
import com.example.ticket_server.seat.repository.SeatRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BookingServiceTest {
    @Autowired BookingService bookingService;
    @Autowired RedissonLockBookingFacade redissonLockBookingFacade;
    @Autowired SeatRepository seatRepository;
    @Autowired BookingRepository bookingRepository;

    private Long seatId;

    @BeforeEach
    void setUp() {
        // 테스트용 좌석 1개 생성 (id: 1L)
        Seat seat = Seat.builder()
                .scheduleId(1L)
                .seatNo(1)
                .status("AVAILABLE")
                .price(BigDecimal.valueOf(10000))
                .build();
        Seat savedSeat = seatRepository.save(seat);
        this.seatId = savedSeat.getId();

        // 예약 내역 초기화
        bookingRepository.deleteAll();
    }

    @Test
    @DisplayName("동시에 100명이 예약 요청을 하면 딱 1명만 성공해야 한다.")
    void concurrencyTest() throws InterruptedException {
        //given
        int threadCount = 100;
        //멀티스레드 환경을 만들어주는 도구 (32개 스레드 풀)
        ExecutorService executorService = Executors.newFixedThreadPool(32);
        //100개 요청이 끝날 때까지 기다려주는 도구
        CountDownLatch latch = new CountDownLatch(threadCount);

        //when
        for (int i = 0; i < threadCount; i++) {
            long userId = i;
            executorService.submit(() -> {
                try {
                    // 1번 좌석을 예약 시도
                    redissonLockBookingFacade.reserveSeat(userId, this.seatId);
                } catch (Exception e) {
                    // 이미 예약되었따는 에러는 무시
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(); // 100명 다 끝날 때까지 대기

        //then
        long count = bookingRepository.count();
        System.out.println("최종 예약 성공 건수: " + count + "명");

        // 우리는 1명이길 기대하지만, 실제로는 실패할 것이다.
        assertEquals(1, count);
    }

    @AfterEach
    void teatDown() {
        bookingRepository.deleteAllInBatch();
        seatRepository.deleteAllInBatch();
    }
}