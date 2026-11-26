package shared;
import java.sql.*;

public class StampManager {
    public synchronized void addStamps(Connection conn, int custId, int count) throws SQLException {
        String sql = "UPDATE CUSTOMER SET STAMP_COUNT = STAMP_COUNT + ? WHERE CUST_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, count); pstmt.setInt(2, custId); pstmt.executeUpdate();
        }
    }

    // 결제 취소 시 스탬프 되돌리기 (조준영 추가)
    //  - 이 주문(SELL_ID)의 STAMP_LOG 변동 합계를 구한다 (적립 +, 사용 −)
    //  - 합계만큼 CUSTOMER.STAMP_COUNT에서 빼고, 'ROLLBACK' 내역을 남긴다
    //    → 적립한 스탬프는 회수되고, 사용한 스탬프는 돌려받는다
    public synchronized void rollbackStamps(Connection conn, int sellId) throws SQLException {
        String sumSql = "SELECT CUST_ID, SUM(CHANGE_COUNT) AS NET FROM STAMP_LOG WHERE SELL_ID = ? GROUP BY CUST_ID";
        String updSql = "UPDATE CUSTOMER SET STAMP_COUNT = GREATEST(0, STAMP_COUNT - ?) WHERE CUST_ID = ?";
        String logSql = "INSERT INTO STAMP_LOG (CUST_ID, SELL_ID, LOG_TYPE, CHANGE_COUNT, LOG_TIME) "
                      + "VALUES (?, ?, 'ROLLBACK', ?, NOW())";
        try (PreparedStatement sum = conn.prepareStatement(sumSql)) {
            sum.setInt(1, sellId);
            try (ResultSet rs = sum.executeQuery()) {
                while (rs.next()) {
                    int custId = rs.getInt("CUST_ID");
                    int net = rs.getInt("NET");
                    if (net == 0) continue;   // 이미 되돌렸거나 변동이 없음
                    try (PreparedStatement upd = conn.prepareStatement(updSql);
                         PreparedStatement log = conn.prepareStatement(logSql)) {
                        upd.setInt(1, net); upd.setInt(2, custId); upd.executeUpdate();
                        log.setInt(1, custId); log.setInt(2, sellId); log.setInt(3, -net); log.executeUpdate();
                    }
                }
            }
        }
    }

    // 결제 변경 시 스탬프 내역을 새 결제 번호로 옮기기 (조준영 추가)
    // → 나중에 새 결제를 취소해도 스탬프가 올바르게 되돌려진다
    public synchronized void moveStampLogs(Connection conn, int fromSellId, int toSellId) throws SQLException {
        String sql = "UPDATE STAMP_LOG SET SELL_ID = ? WHERE SELL_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, toSellId); pstmt.setInt(2, fromSellId); pstmt.executeUpdate();
        }
    }
}
