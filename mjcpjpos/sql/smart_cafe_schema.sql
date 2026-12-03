-- ============================================================
--  스마트 카페 주문·결제 통합 관리 시스템 — 수정 계획서 기준 10개 테이블
--  (DBConnection.java가 연결하는 DB 이름: mjcpos)
--
--  ※ DB 설계 담당은 양현준. 이 파일은 화면 3(POS) 테스트를 위해
--    수정 계획서 3장 표 27~36을 그대로 옮긴 초안이다. 팀에서 확정한 SQL이 있으면 그것을 쓴다.
--  ※ 실행하면 mjcpos DB를 지우고 새로 만든다. 그다음 orderTestData.sql로 테스트 데이터를 넣는다.
-- ============================================================
DROP DATABASE IF EXISTS mjcpos;
CREATE DATABASE mjcpos DEFAULT CHARACTER SET utf8mb4;
USE mjcpos;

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
    CUP_SIZE    VARCHAR(10) NOT NULL,                  -- 'REGULAR', 'LARGE', 'VENTI' ([수정 12/3 조준영] VENTI 추가)
    SHOT_COUNT  INT         NOT NULL DEFAULT 0,
    OPTION_TEXT VARCHAR(255) NULL,                     -- [추가 12/3 조준영] 사이즈·얼음·펄·휘핑 등 옵션 글자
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
