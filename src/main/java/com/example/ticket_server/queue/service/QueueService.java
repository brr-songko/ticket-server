package com.example.ticket_server.queue.service;

import com.example.ticket_server.queue.repository.QueueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QueueService {

    private final QueueRepository queueRepository;

    // 대기열 등록
    public void registerQueue(Long userId) {
        queueRepository.register(userId);
    }

    // 내 순서 확인 ( 몇 등인지 + 몇 분 남았는지 계산)
    public Long getQueueRank(Long userId) {
        Long rank = queueRepository.getRank(userId);

        if (rank == null) {
            // 대기열에 없으면? (이미 입장했거나, 아예 등록 안한 경우)
            // 일단은 -1을 리턴해서 구분
            return -1L;
        }

        // Redis는 0부터 시작하므로, 사용자에게는 1등부터 보여주기 위해 + 1
        return rank + 1;
    }
}
