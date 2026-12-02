package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Menu;

public class MenuDB {
    DBConnection con = new DBConnection();

    int Menu_Id;
    int Category_Id;
    String Menu_Name;
    int Price;
    String Season_Type;
    boolean Is_Sold_Out;

    public int menuCount() {
        String sql = "SELECT COUNT(MENU_ID) FROM MENU";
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

    public void loadMenuData(int menuId) {
        Menu_Id = 0;
        Category_Id = 0;
        Menu_Name = null;
        Price = 0;
        Season_Type = null;
        Is_Sold_Out = false;

        String sql = "SELECT MENU_ID, CATEGORY_ID, MENU_NAME, PRICE, SEASON_TYPE, IS_SOLD_OUT " +
                     "FROM MENU WHERE MENU_ID = ?";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, menuId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Menu_Id = rs.getInt("MENU_ID");
                    Category_Id = rs.getInt("CATEGORY_ID");
                    Menu_Name = rs.getString("MENU_NAME");
                    Price = rs.getInt("PRICE");
                    Season_Type = rs.getString("SEASON_TYPE");
                    Is_Sold_Out = rs.getBoolean("IS_SOLD_OUT");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MENU_ID, CATEGORY_ID, PRICE, IS_SOLD_OUT 조회 시 필요에 따라 형변환 사용
    public String selectColumns(int i, String column) {
        loadMenuData(i);
        if (Menu_Id == 0 && !"MENU_ID".equals(column)) {
            return null;
        }
        if ("MENU_ID".equals(column)) {
            return String.valueOf(Menu_Id);
        } else if ("CATEGORY_ID".equals(column)) {
            return String.valueOf(Category_Id);
        } else if ("MENU_NAME".equals(column)) {
            return Menu_Name;
        } else if ("PRICE".equals(column)) {
            return String.valueOf(Price);
        } else if ("SEASON_TYPE".equals(column)) {
            return Season_Type;
        } else if ("IS_SOLD_OUT".equals(column)) {
            return String.valueOf(Is_Sold_Out);
        }

        return null;
    }

    // [조회] 카테고리별 메뉴 목록 — 키오스크(KioskWin)·POS(StaffPosWin) 메뉴판에서 사용
    public List<Menu> getMenuList(int categoryId) {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT * FROM MENU WHERE CATEGORY_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Menu(rs.getInt("MENU_ID"), rs.getInt("CATEGORY_ID"),
                            rs.getString("MENU_NAME"), rs.getInt("PRICE"),
                            rs.getString("SEASON_TYPE"), rs.getBoolean("IS_SOLD_OUT")));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // [조회] 노출 중인 카테고리 목록 (탭 표시 순서대로) — POS 카운터 메뉴판에서 사용 (조준영 추가)
    public List<model.Category> getCategoryList() {
        List<model.Category> list = new ArrayList<>();
        String sql = "SELECT * FROM CATEGORY WHERE IS_ACTIVE = TRUE ORDER BY SORT_ORDER, CATEGORY_ID";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new model.Category(rs.getInt("CATEGORY_ID"),
                        rs.getString("CATEGORY_NAME"), rs.getInt("SORT_ORDER")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}