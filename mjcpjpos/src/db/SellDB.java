package db;

import model.Sell;
import model.SellDetail;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// SELL · SELL_DETAIL 테이블 처리 (조회 · 삽입 · 수정)
public class SellDB {

    // ------------------------------------------------------------
    // [삽입] 키오스크에서 쓰던 기존 메소드 (그대로 유지)
    // ------------------------------------------------------------
    public boolean insertSell(Connection conn, Integer staffId, Integer custId, int orderNo,
                              String orderType, int totalPrice, int cardAmount, int cashAmount, int pointAmount) {
        try {
            insertSellGetId(conn, staffId, custId, orderNo, orderType, totalPrice,
                    cardAmount, cashAmount, pointAmount, "대기");
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ------------------------------------------------------------
    // [삽입] 결제 1건 저장 후 새로 만들어진 SELL_ID를 돌려준다
    //  - 결제 상태는 항상 '승인'으로 저장
    //  - 결제 변경 때는 원래 주문의 제조 상태를 그대로 넘겨 받는다
    // ------------------------------------------------------------
    public int insertSellGetId(Connection conn, Integer staffId, Integer custId, int orderNo,
                               String orderType, int totalPrice, int cardAmount, int cashAmount,
                               int pointAmount, String orderStatus) throws SQLException {
        String sql = "INSERT INTO SELL (SELL_TIME, STAFF_ID, CUST_ID, ORDER_NO, ORDER_TYPE, "
                   + "TOTAL_PRICE, CARD_AMOUNT, CASH_AMOUNT, POINT_AMOUNT, PAY_STATUS, ORDER_STATUS) "
                   + "VALUES (NOW(), ?, ?, ?, ?, ?, ?, ?, ?, '승인', ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (staffId == null) pstmt.setNull(1, Types.INTEGER); else pstmt.setInt(1, staffId);
            if (custId == null) pstmt.setNull(2, Types.INTEGER); else pstmt.setInt(2, custId);
            pstmt.setInt(3, orderNo);
            pstmt.setString(4, orderType);
            pstmt.setInt(5, totalPrice);
            pstmt.setInt(6, cardAmount);
            pstmt.setInt(7, cashAmount);
            pstmt.setInt(8, pointAmount);
            pstmt.setString(9, orderStatus);
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("SELL_ID를 받아오지 못했습니다.");
    }

    // ------------------------------------------------------------
    // [삽입] 결제 상세 1줄 저장 (소계 = 단가 × 수량)
    // ------------------------------------------------------------
    public void insertDetail(Connection conn, int sellId, int menuId, int quantity, int unitPrice,
                             String temp, String cupSize, int shotCount) throws SQLException {
        insertDetail(conn, sellId, menuId, quantity, unitPrice, temp, cupSize, shotCount, null);
    }

    // [추가 12/3 조준영] 옵션 글자(OPTION_TEXT)까지 저장
    //  - DB에 OPTION_TEXT 칸이 아직 없으면(menu_option_update.sql 미실행) 옵션 글자만 빼고 저장 → 결제는 그대로 됨
    public void insertDetail(Connection conn, int sellId, int menuId, int quantity, int unitPrice,
                             String temp, String cupSize, int shotCount, String optionText) throws SQLException {
        if (hasOptionColumn(conn)) {
            String sql = "INSERT INTO SELL_DETAIL (SELL_ID, MENU_ID, QUANTITY, UNIT_PRICE, SUB_TOTAL, "
                       + "TEMP, CUP_SIZE, SHOT_COUNT, OPTION_TEXT) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, sellId);
                pstmt.setInt(2, menuId);
                pstmt.setInt(3, quantity);
                pstmt.setInt(4, unitPrice);
                pstmt.setInt(5, unitPrice * quantity);
                pstmt.setString(6, temp);
                pstmt.setString(7, cupSize);
                pstmt.setInt(8, shotCount);
                pstmt.setString(9, optionText);
                pstmt.executeUpdate();
            }
            return;
        }
        String sql = "INSERT INTO SELL_DETAIL (SELL_ID, MENU_ID, QUANTITY, UNIT_PRICE, SUB_TOTAL, "
                   + "TEMP, CUP_SIZE, SHOT_COUNT) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sellId);
            pstmt.setInt(2, menuId);
            pstmt.setInt(3, quantity);
            pstmt.setInt(4, unitPrice);
            pstmt.setInt(5, unitPrice * quantity);
            pstmt.setString(6, temp);
            pstmt.setString(7, cupSize);
            pstmt.setInt(8, shotCount);
            pstmt.executeUpdate();
        }
    }

