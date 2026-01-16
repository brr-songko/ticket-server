package com.example.ticket_server.seat.controller;

import com.example.ticket_server.seat.dto.SeatDto;
import com.example.ticket_server.seat.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/{scheduleId}")
    public List<SeatDto> getSeats(
            @PathVariable
            Long scheduleId
    ) {
        return seatService.getSeats(scheduleId);
    }
}
