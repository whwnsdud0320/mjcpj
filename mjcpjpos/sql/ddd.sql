show databases;
-- ============================================================
--  스마트 카페 주문·결제 통합 관리 시스템 — 수정 계획서 기준 10개 테이블
--  (DBConnection.java가 연결하는 DB 이름: smart_cafe)
--
--  ※ DB 설계 담당은 양현준. 이 파일은 화면 3(POS) 테스트를 위해
--    수정 계획서 3장 표 27~36을 그대로 옮긴 초안이다. 팀에서 확정한 SQL이 있으면 그것을 쓴다.
--  ※ 실행하면 smart_cafe DB를 지우고 새로 만든다.
-- ============================================================
DROP DATABASE IF EXISTS smart_cafe;
CREATE DATABASE smart_cafe DEFAULT CHARACTER SET utf8mb4;
USE smart_cafe;

-- 1. STAFF — 직원 계정 및 권한
CREATE TABLE STAFF (
    STAFF_ID     INT          NOT NULL AUTO_INCREMENT,
    NAME         VARCHAR(20)  NOT NULL,
    PASSWORD     VARCHAR(20)  NOT NULL,
    PHONE        VARCHAR(13)  NOT NULL,
    ROLE         VARCHAR(10)  NOT NULL,              -- 'ADMIN', 'STAFF'
    HOURLY_WAGE  INT          NOT NULL,
    STATUS       TINYINT      NOT NULL DEFAULT 1,    -- 1 재직, 0 퇴사
    PRIMARY KEY (STAFF_ID)
) ENGINE=InnoDB AUTO_INCREMENT=1001;

-- 2. ATTENDANCE — 출퇴근 근태 기록 (직원 1명당 하루 1행)
CREATE TABLE ATTENDANCE (
    ATTEND_ID     INT   NOT NULL AUTO_INCREMENT,
    STAFF_ID      INT   NOT NULL,
    WORK_DATE     DATE  NOT NULL,
    IN_HOUR       INT   NOT NULL,
    IN_MIN        INT   NOT NULL,
    IN_SEC        INT   NOT NULL,
    OUT_HOUR      INT   NULL,
    OUT_MIN       INT   NULL,
    OUT_SEC       INT   NULL,
    WORK_MINUTES  INT   NOT NULL DEFAULT 0,
    PRIMARY KEY (ATTEND_ID),
    UNIQUE KEY UQ_ATTEND_STAFF_DATE (STAFF_ID, WORK_DATE),
    CONSTRAINT FK_ATTEND_STAFF FOREIGN KEY (STAFF_ID) REFERENCES STAFF (STAFF_ID)
) ENGINE=InnoDB;

-- 3. CATEGORY — 메뉴 카테고리
CREATE TABLE CATEGORY (
    CATEGORY_ID    INT          NOT NULL AUTO_INCREMENT,
    CATEGORY_NAME  VARCHAR(20)  NOT NULL,
    SORT_ORDER     INT          NOT NULL DEFAULT 0,
    IS_ACTIVE      BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (CATEGORY_ID),
    UNIQUE KEY UQ_CATEGORY_NAME (CATEGORY_NAME)
) ENGINE=InnoDB;

-- 4. MENU — 메뉴 기준 정보 및 판매 상태
CREATE TABLE MENU (
    MENU_ID      INT          NOT NULL AUTO_INCREMENT,
    CATEGORY_ID  INT          NOT NULL,
    MENU_NAME    VARCHAR(50)  NOT NULL,
    PRICE        INT          NOT NULL,
    SEASON_TYPE  VARCHAR(10)  NOT NULL DEFAULT 'ALL',
    IS_SOLD_OUT  BOOLEAN      NOT NULL DEFAULT FALSE,
    PRIMARY KEY (MENU_ID),
    UNIQUE KEY UQ_MENU_NAME (MENU_NAME),
    CONSTRAINT FK_MENU_CATEGORY FOREIGN KEY (CATEGORY_ID) REFERENCES CATEGORY (CATEGORY_ID)
) ENGINE=InnoDB;

-- 5. STOCK — 원자재·소모품 재고
CREATE TABLE STOCK (
    STOCK_ID     INT          NOT NULL AUTO_INCREMENT,
    ITEM_NAME    VARCHAR(50)  NOT NULL,
    CATEGORY     VARCHAR(20)  NOT NULL,
    QUANTITY     INT          NOT NULL,
    SAFE_STOCK   INT          NOT NULL,
    UNIT         VARCHAR(10)  NOT NULL,
    LAST_UPDATE  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (STOCK_ID),
    UNIQUE KEY UQ_STOCK_ITEM (ITEM_NAME)
) ENGINE=InnoDB;

