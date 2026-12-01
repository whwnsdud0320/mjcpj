package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class RecipeDB {
    DBConnection con = new DBConnection();
    int Recipe_Id, Menu_Id, Stock_Id, Use_Amount;
    
    
    //메뉴 id 입력시 메뉴 이름 반환 함수
    public String getMenuNameFromMenuId (int menuId) {
    	String sql = "SELECT MENU_NAME FROM MENU WHERE MENU_ID = ?";
        String menu = null;

        try (Connection conn = con.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
        	
	               pstmt.setInt(1, menuId);
	               try (ResultSet rs = pstmt.executeQuery()) {
	                   if (rs.next()) {
	                       menu = rs.getString("MENU_ID");
	 
	                   }
	               }
           } catch (Exception e) {
               e.printStackTrace();
           }
        return menu;
    }
    
    public String getStockNameFromStockId (int stokcId) {
    	String sql = "SELECT ITEM_NAME FROM MENU WHERE STOCK_ID = ?";
        String stock = null;
        
        try (Connection conn = con.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
        	
	               pstmt.setInt(1, stokcId);
	               try (ResultSet rs = pstmt.executeQuery()) {
	                   if (rs.next()) {
	                	   stock = rs.getString("STOCK_ID");
	 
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

    private int maxStockId() {
        String sql = "SELECT COALESCE(MAX(RECIPE_ID), 0) FROM RECIPE";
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
    
    public void loadRecipeData(int recipe_Id) {
        Recipe_Id= 0;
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
            return (Integer) null;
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

        return (Integer) null;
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
}
