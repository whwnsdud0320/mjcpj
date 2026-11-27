package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SupplyDB {
    DBConnection con = new DBConnection();

    // 기본값(테스트 데이터) 세팅
    String Supply_Name;
    String Unit;
    int Stock_Qty;
    int Min_Qty;
    int Supply_Id;
    String Status;
    
    
    public int supplyCount () {
        String sql = "SELECT COUNT(SUPPLY_ID) FROM SUPPLY";
        int count = 0;

        // try-with-resources 문법으로 자원 자동 해제
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                count = rs.getInt(1); // 첫 번째 컬럼(COUNT 결과)을 int로 추출
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return count;
    }

    public void loadSupplyData(int supplyId) {
        // 이전 데이터 잔존 방지를 위한 초기화
        Supply_Name = null;
        Unit = null;
        Stock_Qty = 0;
        Min_Qty = 0;
        Status = null;
        Supply_Id = 0;
        

        String sql = "SELECT SUPPLY_ID, SUPPLY_NAME, UNIT, STOCK_QTY, MIN_QTY, STATUS FROM SUPPLY WHERE SUPPLY_ID = ?";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, supplyId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Supply_Name = rs.getString("SUPPLY_NAME");
                    Unit = rs.getString("UNIT");
                    Stock_Qty = rs.getInt("STOCK_QTY");
                    Min_Qty = rs.getInt("MIN_QTY");
                    Status = rs.getString("STATUS");
                    Supply_Id = rs.getInt("SUPPLY_ID");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } // 1. catch 블록 닫힘
    }
    // 함수 호출시 STOCK_QTY, MIN_QT는 INT 형변환 필요
    public String selectColumns(int i, String column) {
        	loadSupplyData(i);
        if ("SUPPLY_NAME".equals(column)) {
            return Supply_Name;
        } else if ("UNIT".equals(column)) {
            return Unit;
        } else if ("STOCK_QTY".equals(column)) {
            return String.valueOf(Stock_Qty);
        } else if ("MIN_QTY".equals(column)) {
            return String.valueOf(Min_Qty);
        } else if ("STATUS".equals(column)) {
            return Status;
        } else if ("SUPPLY_ID".equals(column)) {
        	return String.valueOf(Supply_Id);
        }
        
        return null;
    }
    
	public int supplyWaring () {
		int count = 0, min, max;
		for (int i = 1; i <= supplyCount(); i++) {
			max = Integer.parseInt(selectColumns(i, "STOCK_QTY"));
			min = Integer.parseInt(selectColumns(i, "MIN_QTY"));
			
			if (max <= min) {
				count ++;
			}
		}
		return count;
	}
}
