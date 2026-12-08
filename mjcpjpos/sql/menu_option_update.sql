-- ============================================================
-- [추가 12/3 조준영] 메뉴 확장 + 옵션 저장 칸 추가
--
--  사용법 : Workbench에서 이 파일 전체를 붙여 넣고 ⚡(전체 실행)
--          여러 번 실행해도 메뉴가 중복으로 들어가지 않는다 (이름이 같은 메뉴는 건너뜀)
--
--  1) SELL_DETAIL에 OPTION_TEXT 칸 추가 (사이즈·얼음·펄·휘핑 등 옵션 글자 저장)
--  2) 카페라떼·바닐라라떼를 '커피' → '논커피/라떼'로 이동
--  3) 카테고리마다 메뉴가 12개 이상이 되도록 메뉴 추가
--  4) 시즌/MD의 상품(텀블러·원두 등)은 SEASON_TYPE = 'MD'로 표시 → 옵션 창이 음료 옵션을 숨김
--  5) 새 메뉴 일부에 레시피(재고 차감) 연결
-- ============================================================
USE mjcpos;

-- 1) OPTION_TEXT 칸 추가 (이미 있으면 건너뜀)
SET @has_col := (SELECT COUNT(*) FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'SELL_DETAIL' AND COLUMN_NAME = 'OPTION_TEXT');
SET @ddl := IF(@has_col = 0,
               'ALTER TABLE SELL_DETAIL ADD COLUMN OPTION_TEXT VARCHAR(255) NULL AFTER SHOT_COUNT',
               'SELECT ''OPTION_TEXT 칸이 이미 있습니다'' AS 안내');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2) 라떼류를 논커피/라떼로 이동
UPDATE MENU
   SET CATEGORY_ID = (SELECT CATEGORY_ID FROM CATEGORY WHERE CATEGORY_NAME = '논커피/라떼' LIMIT 1)
 WHERE MENU_NAME IN ('카페라떼', '바닐라라떼');

