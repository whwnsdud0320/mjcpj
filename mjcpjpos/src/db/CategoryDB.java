package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CategoryDB {
    DBConnection con = new DBConnection();

    int Category_Id;
    String Category_Name;
    int Sort_Order;
    boolean Is_Active;

    public int categoryCount() {
        String sql = "SELECT COUNT(CATEGORY_ID) FROM CATEGORY";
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
    public void loadCategoryData(int categoryId) {
        Category_Id = 0;
        Category_Name = null;
        Sort_Order = 0;
        Is_Active = false;

        String sql = "SELECT CATEGORY_ID, CATEGORY_NAME, SORT_ORDER, IS_ACTIVE " +
                     "FROM CATEGORY WHERE CATEGORY_ID = ?";

        try (Connection conn = con.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Category_Id = rs.getInt("CATEGORY_ID");
                    Category_Name = rs.getString("CATEGORY_NAME");
                    Sort_Order = rs.getInt("SORT_ORDER");
                    Is_Active = rs.getBoolean("IS_ACTIVE");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // CATEGORY_ID, SORT_ORDER, IS_ACTIVE 조회 시 필요에 따라 형변환 사용
    public String selectColumns(int i, String column) {
        loadCategoryData(i);
        if (Category_Id == 0 && !"CATEGORY_ID".equals(column)) {
            return null;
        }

        if ("CATEGORY_ID".equals(column)) {
            return String.valueOf(Category_Id);
        } else if ("CATEGORY_NAME".equals(column)) {
            return Category_Name;
        } else if ("SORT_ORDER".equals(column)) {
            return String.valueOf(Sort_Order);
        } else if ("IS_ACTIVE".equals(column)) {
            return String.valueOf(Is_Active);
        }

        return null;
    }
}