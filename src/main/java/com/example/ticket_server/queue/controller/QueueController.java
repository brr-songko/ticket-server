package com.example.ticket_server.queue.controller;

import com.example.ticket_server.queue.service.QueueService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    // 1. 대기열 등록 (POST)
    @PostMapping
    public String register(@RequestParam Long userId) {
        queueService.registerQueue(userId);
        return "대기열에 등록되었습니다. (User ID: " + userId + ")";
    }

    // 2. 내 순서 조회 (GET)
    @GetMapping("/rank")
    public Map<String, Object> getRank(@RequestParam Long userId) {
        Long rank = queueService.getQueueRank(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("rank", rank);

        if (rank == -1) {
            response.put("message", "대기열에 없거나 이미 입장했습니다");
        } else {
            response.put("message", "현재 대기 순서 : " + rank + "번째");
        }

        return response;
    }
}
