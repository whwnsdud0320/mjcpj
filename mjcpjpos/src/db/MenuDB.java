package db;

import model.Menu;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuDB {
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
        } catch (SQLException e) { e.printStackTrace(); }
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
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}