-- 3) 메뉴 추가 (카테고리 이름으로 번호를 찾아 넣고, 같은 이름이 이미 있으면 건너뜀)
INSERT INTO MENU (CATEGORY_ID, MENU_NAME, PRICE, SEASON_TYPE, IS_SOLD_OUT)
SELECT C.CATEGORY_ID, V.MENU_NAME, V.PRICE, V.SEASON_TYPE, FALSE
  FROM (
    -- ---------- 커피 ----------
    SELECT '커피' AS CAT, '에스프레소' AS MENU_NAME, 3500 AS PRICE, '상시' AS SEASON_TYPE
    UNION ALL SELECT '커피', '에스프레소 도피오', 4000, '상시'
    UNION ALL SELECT '커피', '에스프레소 마키아토', 4000, '상시'
    UNION ALL SELECT '커피', '에스프레소 콘파냐', 4300, '상시'
    UNION ALL SELECT '커피', '롱블랙', 4300, '상시'
    UNION ALL SELECT '커피', '헤이즐넛 아메리카노', 4500, '상시'
    UNION ALL SELECT '커피', '바닐라 아메리카노', 4500, '상시'
    UNION ALL SELECT '커피', '꿀 아메리카노', 4500, '상시'
    UNION ALL SELECT '커피', '콜드브루', 4800, '상시'
    UNION ALL SELECT '커피', '콜드브루 오트', 5500, '상시'
    UNION ALL SELECT '커피', '아포가토', 5800, '상시'
    -- ---------- 논커피/라떼 ----------
    UNION ALL SELECT '논커피/라떼', '카푸치노', 4500, '상시'
    UNION ALL SELECT '논커피/라떼', '플랫화이트', 4800, '상시'
    UNION ALL SELECT '논커피/라떼', '카라멜 마키아토', 5300, '상시'
    UNION ALL SELECT '논커피/라떼', '헤이즐넛 라떼', 5000, '상시'
    UNION ALL SELECT '논커피/라떼', '연유 라떼', 5200, '상시'
    UNION ALL SELECT '논커피/라떼', '아인슈페너', 5500, '상시'
    UNION ALL SELECT '논커피/라떼', '초코 라떼', 5000, '상시'
    UNION ALL SELECT '논커피/라떼', '고구마 라떼', 5200, '상시'
    UNION ALL SELECT '논커피/라떼', '딸기 라떼', 5800, '상시'
    UNION ALL SELECT '논커피/라떼', '곡물 라떼', 5000, '상시'
    UNION ALL SELECT '논커피/라떼', '흑당 밀크티', 5800, '상시'
    UNION ALL SELECT '논커피/라떼', '로얄 밀크티', 5500, '상시'
    -- ---------- 티/에이드 ----------
    UNION ALL SELECT '티/에이드', '레몬 에이드', 5000, '상시'
    UNION ALL SELECT '티/에이드', '청포도 에이드', 5200, '상시'
    UNION ALL SELECT '티/에이드', '블루레몬 에이드', 5200, '상시'
    UNION ALL SELECT '티/에이드', '패션후르츠 에이드', 5300, '상시'
    UNION ALL SELECT '티/에이드', '얼그레이 티', 4500, '상시'
    UNION ALL SELECT '티/에이드', '캐모마일 티', 4500, '상시'
    UNION ALL SELECT '티/에이드', '페퍼민트 티', 4500, '상시'
    UNION ALL SELECT '티/에이드', '히비스커스 티', 4500, '상시'
    UNION ALL SELECT '티/에이드', '제주 녹차', 4500, '상시'
    UNION ALL SELECT '티/에이드', '유자차', 5000, '상시'
    UNION ALL SELECT '티/에이드', '레몬차', 5000, '상시'
    UNION ALL SELECT '티/에이드', '자몽 허니 블랙티', 5500, '상시'
    UNION ALL SELECT '티/에이드', '복숭아 아이스티', 4500, '상시'
    -- ---------- 디저트/베이커리 ----------
    UNION ALL SELECT '디저트/베이커리', '초코 크루아상', 4500, '상시'
    UNION ALL SELECT '디저트/베이커리', '아몬드 크루아상', 4800, '상시'
    UNION ALL SELECT '디저트/베이커리', '소금빵', 3200, '상시'
    UNION ALL SELECT '디저트/베이커리', '플레인 베이글', 3500, '상시'
    UNION ALL SELECT '디저트/베이커리', '블루베리 베이글', 3800, '상시'
    UNION ALL SELECT '디저트/베이커리', '플레인 스콘', 3500, '상시'
    UNION ALL SELECT '디저트/베이커리', '에그 타르트', 3500, '상시'
    UNION ALL SELECT '디저트/베이커리', '허니브레드', 6000, '상시'
    UNION ALL SELECT '디저트/베이커리', '초코 브라우니', 4000, '상시'
    UNION ALL SELECT '디저트/베이커리', '초코칩 쿠키', 3000, '상시'
    UNION ALL SELECT '디저트/베이커리', '마카롱', 2800, '상시'
    UNION ALL SELECT '디저트/베이커리', '티라미수', 6500, '상시'
    UNION ALL SELECT '디저트/베이커리', '당근 케이크', 6300, '상시'
    -- ---------- 시즌/MD (음료) ----------
    UNION ALL SELECT '시즌/MD', '윈터 뱅쇼', 6000, '겨울'
    UNION ALL SELECT '시즌/MD', '딸기 생크림 라떼', 6300, '겨울'
    UNION ALL SELECT '시즌/MD', '홀리데이 민트 초코', 6000, '겨울'
    UNION ALL SELECT '시즌/MD', '망고 스무디', 6000, '여름'
    UNION ALL SELECT '시즌/MD', '수박 주스', 6500, '여름'
    UNION ALL SELECT '시즌/MD', '자몽 스무디', 6000, '여름'
    -- ---------- 시즌/MD (상품) ----------
    UNION ALL SELECT '시즌/MD', '시그니처 텀블러', 25000, 'MD'
    UNION ALL SELECT '시즌/MD', '로고 머그컵', 15000, 'MD'
    UNION ALL SELECT '시즌/MD', '하우스 블렌드 원두 200g', 15000, 'MD'
    UNION ALL SELECT '시즌/MD', '드립백 세트 10개입', 12000, 'MD'
    UNION ALL SELECT '시즌/MD', '콜드브루 원액 500ml', 9000, 'MD'
    UNION ALL SELECT '시즌/MD', '캔버스 에코백', 12000, 'MD'
    UNION ALL SELECT '시즌/MD', '원두 키링', 8000, 'MD'
  ) V
  JOIN CATEGORY C ON C.CATEGORY_NAME = V.CAT
 WHERE NOT EXISTS (SELECT 1 FROM MENU M WHERE M.MENU_NAME = V.MENU_NAME);