-- 6. RECIPE — 메뉴별 원자재 사용량 (MENU ↔ STOCK 다대다 연결)
CREATE TABLE RECIPE (
    RECIPE_ID   INT  NOT NULL AUTO_INCREMENT,
    MENU_ID     INT  NOT NULL,
    STOCK_ID    INT  NOT NULL,
    USE_AMOUNT  INT  NOT NULL,
    PRIMARY KEY (RECIPE_ID),
    UNIQUE KEY UQ_RECIPE_MENU_STOCK (MENU_ID, STOCK_ID),
    CONSTRAINT FK_RECIPE_MENU  FOREIGN KEY (MENU_ID)  REFERENCES MENU (MENU_ID) ON DELETE CASCADE,
    CONSTRAINT FK_RECIPE_STOCK FOREIGN KEY (STOCK_ID) REFERENCES STOCK (STOCK_ID)
) ENGINE=InnoDB;

-- 7. CUSTOMER — 고객 및 스탬프 정보
CREATE TABLE CUSTOMER (
    CUST_ID      INT          NOT NULL AUTO_INCREMENT,
    PHONE_1      VARCHAR(3)   NOT NULL,
    PHONE_2      VARCHAR(4)   NOT NULL,
    PHONE_3      VARCHAR(4)   NOT NULL,
    NAME         VARCHAR(20)  NULL,
    STAMP_COUNT  INT          NOT NULL DEFAULT 0,
    CREATED_AT   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (CUST_ID),
    UNIQUE KEY UQ_CUSTOMER_PHONE (PHONE_1, PHONE_2, PHONE_3)
) ENGINE=InnoDB;

-- 8. SELL — 결제 (주문·결제 마스터)
CREATE TABLE SELL (
    SELL_ID       INT          NOT NULL AUTO_INCREMENT,
    SELL_TIME     DATETIME     NOT NULL,
    STAFF_ID      INT          NULL,                    -- 키오스크 결제는 NULL
    CUST_ID       INT          NULL,                    -- 비회원은 NULL
    ORDER_NO      INT          NOT NULL,
    ORDER_TYPE    VARCHAR(10)  NOT NULL,                -- '매장', '포장'
    TOTAL_PRICE   INT          NOT NULL,                -- = 카드 + 현금 + 포인트
    CARD_AMOUNT   INT          NOT NULL DEFAULT 0,
    CASH_AMOUNT   INT          NOT NULL DEFAULT 0,
    POINT_AMOUNT  INT          NOT NULL DEFAULT 0,
    PAY_STATUS    VARCHAR(10)  NOT NULL DEFAULT '승인',  -- '승인', '취소', '변경'
    ORDER_STATUS  VARCHAR(10)  NOT NULL DEFAULT '대기',  -- '대기', '제조 중', '완료'
    PRIMARY KEY (SELL_ID),
    KEY IDX_SELL_TIME (SELL_TIME),
    CONSTRAINT FK_SELL_STAFF    FOREIGN KEY (STAFF_ID) REFERENCES STAFF (STAFF_ID),
    CONSTRAINT FK_SELL_CUSTOMER FOREIGN KEY (CUST_ID)  REFERENCES CUSTOMER (CUST_ID)
) ENGINE=InnoDB;

-- 9. SELL_DETAIL — 결제 상세 (상품별)
CREATE TABLE SELL_DETAIL (
    DETAIL_ID   INT         NOT NULL AUTO_INCREMENT,
    SELL_ID     INT         NOT NULL,
    MENU_ID     INT         NOT NULL,
    QUANTITY    INT         NOT NULL,
    UNIT_PRICE  INT         NOT NULL,
    SUB_TOTAL   INT         NOT NULL,
    TEMP        VARCHAR(4)  NOT NULL,                  -- 'HOT', 'ICE', 'NONE'
    CUP_SIZE    VARCHAR(10) NOT NULL,                  -- 'REGULAR', 'LARGE'
    SHOT_COUNT  INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (DETAIL_ID),
    CONSTRAINT FK_DETAIL_SELL FOREIGN KEY (SELL_ID) REFERENCES SELL (SELL_ID),
    CONSTRAINT FK_DETAIL_MENU FOREIGN KEY (MENU_ID) REFERENCES MENU (MENU_ID)
) ENGINE=InnoDB;

