package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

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
        String sql = "SELECT COUNT(*) FROM STOCK WHERE QUANTITY <= SAFE_STOCK";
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

    public boolean insertStockTable(String item_name, String category, int quantity, int safe_stock, String unit) {
        String sql = "INSERT INTO STOCK (ITEM_NAME, CATEGORY, QUANTITY, SAFE_STOCK, UNIT) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, item_name);
            pstmt.setString(2, category);
            pstmt.setInt(3, quantity);
            pstmt.setInt(4, safe_stock);
            pstmt.setString(5, unit);

            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStockTable(String item_name, String category, int quantity, int safe_stock, String unit, int stock_id) {
        String sql = "UPDATE STOCK SET ITEM_NAME = ?, CATEGORY = ?, QUANTITY = QUANTITY + ?, SAFE_STOCK = ?, UNIT = ?, LAST_UPDATE = NOW() WHERE STOCK_ID = ?";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, item_name);
            pstmt.setString(2, category);
            pstmt.setInt(3, quantity);
            pstmt.setInt(4, safe_stock);
            pstmt.setString(5, unit);
            pstmt.setInt(6, stock_id);

            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 발주 승인 시 기존 품목 수량을 누적하고 최근 주문 시각을 갱신한다
    public boolean addStockQuantity(int stockId, int addQty) {
        String sql = "UPDATE STOCK SET QUANTITY = QUANTITY + ?, LAST_UPDATE = NOW() WHERE STOCK_ID = ?";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, addQty);
            pstmt.setInt(2, stockId);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 품목명(대소문자 무시)으로 STOCK_ID를 조회하며 없으면 -1을 반환한다
    public int findStockIdByName(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            return -1;
        }
        String sql = "SELECT STOCK_ID FROM STOCK WHERE ITEM_NAME = ? LIMIT 1";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, itemName.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("STOCK_ID");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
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

    // 재고 상태가 '부족'(QUANTITY <= SAFE_STOCK)인 품목의 [품목명, 보유수량, 최저수량] 목록 조회
    public List<Object[]> getLowStockItems() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT ITEM_NAME, QUANTITY, SAFE_STOCK "
                   + "FROM STOCK WHERE QUANTITY <= SAFE_STOCK "
                   + "ORDER BY STOCK_ID ASC";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("ITEM_NAME"),
                    rs.getInt("QUANTITY"),
                    rs.getInt("SAFE_STOCK")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // STOCK 테이블의 전체 행을 STOCK_ID 오름차순으로 한 번에 조회한다 (결번 안전)
    public List<String[]> getAllStockRows() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT STOCK_ID, ITEM_NAME, CATEGORY, QUANTITY, SAFE_STOCK, UNIT, LAST_UPDATE "
                   + "FROM STOCK ORDER BY STOCK_ID ASC";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                int qty = rs.getInt("QUANTITY");
                int safe = rs.getInt("SAFE_STOCK");
                String status = (qty > safe) ? "정상" : "부족";
                list.add(new String[]{
                    String.valueOf(rs.getInt("STOCK_ID")),
                    rs.getString("ITEM_NAME"),
                    String.valueOf(qty),
                    String.valueOf(safe),
                    rs.getString("UNIT"),
                    status,
                    rs.getString("CATEGORY"),
                    rs.getString("LAST_UPDATE")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean isUsedInRecipe(int stockId) {
        String sql = "SELECT COUNT(*) FROM RECIPE WHERE STOCK_ID = ?";
        try (Connection conn = con.getConnection();
             PreparedStatement p = conn.prepareStatement(sql)) {
            p.setInt(1, stockId);
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // 선택한 물품을 DB에서 삭제한다 (레시피 사용 중인 경우 호출하지 말 것)
    public boolean deleteStockTable(int stockId) {
        try (Connection conn = con.getConnection()) {
            conn.setAutoCommit(false);
            try {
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
                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
