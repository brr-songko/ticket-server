-- 1. 공연 정보 (Concert)
CREATE TABLE `concert` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `title` VARCHAR(255) NOT NULL COMMENT '공연 제목',
  `description` TEXT COMMENT '공연 설명'
);

-- 2. 공연 일정 (Schedule) - 같은 공연이라도 날짜/회차가 다름
CREATE TABLE `concert_schedule` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `concert_id` BIGINT NOT NULL,
  `concert_date` DATETIME NOT NULL COMMENT '공연 날짜 및 시간',
  `available_seats` INT NOT NULL DEFAULT 0 COMMENT '예약 가능 좌석 수 (캐싱용)',
  FOREIGN KEY (concert_id) REFERENCES concert(id)
);

-- 3. 좌석 (Seat) - 동시성 이슈의 태풍의 눈 ⭐
CREATE TABLE `seat` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `schedule_id` BIGINT NOT NULL,
  `seat_no` INT NOT NULL COMMENT '좌석 번호',
  `status` VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE, RESERVED, SOLD',
  `price` DECIMAL(10, 2) NOT NULL,
  `version` BIGINT DEFAULT 0 COMMENT '낙관적 락을 위한 버전',
  FOREIGN KEY (schedule_id) REFERENCES concert_schedule(id),
  -- 조회 성능 향상을 위한 복합 인덱스 (나중에 튜닝 포인트가 됨)
  INDEX `idx_schedule_seat` (`schedule_id`, `seat_no`)
);

-- 4. 예약 (Booking)
CREATE TABLE `booking` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `seat_id` BIGINT NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, PAID, CANCELLED',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (seat_id) REFERENCES seat(id)
);