-- 10. STAMP_LOG — 스탬프 적립·사용 이력
CREATE TABLE STAMP_LOG (
    STAMP_LOG_ID  INT          NOT NULL AUTO_INCREMENT,
    CUST_ID       INT          NOT NULL,
    SELL_ID       INT          NULL,
    LOG_TYPE      VARCHAR(10)  NOT NULL,               -- 'SAVE', 'USE', 'ROLLBACK'
    CHANGE_COUNT  INT          NOT NULL,               -- 적립 +, 사용·회수 −
    LOG_TIME      DATETIME     NOT NULL,
    PRIMARY KEY (STAMP_LOG_ID),
    CONSTRAINT FK_STAMPLOG_CUSTOMER FOREIGN KEY (CUST_ID) REFERENCES CUSTOMER (CUST_ID),
    CONSTRAINT FK_STAMPLOG_SELL     FOREIGN KEY (SELL_ID) REFERENCES SELL (SELL_ID)
) ENGINE=InnoDB;


-- ============================================================
--  테스트용 샘플 데이터
-- ============================================================
INSERT INTO STAFF (STAFF_ID, NAME, PASSWORD, PHONE, ROLE, HOURLY_WAGE, STATUS) VALUES
  (1001, '조준영', '1234', '010-1000-1001', 'STAFF', 10320, 1),
  (1002, '관리자', 'admin1234', '010-1000-1002', 'ADMIN', 12000, 1),
  (1003, '퇴사자', '1234', '010-1000-1003', 'STAFF', 10320, 0);

INSERT INTO CATEGORY (CATEGORY_ID, CATEGORY_NAME, SORT_ORDER) VALUES
  (1, '커피', 1), (2, '라떼', 2), (3, '에이드', 3);

INSERT INTO MENU (MENU_ID, CATEGORY_ID, MENU_NAME, PRICE, IS_SOLD_OUT) VALUES
  (1, 1, '아메리카노', 4000, FALSE),
  (2, 1, '에스프레소', 3500, FALSE),
  (3, 2, '카페라떼', 4500, FALSE),
  (4, 2, '바닐라라떼', 4800, FALSE),
  (5, 2, '카푸치노', 4500, FALSE),
  (6, 3, '레몬에이드', 5000, FALSE),
  (7, 3, '자몽에이드', 5300, TRUE);

INSERT INTO STOCK (STOCK_ID, ITEM_NAME, CATEGORY, QUANTITY, SAFE_STOCK, UNIT, LAST_UPDATE) VALUES
  (1, '원두', '원두', 2000, 500, 'g', NOW()),
  (2, '우유', '유제품', 5000, 1000, 'ml', NOW()),
  (3, '바닐라 시럽', '시럽', 500, 100, 'ml', NOW()),
  (4, '레몬청', '시럽', 30, 200, 'ml', NOW()),   -- 일부러 부족하게 (재고 부족 테스트용)
  (5, '컵', '소모품', 300, 50, '개', NOW());

INSERT INTO RECIPE (MENU_ID, STOCK_ID, USE_AMOUNT) VALUES
  (1, 1, 20), (1, 5, 1),
  (2, 1, 20), (2, 5, 1),
  (3, 1, 20), (3, 2, 200), (3, 5, 1),
  (4, 1, 20), (4, 2, 200), (4, 3, 30), (4, 5, 1),
  (5, 1, 20), (5, 2, 150), (5, 5, 1),
  (6, 4, 50), (6, 5, 1),
  (7, 5, 1);

INSERT INTO CUSTOMER (CUST_ID, PHONE_1, PHONE_2, PHONE_3, NAME, STAMP_COUNT, CREATED_AT) VALUES
  (1, '010', '1111', '2222', '김민수', 3, NOW());
