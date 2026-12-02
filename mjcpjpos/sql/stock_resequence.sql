USE mjcpos;

-- ============================================================
--  STOCK 삭제 + STOCK_ID 재정렬 프로시저
--
--  동작 순서:
--    1. RECIPE 에서 해당 STOCK_ID 참조 행 삭제
--    2. STOCK  에서 해당 행 삭제
--    3. 삭제된 ID 보다 큰 RECIPE.STOCK_ID 를 1씩 감소
--    4. 삭제된 ID 보다 큰 STOCK.STOCK_ID  를 1씩 감소
--    5. STOCK 테이블의 AUTO_INCREMENT 를 MAX(STOCK_ID)+1 로 초기화
--
--  호출 예시:
--    CALL sp_delete_stock_resequence(3);
-- ============================================================

DROP PROCEDURE IF EXISTS sp_delete_stock_resequence;

DELIMITER $$

CREATE PROCEDURE sp_delete_stock_resequence(IN p_stock_id INT)
BEGIN

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET FOREIGN_KEY_CHECKS = 1;
        RESIGNAL;
    END;

    -- FK 검사 비활성화 (ID 재정렬 중 일시적 불일치 허용)
    SET FOREIGN_KEY_CHECKS = 0;

    START TRANSACTION;

    -- 1. 해당 재고를 참조하는 레시피 행 삭제
    DELETE FROM RECIPE
    WHERE  STOCK_ID = p_stock_id;

    -- 2. 재고 행 삭제
    DELETE FROM STOCK
    WHERE  STOCK_ID = p_stock_id;

    -- 3. 삭제된 ID 이후의 RECIPE.STOCK_ID 를 1씩 당김
    UPDATE RECIPE
    SET    STOCK_ID = STOCK_ID - 1
    WHERE  STOCK_ID > p_stock_id;

    -- 4. 삭제된 ID 이후의 STOCK.STOCK_ID 를 1씩 당김
    UPDATE STOCK
    SET    STOCK_ID = STOCK_ID - 1
    WHERE  STOCK_ID > p_stock_id;

    COMMIT;

    SET FOREIGN_KEY_CHECKS = 1;

    -- 5. AUTO_INCREMENT 를 현재 최대값 + 1 로 재설정
    SET @next_id = (SELECT COALESCE(MAX(STOCK_ID), 0) + 1 FROM STOCK);
    SET @alter_sql = CONCAT('ALTER TABLE STOCK AUTO_INCREMENT = ', @next_id);
    PREPARE stmt FROM @alter_sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;

END$$

DELIMITER ;