-- 5) 새 메뉴 레시피 연결 (메뉴 이름 + 재고 이름으로 찾아 넣고, 이미 있으면 건너뜀)
INSERT INTO RECIPE (MENU_ID, STOCK_ID, USE_AMOUNT)
SELECT M.MENU_ID, S.STOCK_ID, V.USE_AMOUNT
  FROM (
    SELECT '에스프레소' AS MENU_NAME, '하우스 블렌드 원두' AS ITEM_NAME, 1 AS USE_AMOUNT
    UNION ALL SELECT '에스프레소 도피오', '하우스 블렌드 원두', 2
    UNION ALL SELECT '롱블랙', '하우스 블렌드 원두', 1
    UNION ALL SELECT '헤이즐넛 아메리카노', '하우스 블렌드 원두', 1
    UNION ALL SELECT '바닐라 아메리카노', '하우스 블렌드 원두', 1
    UNION ALL SELECT '바닐라 아메리카노', '바닐라 시럽', 1
    UNION ALL SELECT '카푸치노', '하우스 블렌드 원두', 1
    UNION ALL SELECT '카푸치노', '서울우유 1L', 1
    UNION ALL SELECT '플랫화이트', '하우스 블렌드 원두', 1
    UNION ALL SELECT '플랫화이트', '서울우유 1L', 1
    UNION ALL SELECT '카라멜 마키아토', '하우스 블렌드 원두', 1
    UNION ALL SELECT '카라멜 마키아토', '서울우유 1L', 1
    UNION ALL SELECT '카라멜 마키아토', '카라멜 소스', 1
    UNION ALL SELECT '초코 라떼', '서울우유 1L', 1
    UNION ALL SELECT '초코 라떼', '초코 소스', 1
    UNION ALL SELECT '레몬 에이드', '식용 얼음', 5
    UNION ALL SELECT '레몬 에이드', '16온스 아이스컵', 1
    UNION ALL SELECT '초코 크루아상', '냉동 크루아상 생지', 1
    UNION ALL SELECT '아몬드 크루아상', '냉동 크루아상 생지', 1
    UNION ALL SELECT '홀리데이 민트 초코', '초코 소스', 1
  ) V
  JOIN MENU M  ON M.MENU_NAME = V.MENU_NAME
  JOIN STOCK S ON S.ITEM_NAME = V.ITEM_NAME
 WHERE NOT EXISTS (SELECT 1 FROM RECIPE R WHERE R.MENU_ID = M.MENU_ID AND R.STOCK_ID = S.STOCK_ID);

-- 확인 : 카테고리별 메뉴 수 (모두 12 이상이면 성공)
SELECT C.CATEGORY_NAME AS 카테고리, COUNT(M.MENU_ID) AS 메뉴수
  FROM CATEGORY C LEFT JOIN MENU M ON M.CATEGORY_ID = C.CATEGORY_ID
 WHERE C.IS_ACTIVE = TRUE
 GROUP BY C.CATEGORY_ID, C.CATEGORY_NAME
 ORDER BY C.SORT_ORDER;

 -- staff 3명 간이 데이터 추가
INSERT INTO STAFF (STAFF_ID, NAME, PASSWORD, PHONE, ROLE, HOURLY_WAGE, STATUS) VALUES
  (1004, '박서연', '1234', '010-1000-1004', 'STAFF', 10500, 1),
  (1005, '이도현', '1234', '010-1000-1005', 'STAFF', 10500, 1),
  (1006, '최유진', '1234', '010-1000-1006', 'ADMIN', 12500, 1);
  
  INSERT INTO ATTENDANCE (
    STAFF_ID,
    WORK_DATE,
    IN_HOUR,
    IN_MIN,
    IN_SEC,
    OUT_HOUR,
    OUT_MIN,
    OUT_SEC,
    WORK_MINUTES
) VALUES

(1004, '2026-12-01',  9,  0,  5, 18,  0,  5, 540),
(1005, '2026-12-01', 12,  0,  0, 20,  0,  0, 480),
(1006, '2026-12-01',  9, 30,  0, 17, 30,  0, 480),

(1004, '2026-12-02',  9,  0, 20, NULL, NULL, NULL, 0),
(1005, '2026-12-02', 11, 30,  0, NULL, NULL, NULL, 0),
(1006, '2026-12-02', 10,  0,  0, 18, 30,  0, 510);

 -- sell 간이 데이터 추가(11월1일 데이터, 12월 1일 데이터, 12월 2일 데이터)
   INSERT INTO ATTENDANCE (
    STAFF_ID,
    WORK_DATE,
    IN_HOUR,
    IN_MIN,
    IN_SEC,
    OUT_HOUR,
    OUT_MIN,
    OUT_SEC,
    WORK_MINUTES
) VALUES
(1001, '2026-12-02', 9, 0, 15, 18, 0, 15, 540),
(1002, '2026-12-02', 9, 30, 0, NULL, NULL, NULL, 0);