INSERT INTO ATTENDANCE (
    STAFF_ID, WORK_DATE,
    IN_HOUR, IN_MIN, IN_SEC,
    OUT_HOUR, OUT_MIN, OUT_SEC,
    WORK_MINUTES
)
VALUES (
    1002, '2026-12-01',
    9, 0, 0,
    18, 30, 0,
    570
);
INSERT INTO ATTENDANCE (STAFF_ID, WORK_DATE, IN_HOUR, IN_MIN, IN_SEC)
VALUES (1004, '2026-12-01', 9, 0, 0);
INSERT INTO STAFF (STAFF_ID, NAME, PASSWORD, PHONE, ROLE, HOURLY_WAGE, STATUS) VALUES
  (1004, '홍길동', '1234', '010-1010-0101', 'STAFF', 10320, 1);
  select * from attendance;
  select * from sell;
  delete from attendance where attend_id = 4;
  INSERT INTO SELL (
    SELL_TIME, STAFF_ID, CUST_ID, ORDER_NO, ORDER_TYPE,
    TOTAL_PRICE, CARD_AMOUNT, CASH_AMOUNT, POINT_AMOUNT,
    PAY_STATUS, ORDER_STATUS
) VALUES
  ('2026-12-01 08:25:00', 1001, 1,    201, '포장', 4000,  4000,  0,    0,    '승인', '완료'),
  ('2026-12-01 09:15:00', 1001, 1,    202, '매장', 8500,  8500,  0,    0,    '승인', '완료'),
  ('2026-12-01 10:05:30', NULL, NULL, 203, '포장', 4500,  0,     4500, 0,    '승인', '완료'),
  ('2026-12-01 12:10:00', 1002, 1,    204, '매장', 9300,  5000,  3000, 1300, '승인', '완료'),
  ('2026-12-01 12:42:15', NULL, 1,    205, '포장', 4800,  4800,  0,    0,    '취소', '완료'),
  ('2026-12-01 13:20:00', 1001, NULL, 206, '매장', 13800, 13800, 0,    0,    '승인', '완료'),
  ('2026-12-01 15:05:00', NULL, NULL, 207, '포장', 5000,  5000,  0,    0,    '승인', '완료'),
  ('2026-12-01 16:40:00', 1002, 1,    208, '매장', 8800,  6800,  0,    2000, '승인', '완료'),
  ('2026-12-01 18:15:00', 1001, NULL, 209, '포장', 9500,  0,     9500, 0,    '승인', '제조 중'),
  ('2026-12-01 20:30:00', NULL, 1,    210, '매장', 12300, 12300, 0,    0,    '승인', '대기');
  
  INSERT INTO SELL (
    SELL_TIME, STAFF_ID, CUST_ID, ORDER_NO, ORDER_TYPE,
    TOTAL_PRICE, CARD_AMOUNT, CASH_AMOUNT, POINT_AMOUNT,
    PAY_STATUS, ORDER_STATUS
) VALUES
-- 추가 2026-11-10 기록 (10건)
  ('2026-11-10 07:45:00', 1001, 1,    101, '포장', 4500,  4500,  0,    0,    '승인', '완료'),
  ('2026-11-10 08:50:10', 1001, NULL, 102, '매장', 9000,  6000,  3000, 0,    '승인', '완료'),
  ('2026-11-10 10:12:00', NULL, 1,    103, '포장', 5500,  5500,  0,    0,    '승인', '완료'),
  ('2026-11-10 11:40:20', 1002, 1,    104, '매장', 14200, 10000, 3200, 1000, '승인', '완료'),
  ('2026-11-10 12:25:00', 1002, NULL, 105, '포장', 6000,  6000,  0,    0,    '취소', '완료'),
  ('2026-11-10 13:15:45', 1001, 1,    106, '매장', 11000, 11000, 0,    0,    '승인', '완료'),
  ('2026-11-10 14:50:00', NULL, NULL, 107, '포장', 4800,  0,     4800, 0,    '승인', '완료'),
  ('2026-11-10 16:20:30', 1002, 1,    108, '매장', 12600, 9600,  0,    3000, '승인', '완료'),
  ('2026-11-10 18:35:00', 1001, NULL, 109, '포장', 8400,  8400,  0,    0,    '승인', '완료'),
  ('2026-11-10 21:05:15', NULL, 1,    110, '매장', 15000, 12000, 3000, 0,    '승인', '완료'),

  -- 추가 2026-12-02 기록 (10건)
  ('2026-12-02 08:10:00', 1001, 1,    301, '포장', 4200,  4200,  0,    0,    '승인', '완료'),
  ('2026-12-02 09:35:25', 1001, NULL, 302, '매장', 8800,  5800,  3000, 0,    '승인', '완료'),
  ('2026-12-02 10:20:00', NULL, 1,    303, '포장', 5000,  0,     5000, 0,    '승인', '완료'),
  ('2026-12-02 11:55:10', 1002, 1,    304, '매장', 13500, 9500,  2500, 1500, '승인', '완료'),
  ('2026-12-02 12:30:00', 1002, NULL, 305, '매장', 7200,  7200,  0,    0,    '취소', '완료'),
  ('2026-12-02 13:45:40', 1001, 1,    306, '포장', 10400, 10400, 0,    0,    '승인', '완료'),
  ('2026-12-02 15:18:00', NULL, NULL, 307, '포장', 6500,  6500,  0,    0,    '승인', '완료'),
  ('2026-12-02 17:05:50', 1002, 1,    308, '매장', 9600,  7600,  0,    2000, '승인', '제조 중'),
  ('2026-12-02 18:45:00', 1001, NULL, 309, '포장', 11200, 8200,  3000, 0,    '승인', '대기'),
  ('2026-12-02 20:15:30', NULL, 1,    310, '매장', 14000, 14000, 0,    0,    '승인', '대기');