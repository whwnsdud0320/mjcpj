package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RecipeDB {
    DBConnection con = new DBConnection();
    int Recipe_Id, Menu_Id, Stock_Id, Use_Amount;

    // 메뉴 id 입력시 메뉴 이름 반환 함수
    public String getMenuNameFromMenuId(int menuId) {
        String sql = "SELECT MENU_NAME FROM MENU WHERE MENU_ID = ?";
        String menu = null;

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, menuId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    menu = rs.getString("MENU_NAME");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return menu;
    }

    public String getStockNameFromStockId(int stokcId) {
        String sql = "SELECT ITEM_NAME FROM STOCK WHERE STOCK_ID = ?";
        String stock = null;

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, stokcId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    stock = rs.getString("ITEM_NAME");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stock;
    }

    public int getRecipeTableSize() {
        String sql = "SELECT COUNT(RECIPE_ID) FROM RECIPE";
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

    public void loadRecipeData(int recipe_Id) {
        Recipe_Id = 0;
        Menu_Id = 0;
        Stock_Id = 0;
        Use_Amount = 0;

        String sql = "SELECT RECIPE_ID, MENU_ID, STOCK_ID, USE_AMOUNT FROM RECIPE WHERE RECIPE_ID = ?";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, recipe_Id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Recipe_Id = rs.getInt("RECIPE_ID");
                    Menu_Id = rs.getInt("MENU_ID");
                    Stock_Id = rs.getInt("STOCK_ID");
                    Use_Amount = rs.getInt("USE_AMOUNT");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int selectColumns(int i, String column) {
        loadRecipeData(i);
        if (Recipe_Id == 0 && !"RECIPE_ID".equals(column)) {
            return 0;
        }
        if ("RECIPE_ID".equals(column)) {
            return Recipe_Id;
        } else if ("MENU_ID".equals(column)) {
            return Menu_Id;
        } else if ("STOCK_ID".equals(column)) {
            return Stock_Id;
        } else if ("USE_AMOUNT".equals(column)) {
            return Use_Amount;
        }

        return 0;
    }

    public ArrayList<String[]> getUpRecipeTableRow() {
        ArrayList<String[]> list = new ArrayList<>();
        String sql = "SELECT MIN(r.RECIPE_ID) AS RECIPE_ID, m.MENU_ID, m.MENU_NAME "
                   + "FROM MENU m "
                   + "JOIN RECIPE r ON m.MENU_ID = r.MENU_ID "
                   + "GROUP BY m.MENU_ID, m.MENU_NAME "
                   + "ORDER BY RECIPE_ID";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String[] row = new String[3];
                row[0] = String.valueOf(rs.getInt("RECIPE_ID"));
                row[1] = String.valueOf(rs.getInt("MENU_ID"));
                row[2] = rs.getString("MENU_NAME");
                list.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public ArrayList<String[]> getDownRecipeTableRow(int recipeId) {
        ArrayList<String[]> list = new ArrayList<>();
        String sql = "SELECT "
                   + "    s.STOCK_ID, "
                   + "    s.ITEM_NAME, "
                   + "    MIN(r.USE_AMOUNT) AS USE_AMOUNT, "
                   + "    s.UNIT "
                   + "FROM RECIPE target "
                   + "JOIN RECIPE r "
                   + "    ON target.MENU_ID = r.MENU_ID "
                   + "JOIN STOCK s "
                   + "    ON r.STOCK_ID = s.STOCK_ID "
                   + "WHERE target.RECIPE_ID = ? "
                   + "GROUP BY s.STOCK_ID, s.ITEM_NAME, s.UNIT "
                   + "ORDER BY s.STOCK_ID";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, recipeId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String[] row = new String[4];
                    row[0] = String.valueOf(rs.getInt("STOCK_ID"));
                    row[1] = rs.getString("ITEM_NAME");
                    row[2] = String.valueOf(rs.getDouble("USE_AMOUNT"));
                    row[3] = rs.getString("UNIT");
                    list.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // 재고명(ITEM_NAME)으로 STOCK_ID 조회 (없으면 -1)
    public int findStockIdByName(String itemName) {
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

    // 레시피명(메뉴명)과 재고명, 사용량으로 RECIPE 테이블에 1건 저장한다
    public boolean insertRecipeItem(String recipeName, String ingredientName, int useAmount) {
        if (recipeName == null || recipeName.isBlank()) {
            return false;
        }
        int menuId = findMenuIdByName(recipeName);
        return insertRecipeItem(menuId, ingredientName, useAmount);
    }
 // 메뉴명(MENU.MENU)으로 MENU_ID 조회 (없으면 -1)
    public int findMenuIdByName(String menuName) {
        String sql = "SELECT MENU_ID FROM MENU WHERE MENU_NAME = ? LIMIT 1";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, menuName.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("MENU_ID");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // CATEGORY_NAME으로 CATEGORY_ID 조회 (없으면 등록된 첫 번째 카테고리 ID 반환)
    private int findCategoryIdByName(String categoryName) {
        String sql = "SELECT CATEGORY_ID FROM CATEGORY WHERE CATEGORY_NAME = ? LIMIT 1";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, categoryName == null ? "커피" : categoryName.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("CATEGORY_ID");
                }
            }
            try (PreparedStatement fallback = conn.prepareStatement("SELECT CATEGORY_ID FROM CATEGORY ORDER BY CATEGORY_ID ASC LIMIT 1");
                 ResultSet rs2 = fallback.executeQuery()) {
                if (rs2.next()) {
                    return rs2.getInt("CATEGORY_ID");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1;
    }

    // MENU 테이블에 없는 메뉴면 새로 등록하고 생성된 MENU_ID 반환
    public int getOrCreateMenuId(String menuName, int price, String category) {
        int existingId = findMenuIdByName(menuName);
        if (existingId > 0) {
            return existingId;
        }

        int categoryId = findCategoryIdByName(
            (category == null || category.isBlank()) ? "커피" : category
        );

        String sql = "INSERT INTO MENU (MENU_NAME, PRICE, CATEGORY_ID, SEASON_TYPE, IS_SOLD_OUT) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, menuName.trim());
            pstmt.setInt(2, Math.max(price, 0));
            pstmt.setInt(3, categoryId);
            pstmt.setString(4, "상시");
            pstmt.setBoolean(5, false);

            if (pstmt.executeUpdate() > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // MENU_ID에 대한 여러 재료를 하나의 트랜잭션으로 저장하며, 한 건이라도 실패하면 전체 롤백한다
    public boolean insertRecipeItems(int menuId, Map<String, Double> ingredientAmounts) {
        if (menuId <= 0 || ingredientAmounts == null || ingredientAmounts.isEmpty()) {
            return false;
        }
        String findStockSql = "SELECT STOCK_ID FROM STOCK WHERE ITEM_NAME = ? LIMIT 1";
        String insertSql = "INSERT INTO RECIPE (MENU_ID, STOCK_ID, USE_AMOUNT) VALUES (?, ?, ?)";
        try (Connection conn = con.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement findStmt = conn.prepareStatement(findStockSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                for (Map.Entry<String, Double> entry : ingredientAmounts.entrySet()) {
                    String ingredientName = entry.getKey();
                    double useAmount = entry.getValue();
                    if (ingredientName == null || ingredientName.isBlank() || useAmount <= 0) {
                        conn.rollback();
                        return false;
                    }
                    int stockId = -1;
                    findStmt.setString(1, ingredientName.trim());
                    try (ResultSet rs = findStmt.executeQuery()) {
                        if (rs.next()) {
                            stockId = rs.getInt("STOCK_ID");
                        }
                    }
                    if (stockId <= 0) {
                        System.out.println("STOCK 테이블에 없는 재고명입니다: " + ingredientName);
                        conn.rollback();
                        return false;
                    }
                    insertStmt.setInt(1, menuId);
                    insertStmt.setInt(2, stockId);
                    insertStmt.setDouble(3, useAmount);
                    insertStmt.executeUpdate();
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

    // 레시피 1건 저장 (MENU_ID, STOCK_ID, USE_AMOUNT)
    public boolean insertRecipeItem(int menuId, String ingredientName, double useAmount) {
        int stockId = findStockIdByName(ingredientName);
        if (menuId <= 0 || stockId <= 0) {
            System.out.println("유효하지 않은 MENU_ID 또는 STOCK 재고명입니다: " + ingredientName);
            return false;
        }

        String sql = "INSERT INTO RECIPE (MENU_ID, STOCK_ID, USE_AMOUNT) VALUES (?, ?, ?)";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, menuId);
            pstmt.setInt(2, stockId);
            pstmt.setDouble(3, useAmount);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 등록된 레시피(메뉴) 목록 조회 (MENU JOIN RECIPE)
    public List<String> getAllRecipeNames() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT m.MENU_NAME "
                   + "FROM MENU m "
                   + "JOIN RECIPE r ON m.MENU_ID = r.MENU_ID "
                   + "ORDER BY m.MENU_NAME ASC";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString("MENU_NAME");
                if (name != null && !name.isBlank()) {
                    list.add(name);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // MENU 테이블에 있으나 RECIPE 테이블에 등록되지 않은 메뉴명 목록 조회
    public List<String> getUnregisteredRecipeMenuNames() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT m.MENU_NAME "
                   + "FROM MENU m "
                   + "WHERE NOT EXISTS ("
                   + "    SELECT 1 FROM RECIPE r WHERE r.MENU_ID = m.MENU_ID"
                   + ") "
                   + "ORDER BY m.MENU_NAME ASC";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString("MENU_NAME");
                if (name != null && !name.isBlank()) {
                    list.add(name);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // STOCK 테이블에 등록된 물품명(ITEM_NAME)과 단위(UNIT) 매핑 조회
    public Map<String, String> getStockItemUnits() {
        Map<String, String> map = new LinkedHashMap<>();
        String sql = "SELECT ITEM_NAME, UNIT FROM STOCK ORDER BY ITEM_NAME ASC";
        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString("ITEM_NAME");
                String unit = rs.getString("UNIT");
                if (name != null && !name.isBlank()) {
                    map.put(name, unit == null ? "" : unit.trim());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    // 선택한 메뉴명들의 레시피 행들을 RECIPE 테이블에서 일괄 삭제
    public boolean deleteRecipesByNames(List<String> menuNames) {
        if (menuNames == null || menuNames.isEmpty()) {
            return false;
        }

        String sql = "DELETE r FROM RECIPE r "
                   + "JOIN MENU m ON r.MENU_ID = m.MENU_ID "
                   + "WHERE m.MENU_NAME = ?";
        try (Connection conn = con.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                int totalDeleted = 0;
                for (String name : menuNames) {
                    pstmt.setString(1, name);
                    totalDeleted += pstmt.executeUpdate();
                }
                conn.commit();
                return totalDeleted > 0;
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