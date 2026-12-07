package shared;

import exception.OutOfStockException;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StockManager {
    public synchronized void checkAndDecreaseStock(Connection conn, Map<Integer, Integer> cartMap)
            throws OutOfStockException, SQLException {
        for (Map.Entry<Integer, Integer> entry : cartMap.entrySet()) {
            int menuId = entry.getKey();
            int qty = entry.getValue();
            String sql = "SELECT S.STOCK_ID, S.ITEM_NAME, S.QUANTITY, R.USE_AMOUNT FROM RECIPE R " +
                         "JOIN STOCK S ON R.STOCK_ID = S.STOCK_ID WHERE R.MENU_ID = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, menuId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        String itemName = rs.getString("ITEM_NAME");
                        int required = rs.getInt("USE_AMOUNT") * qty;
                        int current = rs.getInt("QUANTITY");
                        if (current < required) {
                            throw new OutOfStockException("[" + itemName + "] 재고가 부족하여 결제할 수 없습니다.");
                        }
                    }
                }
            }
        }
        for (Map.Entry<Integer, Integer> entry : cartMap.entrySet()) {
            int menuId = entry.getKey();
            int qty = entry.getValue();
            String sql = "SELECT STOCK_ID, USE_AMOUNT FROM RECIPE WHERE MENU_ID = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, menuId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        int stockId = rs.getInt("STOCK_ID");
                        int required = rs.getInt("USE_AMOUNT") * qty;
                        String update = "UPDATE STOCK SET QUANTITY = QUANTITY - ?, LAST_UPDATE = NOW() WHERE STOCK_ID = ?";
                        try (PreparedStatement upd = conn.prepareStatement(update)) {
                            upd.setInt(1, required); upd.setInt(2, stockId); upd.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    // 주문(SELL_ID)의 SELL_DETAIL(CUP_SIZE, SHOT_COUNT)을 반영해 재고 확인 및 차감
    public synchronized void checkAndDecreaseStock(Connection conn, int sellId)
            throws OutOfStockException, SQLException {
        Map<Integer, Integer> requiredByStock = new LinkedHashMap<>();
        Map<Integer, String> itemNames = new LinkedHashMap<>();
        Map<Integer, Integer> currentQty = new LinkedHashMap<>();

        collectRequiredStockBySellId(conn, sellId, requiredByStock, itemNames, currentQty);

        for (Map.Entry<Integer, Integer> entry : requiredByStock.entrySet()) {
            int stockId = entry.getKey();
            int required = entry.getValue();
            int current = currentQty.getOrDefault(stockId, 0);
            if (current < required) {
                throw new OutOfStockException("[" + itemNames.get(stockId) + "] 재고가 부족하여 결제할 수 없습니다.");
            }
        }

        String update = "UPDATE STOCK SET QUANTITY = QUANTITY - ?, LAST_UPDATE = NOW() WHERE STOCK_ID = ?";
        try (PreparedStatement upd = conn.prepareStatement(update)) {
            for (Map.Entry<Integer, Integer> entry : requiredByStock.entrySet()) {
                upd.setInt(1, entry.getValue());
                upd.setInt(2, entry.getKey());
                upd.executeUpdate();
            }
        }
    }

    // 결제 취소 시 SELL_DETAIL(CUP_SIZE, SHOT_COUNT) 기준으로 차감했던 재고 복구
    public synchronized void restoreStock(Connection conn, int sellId) throws SQLException {
        Map<Integer, Integer> requiredByStock = new LinkedHashMap<>();
        collectRequiredStockBySellId(conn, sellId, requiredByStock, new LinkedHashMap<>(), new LinkedHashMap<>());

        String update = "UPDATE STOCK SET QUANTITY = QUANTITY + ?, LAST_UPDATE = NOW() WHERE STOCK_ID = ?";
        try (PreparedStatement upd = conn.prepareStatement(update)) {
            for (Map.Entry<Integer, Integer> entry : requiredByStock.entrySet()) {
                upd.setInt(1, entry.getValue());
                upd.setInt(2, entry.getKey());
                upd.executeUpdate();
            }
        }
    }

    // SELL_DETAIL 행별 CUP_SIZE(LARGE 1.5배·VENTI 2배, 원두·소모품 제외, 반올림)와 SHOT_COUNT(원두 추가)를 계산하여 STOCK_ID별 차감량 집계
    private void collectRequiredStockBySellId(Connection conn, int sellId,
                                              Map<Integer, Integer> requiredByStock,
                                              Map<Integer, String> itemNames,
                                              Map<Integer, Integer> currentQty) throws SQLException {
        String detailSql = "SELECT MENU_ID, QUANTITY, CUP_SIZE, SHOT_COUNT FROM SELL_DETAIL WHERE SELL_ID = ?";
        String recipeSql = "SELECT S.STOCK_ID, S.ITEM_NAME, S.CATEGORY, S.QUANTITY, R.USE_AMOUNT "
                         + "FROM RECIPE R JOIN STOCK S ON R.STOCK_ID = S.STOCK_ID WHERE R.MENU_ID = ?";

        try (PreparedStatement detailStmt = conn.prepareStatement(detailSql);
             PreparedStatement recipeStmt = conn.prepareStatement(recipeSql)) {
            detailStmt.setInt(1, sellId);
            try (ResultSet detailRs = detailStmt.executeQuery()) {
                while (detailRs.next()) {
                    int menuId = detailRs.getInt("MENU_ID");
                    int orderQty = detailRs.getInt("QUANTITY");
                    String cupSize = detailRs.getString("CUP_SIZE");
                    int shotCount = Math.max(0, detailRs.getInt("SHOT_COUNT"));
                    double sizeMultiplier = getSizeMultiplier(cupSize);

                    recipeStmt.setInt(1, menuId);
                    try (ResultSet recipeRs = recipeStmt.executeQuery()) {
                        while (recipeRs.next()) {
                            int stockId = recipeRs.getInt("STOCK_ID");
                            String itemName = recipeRs.getString("ITEM_NAME");
                            String category = recipeRs.getString("CATEGORY");
                            int current = recipeRs.getInt("QUANTITY");
                            double useAmount = recipeRs.getDouble("USE_AMOUNT");

                            double perCupAmount = calculatePerCupAmount(useAmount, category, sizeMultiplier, shotCount);
                            int totalRequired = (int) Math.round(perCupAmount * orderQty);

                            requiredByStock.merge(stockId, totalRequired, Integer::sum);
                            itemNames.putIfAbsent(stockId, itemName);
                            currentQty.putIfAbsent(stockId, current);
                        }
                    }
                }
            }
        }
    }

    private double getSizeMultiplier(String cupSize) {
        if (cupSize == null) return 1.0;
        String normalized = cupSize.trim().toUpperCase();
        if ("VENTI".equals(normalized)) {
            return 2.0;
        }
        if ("LARGE".equals(normalized)) {
            return 1.5;
        }
        return 1.0;
    }

    private double calculatePerCupAmount(double useAmount, String category, double sizeMultiplier, int shotCount) {
        if (isBeanCategory(category)) {
            return useAmount * (1 + shotCount);
        }
        if (!isConsumableCategory(category)) {
            return useAmount * sizeMultiplier;
        }
        return useAmount;
    }

    private boolean isBeanCategory(String category) {
        return category != null && category.trim().contains("원두");
    }

    private boolean isConsumableCategory(String category) {
        if (category == null) return false;
        String trimmed = category.trim();
        return trimmed.contains("소모품") || trimmed.contains("컵") || trimmed.contains("용기");
    }

    // 결제 취소 시 재고 되돌리기 (조준영 추가)
    // cartMap: 메뉴 번호 → 수량. 레시피 사용량 × 수량만큼 다시 더한다.
    public synchronized void restoreStock(Connection conn, Map<Integer, Integer> cartMap) throws SQLException {
        String sql = "UPDATE STOCK S JOIN RECIPE R ON S.STOCK_ID = R.STOCK_ID "
                   + "SET S.QUANTITY = S.QUANTITY + R.USE_AMOUNT * ?, S.LAST_UPDATE = NOW() "
                   + "WHERE R.MENU_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Map.Entry<Integer, Integer> entry : cartMap.entrySet()) {
                pstmt.setInt(1, entry.getValue());
                pstmt.setInt(2, entry.getKey());
                pstmt.executeUpdate();
            }
        }
    }

    public synchronized boolean processOrder(List<String> itemNames, List<String> categories,
                                           List<String> units, List<Integer> quantities,
                                           List<Integer> safeStocks) {
        if (itemNames == null || itemNames.isEmpty() || quantities == null || quantities.isEmpty()) {
            return false;
        }
        int size = Math.min(itemNames.size(), quantities.size());
        try (Connection conn = db.DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                java.util.Map<String, Integer> newIdsInBatch = new java.util.HashMap<>();
                int processed = 0;

                for (int i = 0; i < size; i++) {
                    String rawName = itemNames.get(i);
                    String name = (rawName == null) ? "" : rawName.trim();
                    if (name.isBlank()) continue;

                    String cat = (categories != null && i < categories.size() && categories.get(i) != null)
                            ? categories.get(i).trim() : "";
                    String unit = (units != null && i < units.size() && units.get(i) != null)
                            ? units.get(i).trim() : "";
                    int qty = quantities.get(i);
                    int safe = (safeStocks != null && i < safeStocks.size()) ? safeStocks.get(i) : 0;
                    if (qty <= 0) continue;

                    String key = name.toLowerCase();
                    int stockId = newIdsInBatch.getOrDefault(key, -1);
                    if (stockId <= 0) {
                        try (PreparedStatement p = conn.prepareStatement(
                                "SELECT STOCK_ID FROM STOCK WHERE ITEM_NAME = ?")) {
                            p.setString(1, name);
                            try (ResultSet rs = p.executeQuery()) {
                                if (rs.next()) stockId = rs.getInt(1);
                            }
                        }
                    }

                    if (stockId > 0) {
                        try (PreparedStatement p = conn.prepareStatement(
                                "UPDATE STOCK SET QUANTITY = QUANTITY + ?, LAST_UPDATE = NOW() WHERE STOCK_ID = ?")) {
                            p.setInt(1, qty);
                            p.setInt(2, stockId);
                            p.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement p = conn.prepareStatement(
                                "INSERT INTO STOCK (ITEM_NAME, CATEGORY, QUANTITY, SAFE_STOCK, UNIT) VALUES (?, ?, ?, ?, ?)",
                                Statement.RETURN_GENERATED_KEYS)) {
                            p.setString(1, name);
                            p.setString(2, cat);
                            p.setInt(3, qty);
                            p.setInt(4, safe);
                            p.setString(5, unit);
                            p.executeUpdate();
                            try (ResultSet keys = p.getGeneratedKeys()) {
                                if (keys.next()) {
                                    newIdsInBatch.put(key, keys.getInt(1));
                                }
                            }
                        }
                    }
                    processed++;
                }

                if (processed == 0) {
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
