package com.example.ticket_server.booking;

import com.example.ticket_server.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RedissonLockBookingFacade {

    private final RedissonClient redissonClient;
    private final BookingService bookingService;

    public void reserveSeat(Long userId, Long seatId) {
        // 1. 락 이름 정의 (좌석별로 락을 걸어야 함)
        RLock lock = redissonClient.getLock("seat_lock:" + seatId);

        try {
            // 2. 락 획득 시도 (최대 10초 기다리고, 획득하면 3초 동안 점유)
            // tryLock(waitTime, leaseTime, TimeUnit)
            boolean available = lock.tryLock(10, 3, TimeUnit.SECONDS);

            if (!available) {
                System.out.println("락 획득 실패");
                return;
            }

            // 3. 락 획득 성공 시 -> 실제 비즈니스 로직 수행
            bookingService.reserveSeat(userId, seatId);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            // 4. 락 해제 (반드시 finally 에서!)
            // 내 락인지 확인하고 해제 (혹시나 락 시간이 만료돼서 남이 쓰고 있을 수도 있으니)
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
