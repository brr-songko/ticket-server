package com.example.ticket_server.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "seat") // DB 테이블 이름 명시
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA는 기본 생성자 필수
@AllArgsConstructor // 테스트 코드에서 생성자 쓰려고 추가
@Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "schedule_id")
    private Long scheduleId; // 편의상 연관관계 대신 ID 값만 가짐

    @Column(name = "seat_no")
    private int seatNo;

    @Column(name = "status")
    private String status; // AVAILABLE, RESERVED, SOLD

    @Column(name = "price")
    private BigDecimal price;

    // 나중에 낙관적 락(Optimistic Lock) 적용할 때 쓸 버전 필드
    // @Version
    // private Long version;

    // 비즈니스 로직 (상태 변경)
    public void reserve(String status) {
        this.status = status;
    }
}
