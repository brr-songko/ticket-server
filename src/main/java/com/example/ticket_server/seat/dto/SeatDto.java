package com.example.ticket_server.seat.dto;

import com.example.ticket_server.entity.Seat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatDto {
    private Long id;
    private int seatNo;
    private String status;
    private BigDecimal price;

    public static SeatDto Response(Seat seat) {
        return SeatDto.builder()
                .id(seat.getId())
                .seatNo(seat.getSeatNo())
                .status(seat.getStatus())
                .price(seat.getPrice())
                .build();
    }
}