    // ------------------------------------------------------------
    // [삽입] 결제 변경 시: 원래 결제의 상세를 새 결제 번호로 그대로 복사
    // ------------------------------------------------------------
    public void copyDetails(Connection conn, int fromSellId, int toSellId) throws SQLException {
        String cols = hasOptionColumn(conn)   // [수정 12/3 조준영] 옵션 글자도 함께 복사
                ? "MENU_ID, QUANTITY, UNIT_PRICE, SUB_TOTAL, TEMP, CUP_SIZE, SHOT_COUNT, OPTION_TEXT"
                : "MENU_ID, QUANTITY, UNIT_PRICE, SUB_TOTAL, TEMP, CUP_SIZE, SHOT_COUNT";
        String sql = "INSERT INTO SELL_DETAIL (SELL_ID, " + cols + ") "
                   + "SELECT ?, " + cols + " FROM SELL_DETAIL WHERE SELL_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, toSellId);
            pstmt.setInt(2, fromSellId);
            pstmt.executeUpdate();
        }
    }

    // ------------------------------------------------------------
    // [조회] 오늘 결제가 '승인'이고 제조 상태가 '대기' 또는 '제조 중'인 주문
    //        → POS 주문 대기 목록 (프로그램을 다시 켜도 다시 불러옴)
    // ------------------------------------------------------------
    public List<Sell> getActiveOrdersToday() throws SQLException {
        List<Sell> list = new ArrayList<>();
        // [수정 12/3 조준영] 베이커리·MD(TEMP = 'NONE')는 메뉴 이름 뒤에 (온도)를 붙이지 않음
        String sql = "SELECT S.*, DATE_FORMAT(S.SELL_TIME, '%H:%i:%s') AS TIME_TEXT, "
                   + " (SELECT GROUP_CONCAT(CONCAT(M.MENU_NAME, IF(D.TEMP IN ('HOT', 'ICE'), CONCAT('(', D.TEMP, ')'), ''), ' x', D.QUANTITY) SEPARATOR ', ') "
                   + "    FROM SELL_DETAIL D JOIN MENU M ON D.MENU_ID = M.MENU_ID "
                   + "   WHERE D.SELL_ID = S.SELL_ID) AS ITEMS "
                   + "FROM SELL S "
                   + "WHERE DATE(S.SELL_TIME) = CURDATE() AND S.PAY_STATUS = '승인' "
                   + "  AND S.ORDER_STATUS IN ('대기', '제조 중') "
                   + "ORDER BY S.SELL_ID";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Sell s = toSell(rs, rs.getString("TIME_TEXT"));
                s.setItemSummary(rs.getString("ITEMS"));
                list.add(s);
            }
        }
        return list;
    }

    // ------------------------------------------------------------
    // [조회] 결제 1건
    // ------------------------------------------------------------
    public Sell getSell(int sellId) throws SQLException {
        String sql = "SELECT S.*, DATE_FORMAT(S.SELL_TIME, '%Y-%m-%d %H:%i:%s') AS TIME_TEXT "
                   + "FROM SELL S WHERE S.SELL_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sellId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return toSell(rs, rs.getString("TIME_TEXT"));
            }
        }
        return null;
    }

    // ------------------------------------------------------------
    // [조회] 결제 1건의 상세 (메뉴 이름 포함)
    // ------------------------------------------------------------
    public List<SellDetail> getDetails(int sellId) throws SQLException {
        List<SellDetail> list = new ArrayList<>();
        String sql = "SELECT D.*, M.MENU_NAME FROM SELL_DETAIL D JOIN MENU M ON D.MENU_ID = M.MENU_ID "
                   + "WHERE D.SELL_ID = ? ORDER BY D.DETAIL_ID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sellId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    SellDetail d = new SellDetail(rs.getInt("DETAIL_ID"), rs.getInt("SELL_ID"),
                            rs.getInt("MENU_ID"), rs.getInt("QUANTITY"), rs.getInt("UNIT_PRICE"),
                            rs.getInt("SUB_TOTAL"), rs.getString("TEMP"), rs.getString("CUP_SIZE"),
                            rs.getInt("SHOT_COUNT"));
                    d.setMenuName(rs.getString("MENU_NAME"));
                    if (hasOptionColumn(conn)) d.setOptionText(rs.getString("OPTION_TEXT"));   // [추가 12/3 조준영]
                    list.add(d);
                }
            }
        }
        return list;
    }

    // ------------------------------------------------------------
    // [수정] 제조 상태 변경 ('대기' → '제조 중' → '완료')
    // ------------------------------------------------------------
    public void updateOrderStatus(int sellId, String orderStatus) throws SQLException {
        String sql = "UPDATE SELL SET ORDER_STATUS = ? WHERE SELL_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, orderStatus);
            pstmt.setInt(2, sellId);
            pstmt.executeUpdate();
        }
    }

    // ------------------------------------------------------------
    // [수정] 결제 상태 변경 ('승인' → '취소' 또는 '변경')
    //        다른 작업과 한 트랜잭션으로 묶기 위해 Connection을 받는다
    // ------------------------------------------------------------
    public void updatePayStatus(Connection conn, int sellId, String payStatus) throws SQLException {
        String sql = "UPDATE SELL SET PAY_STATUS = ? WHERE SELL_ID = ? AND PAY_STATUS = '승인'";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, payStatus);
            pstmt.setInt(2, sellId);
            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("이미 취소되었거나 변경된 결제입니다.");
            }
        }
    }

    // [추가 12/3 조준영] SELL_DETAIL에 OPTION_TEXT 칸이 있는지 (한 번만 확인하고 기억)
    private static Boolean optionColumn = null;

    private static boolean hasOptionColumn(Connection conn) {
        if (optionColumn != null) return optionColumn;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT OPTION_TEXT FROM SELL_DETAIL LIMIT 0")) {
            optionColumn = true;
        } catch (SQLException e) {
            optionColumn = false;
            System.out.println("※ SELL_DETAIL에 OPTION_TEXT 칸이 없습니다. sql/menu_option_update.sql을 실행하세요.");
        }
        return optionColumn;
    }

    // ============================================================
    // [추가 12/3 조준영 · 보너스] 마감 정산용 조회
    // ============================================================

    // [조회] 오늘 매출 요약 (staffId가 null이면 매장 전체, 값이 있으면 그 직원이 받은 결제만)
    //  - 승인된 결제만 매출로 센다 ('변경'된 원래 결제는 새 '승인' 건으로 대체되었으므로 빼고 센다)
    //  - 취소 건수·금액은 따로 센다
    public DailySummary getTodaySummary(Integer staffId) throws SQLException {
        String who = (staffId == null) ? "" : " AND STAFF_ID = ?";
        String sql = "SELECT "
                   + " SUM(PAY_STATUS = '승인') AS CNT, "
                   + " COALESCE(SUM(CASE WHEN PAY_STATUS = '승인' THEN TOTAL_PRICE END), 0) AS TOTAL, "
                   + " COALESCE(SUM(CASE WHEN PAY_STATUS = '승인' THEN CASH_AMOUNT END), 0) AS CASH, "
                   + " COALESCE(SUM(CASE WHEN PAY_STATUS = '승인' THEN CARD_AMOUNT END), 0) AS CARD, "
                   + " COALESCE(SUM(CASE WHEN PAY_STATUS = '승인' THEN POINT_AMOUNT END), 0) AS POINT, "
                   + " SUM(PAY_STATUS = '승인' AND ORDER_TYPE = '매장') AS DINE_IN, "
                   + " SUM(PAY_STATUS = '승인' AND ORDER_TYPE = '포장') AS TAKEOUT, "
                   + " SUM(PAY_STATUS = '취소') AS CANCEL_CNT, "
                   + " COALESCE(SUM(CASE WHEN PAY_STATUS = '취소' THEN TOTAL_PRICE END), 0) AS CANCEL_AMT "
                   + "FROM SELL WHERE DATE(SELL_TIME) = CURDATE()" + who;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (staffId != null) pstmt.setInt(1, staffId);
            try (ResultSet rs = pstmt.executeQuery()) {
                DailySummary d = new DailySummary();
                if (rs.next()) {
                    d.count = rs.getInt("CNT");
                    d.total = rs.getInt("TOTAL");
                    d.cash = rs.getInt("CASH");
                    d.card = rs.getInt("CARD");
                    d.point = rs.getInt("POINT");
                    d.dineIn = rs.getInt("DINE_IN");
                    d.takeout = rs.getInt("TAKEOUT");
                    d.cancelCount = rs.getInt("CANCEL_CNT");
                    d.cancelAmount = rs.getInt("CANCEL_AMT");
                }
                return d;
            }
        }
    }

    // [조회] 오늘 많이 팔린 메뉴 (메뉴 이름, 판매 수량, 판매 금액) — 상위 limit개
    public List<Object[]> getTodayMenuRanking(Integer staffId, int limit) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String who = (staffId == null) ? "" : " AND S.STAFF_ID = ?";
        String sql = "SELECT M.MENU_NAME, SUM(D.QUANTITY) AS QTY, SUM(D.SUB_TOTAL) AS AMT "
                   + "FROM SELL_DETAIL D JOIN SELL S ON D.SELL_ID = S.SELL_ID "
                   + "JOIN MENU M ON D.MENU_ID = M.MENU_ID "
                   + "WHERE DATE(S.SELL_TIME) = CURDATE() AND S.PAY_STATUS = '승인'" + who + " "
                   + "GROUP BY M.MENU_NAME ORDER BY QTY DESC, AMT DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int i = 1;
            if (staffId != null) pstmt.setInt(i++, staffId);
            pstmt.setInt(i, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[] { rs.getString("MENU_NAME"), rs.getInt("QTY"), rs.getInt("AMT") });
                }
            }
        }
        return list;
    }

    // 오늘 매출 요약을 담는 객체 (마감 정산 창에서 사용)
    public static class DailySummary {
        public int count, total, cash, card, point, dineIn, takeout, cancelCount, cancelAmount;
    }

    // ResultSet 한 행 → Sell 객체
    private Sell toSell(ResultSet rs, String timeText) throws SQLException {
        int staff = rs.getInt("STAFF_ID");
        Integer staffId = rs.wasNull() ? null : staff;
        int cust = rs.getInt("CUST_ID");
        Integer custId = rs.wasNull() ? null : cust;
        return new Sell(rs.getInt("SELL_ID"), timeText, staffId, custId,
                rs.getInt("ORDER_NO"), rs.getString("ORDER_TYPE"), rs.getInt("TOTAL_PRICE"),
                rs.getInt("CARD_AMOUNT"), rs.getInt("CASH_AMOUNT"), rs.getInt("POINT_AMOUNT"),
                rs.getString("PAY_STATUS"), rs.getString("ORDER_STATUS"));
    }
}
