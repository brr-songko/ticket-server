package com.example.ticket_server.booking.service;

import com.example.ticket_server.booking.repository.BookingRepository;
import com.example.ticket_server.entity.Booking;
import com.example.ticket_server.entity.Seat;
import com.example.ticket_server.seat.repository.SeatRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public Long reserveSeat(Long userId, Long seatId) {
        //1. 좌석 조회
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new IllegalArgumentException("좌석을 찾을 수 없습니다."));
        //2. 예약 가능 여부 확인
        if (!"AVAILABLE".equals(seat.getStatus())) {
            throw new IllegalStateException("이미 예약된 좌석입니다.");
        }

        //3. 좌석 상태 변경 (더티 체킹)
        seat.reserve("RESERVED");

        //4. 예약 정보 저장
        Booking booking = Booking.builder()
                .userId(userId)
                .seat(seat)
                .status("PENDING")
                .build();

        return bookingRepository.save(booking).getId();
    }
}
