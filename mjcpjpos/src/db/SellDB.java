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
        String sql = "INSERT INTO SELL_DETAIL (SELL_ID, MENU_ID, QUANTITY, UNIT_PRICE, SUB_TOTAL, TEMP, CUP_SIZE, SHOT_COUNT) "
                   + "SELECT ?, MENU_ID, QUANTITY, UNIT_PRICE, SUB_TOTAL, TEMP, CUP_SIZE, SHOT_COUNT "
                   + "FROM SELL_DETAIL WHERE SELL_ID = ?";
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
        String sql = "SELECT S.*, DATE_FORMAT(S.SELL_TIME, '%H:%i:%s') AS TIME_TEXT, "
                   + " (SELECT GROUP_CONCAT(CONCAT(M.MENU_NAME, '(', D.TEMP, ') x', D.QUANTITY) SEPARATOR ', ') "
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