INSERT INTO SELL (
    SELL_TIME, STAFF_ID, CUST_ID, ORDER_NO, ORDER_TYPE,
    TOTAL_PRICE, CARD_AMOUNT, CASH_AMOUNT, POINT_AMOUNT,
    PAY_STATUS, ORDER_STATUS
) VALUES
('2026-11-02 09:12:10', 1001, 1,    1, '매장', 4000,  4000,    0,    0, '승인', '완료'),
('2026-11-02 09:45:22', 1001, NULL, 2, '포장', 8500,  8500,    0,    0, '승인', '완료'),
('2026-11-02 10:20:05', 1002, 1,    3, '매장', 9300,  5000,    0, 4300, '승인', '완료'),
('2026-11-02 11:08:41', NULL, NULL, 4, '포장', 5000,     0, 5000,    0, '승인', '완료'),
('2026-11-02 12:15:19', 1001, 1,    5, '매장', 14300, 10000, 4300,    0, '승인', '완료'),
('2026-11-02 13:34:50', 1002, NULL, 6, '포장', 7500,  7500,    0,    0, '취소', '완료'),
('2026-11-02 14:50:11', NULL, 1,    7, '매장', 10300, 7300,     0, 3000, '승인', '완료'),
('2026-11-02 16:05:33', 1001, NULL, 8, '포장', 4500,  0,    4500,    0, '변경', '제조 중'),
('2026-11-02 17:42:08', 1002, 1,    9, '매장', 8800,  8800,    0,    0, '승인', '완료');

INSERT INTO SELL (
    SELL_TIME, STAFF_ID, CUST_ID, ORDER_NO, ORDER_TYPE,
    TOTAL_PRICE, CARD_AMOUNT, CASH_AMOUNT, POINT_AMOUNT,
    PAY_STATUS, ORDER_STATUS
) VALUES
('2026-12-01 09:05:14', 1001, 1,    1, '매장', 4500,  4500,    0,    0, '승인', '완료'),
('2026-12-01 10:11:29', NULL, NULL, 2, '포장', 8000,  8000,    0,    0, '승인', '완료'),
('2026-12-01 11:27:40', 1002, 1,    3, '매장', 12800, 9800,     0, 3000, '승인', '완료'),
('2026-12-01 12:40:02', 1001, NULL, 4, '포장', 10000, 5000, 5000,    0, '승인', '완료'),
('2026-12-01 13:52:18', 1002, 1,    5, '매장', 5300,  5300,    0,    0, '승인', '완료'),
('2026-12-01 15:10:45', NULL, NULL, 6, '포장', 9000,  9000,    0,    0, '취소', '완료'),
('2026-12-01 16:28:37', 1001, 1,    7, '매장', 13500, 10000,    0, 3500, '승인', '완료'),
('2026-12-01 17:49:12', 1002, NULL, 8, '포장', 4800,  0,    4800,    0, '변경', '완료'),
('2026-12-01 19:03:55', 1001, 1,    9, '매장', 8500,  8500,    0,    0, '승인', '완료');

INSERT INTO SELL (
    SELL_TIME, STAFF_ID, CUST_ID, ORDER_NO, ORDER_TYPE,
    TOTAL_PRICE, CARD_AMOUNT, CASH_AMOUNT, POINT_AMOUNT,
    PAY_STATUS, ORDER_STATUS
) VALUES
('2026-12-02 09:15:20', 1001, 1,    1, '매장', 4000,  4000,    0,    0, '승인', '완료'),
('2026-12-02 09:42:10', 1002, NULL, 2, '포장', 8500,  8500,    0,    0, '승인', '완료'),
('2026-12-02 10:35:48', NULL, 1,    3, '매장', 9300,  6300,    0, 3000, '승인', '완료'),
('2026-12-02 11:50:03', 1001, NULL, 4, '포장', 10000, 0,   10000,    0, '승인', '완료'),
('2026-12-02 13:12:31', 1002, 1,    5, '매장', 14800, 10000, 4800,    0, '승인', '완료'),
('2026-12-02 14:25:19', 1001, NULL, 6, '포장', 5000,  5000,    0,    0, '취소', '완료'),
('2026-12-02 15:48:44', NULL, 1,    7, '매장', 11000, 8000,     0, 3000, '승인', '완료'),
('2026-12-02 16:55:27', 1002, NULL, 8, '포장', 9800,  9800,    0,    0, '변경', '제조 중'),
('2026-12-02 17:38:16', 1001, 1,    9, '매장', 8500,  8500,    0,    0, '승인', '완료');

