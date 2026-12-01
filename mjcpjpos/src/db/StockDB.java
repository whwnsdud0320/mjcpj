package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StockDB {
    DBConnection con = new DBConnection();

    int Stock_Id;
    String Item_Name;
    String Category;
    int Quantity;
    int Safe_Stock;
    String Unit;
    String Last_Update;

    public int stockCount() {
        String sql = "SELECT COUNT(STOCK_ID) FROM STOCK";
        int count = 0;

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return count;
    }

    private int maxStockId() {
        String sql = "SELECT COALESCE(MAX(STOCK_ID), 0) FROM STOCK";
        int maxId = 0;

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                maxId = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return maxId;
    }

    public void loadStockData(int stockId) {
        Stock_Id = 0;
        Item_Name = null;
        Category = null;
        Quantity = 0;
        Safe_Stock = 0;
        Unit = null;
        Last_Update = null;

        String sql = "SELECT STOCK_ID, ITEM_NAME, CATEGORY, QUANTITY, SAFE_STOCK, UNIT, LAST_UPDATE "
                   + "FROM STOCK WHERE STOCK_ID = ?";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, stockId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Stock_Id = rs.getInt("STOCK_ID");
                    Item_Name = rs.getString("ITEM_NAME");
                    Category = rs.getString("CATEGORY");
                    Quantity = rs.getInt("QUANTITY");
                    Safe_Stock = rs.getInt("SAFE_STOCK");
                    Unit = rs.getString("UNIT");
                    Last_Update = rs.getString("LAST_UPDATE");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // QUANTITY, SAFE_STOCK, STOCK_ID 조회 시 필요에 따라 Integer.parseInt 변환 사용
    public String selectColumns(int i, String column) {
        loadStockData(i);
        if (Stock_Id == 0 && !"STOCK_ID".equals(column)) {
            return null;
        }

        if ("STOCK_ID".equals(column)) {
            return String.valueOf(Stock_Id);
        } else if ("ITEM_NAME".equals(column)) {
            return Item_Name;
        } else if ("CATEGORY".equals(column)) {
            return Category;
        } else if ("QUANTITY".equals(column)) {
            return String.valueOf(Quantity);
        } else if ("SAFE_STOCK".equals(column)) {
            return String.valueOf(Safe_Stock);
        } else if ("UNIT".equals(column)) {
            return Unit;
        } else if ("LAST_UPDATE".equals(column)) {
            return Last_Update;
        }

        return null;
    }

    public int stockWarning() {
        int count = 0;
        int maxId = maxStockId();

        for (int i = 1; i <= maxId; i++) {
            loadStockData(i);
            if (Stock_Id != 0 && Quantity <= Safe_Stock) {
                count++;
            }
        }
        return count;
    }

    public void insertStockTable(String item_name, String category, int quantity, int safe_stock, String unit) {
        DBConnection dbCon = new DBConnection();
        int rowsAffected = 0;
        String sql = "INSERT INTO STOCK (ITEM_NAME, CATEGORY, QUANTITY, SAFE_STOCK, UNIT) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, item_name);
            pstmt.setString(2, category);
            pstmt.setInt(3, quantity);
            pstmt.setInt(4, safe_stock);
            pstmt.setString(5, unit);

            rowsAffected = pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateStockTable(String item_name, String category, int quantity, int safe_stock, String unit, int stock_id) {
        DBConnection dbCon = new DBConnection();
        int rowsAffected = 0;

        String sql = "UPDATE STOCK SET ITEM_NAME = ?, CATEGORY = ?, QUANTITY = ?, SAFE_STOCK = ?, UNIT = ? WHERE STOCK_ID = ?";

        try (Connection conn = dbCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, item_name);
            pstmt.setString(2, category);
            pstmt.setInt(3, quantity + Integer.parseInt(selectColumns(stock_id, "QUANTITY")));
            pstmt.setInt(4, safe_stock);
            pstmt.setString(5, unit);
            pstmt.setInt(6, stock_id);

            rowsAffected = pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 수정 적용: 입력한 수량/정보로 STOCK 테이블 직접 업데이트
    public boolean editStockTable(String itemName, String category, int quantity, int safeStock, String unit, int stockId) {
        String sql = "UPDATE STOCK SET ITEM_NAME = ?, CATEGORY = ?, QUANTITY = ?, SAFE_STOCK = ?, UNIT = ? WHERE STOCK_ID = ?";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, itemName);
            pstmt.setString(2, category);
            pstmt.setInt(3, quantity);
            pstmt.setInt(4, safeStock);
            pstmt.setString(5, unit);
            pstmt.setInt(6, stockId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 선택한 물품을 삭제하고 STOCK_ID 와 RECIPE.STOCK_ID 를 재정렬한다
    public boolean deleteStockTable(int stockId) {
        try (Connection conn = con.getConnection()) {

            // FK 검사 비활성화 (ID 재정렬 중 일시적 불일치 허용)
            try (PreparedStatement p = conn.prepareStatement("SET FOREIGN_KEY_CHECKS = 0")) {
                p.execute();
            }

            conn.setAutoCommit(false);
            try {
                // 1. 해당 재고를 참조하는 레시피 행 삭제
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM RECIPE WHERE STOCK_ID = ?")) {
                    p.setInt(1, stockId);
                    p.executeUpdate();
                }

                // 2. 재고 행 삭제
                int affected;
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM STOCK WHERE STOCK_ID = ?")) {
                    p.setInt(1, stockId);
                    affected = p.executeUpdate();
                }
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                // 3. 삭제된 ID 이후의 RECIPE.STOCK_ID 를 1씩 당김
                try (PreparedStatement p = conn.prepareStatement(
                        "UPDATE RECIPE SET STOCK_ID = STOCK_ID - 1 WHERE STOCK_ID > ?")) {
                    p.setInt(1, stockId);
                    p.executeUpdate();
                }

                // 4. 삭제된 ID 이후의 STOCK.STOCK_ID 를 1씩 당김
                try (PreparedStatement p = conn.prepareStatement(
                        "UPDATE STOCK SET STOCK_ID = STOCK_ID - 1 WHERE STOCK_ID > ?")) {
                    p.setInt(1, stockId);
                    p.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);

                // FK 검사 재활성화
                try (PreparedStatement p = conn.prepareStatement("SET FOREIGN_KEY_CHECKS = 1")) {
                    p.execute();
                }

                // AUTO_INCREMENT 를 현재 최대값 + 1 로 재설정
                try (PreparedStatement p = conn.prepareStatement(
                        "SELECT COALESCE(MAX(STOCK_ID), 0) + 1 FROM STOCK");
                     ResultSet rs = p.executeQuery()) {
                    if (rs.next()) {
                        int nextId = rs.getInt(1);
                        try (PreparedStatement alt = conn.prepareStatement(
                                "ALTER TABLE STOCK AUTO_INCREMENT = " + nextId)) {
                            alt.execute();
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}