package view.stock;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import db.StockDB;
import view.stock.POPUP.StockCartState;

public class Stocklogic {
    TextSettings ts = new TextSettings();
    StockDB sd = new StockDB();
    StockCartState cartstate;

    // 현재 재고 수량이 최소 기준 이하인 품목의 수를 반환하여 발주 경고 여부를 알린다
    public int supplyWaring() {
        return sd.stockWarning();
    }

    // DB의 전체 재고 목록을 테이블 행 형식 배열 리스트로 반환한다 (결번 안전)
    public List<String[]> getAllTableRows() {
        return sd.getAllStockRows();
    }

    // 주어진 재고 번호(num)에 해당하는 재고 정보를 문자열 배열로 반환한다
    public String[] getTableRow(int num) {
        // SUPPLY_ID, SUPPLY_NAME, UNIT, STOCK_QTY, MIN_QTY, STATUS 순서대로 저장
        if (num <= 0 || num != ts.supplyId(num)) {
            return null;
        }
        String[] s = new String[8];
        s[0] = String.valueOf(ts.supplyId(num));
        s[1] = ts.supplyName(num);
        s[2] = String.valueOf(ts.stockQty(num));
        s[3] = String.valueOf(ts.minQty(num));
        s[4] = ts.unit(num);
        s[5] = ts.status(num);
        s[6] = ts.Category(num);
        s[7] = ts.updateTime(num);
        return s;
    }

    // 장바구니에 담긴 발주 목록을 순회하여 신규 품목은 등록, 기존 품목은 수량을 누적한다 (실패 시 false)
    public boolean InsrtStockDB() {
        System.out.println("발주버튼 클릭");
        System.out.println("DB 에 발주목록 저장중");

        List<String> item_name  = StockCartState.getFood();
        List<String> category   = StockCartState.getCategory();
        List<String> unit       = StockCartState.getG();
        List<Integer> cartCount  = StockCartState.getCount();
        List<Integer> cartlCount = StockCartState.getLCount();

        if (cartCount.isEmpty()) {
            System.out.println("발주 목록이 비어 있습니다.");
            return false;
        }

        // DB에 등록된 품목명(소문자 정규화) → STOCK_ID 매핑 (결번 안전)
        Map<String, Integer> dbItemToId = new LinkedHashMap<>();
        for (String[] row : sd.getAllStockRows()) {
            String name = row[1];
            if (name != null && !name.isBlank()) {
                dbItemToId.put(name.trim().toLowerCase(), Integer.parseInt(row[0]));
            }
        }

        int processed = 0;
        for (int i = 0; i < cartCount.size(); i++) {
            String rawName   = item_name.get(i);
            String itemName  = (rawName == null) ? "" : rawName.trim();
            String cat       = (i < category.size() && category.get(i) != null) ? category.get(i).trim() : "";
            String u         = (i < unit.size() && unit.get(i) != null) ? unit.get(i).trim() : "";
            int    qty       = cartCount.get(i);
            int    lc        = (i < cartlCount.size()) ? cartlCount.get(i) : 0;

            if (itemName.isBlank() || qty <= 0) {
                System.out.println("유효하지 않은 품목 건너뜀 (index=" + i + ")");
                continue;
            }

            String key = itemName.toLowerCase();
            if (dbItemToId.containsKey(key)) {
                // 이미 등록된 품목: 기존 수량에 발주 수량을 누적하고 안전재고/기존 정보는 보존
                int existingId = dbItemToId.get(key);
                if (existingId <= 0 || !sd.addStockQuantity(existingId, qty)) {
                    return false;
                }
                System.out.println("기존 품목 수량 누적: " + itemName + " (STOCK_ID=" + existingId + ", +" + qty + ")");
                processed++;
            } else {
                // 미등록 품목: 신규 등록 후 실제 생성된 STOCK_ID를 매핑에 기록
                System.out.println("신규 품목 등록: " + itemName);
                if (!sd.insertStockTable(itemName, cat, qty, lc, u)) {
                    return false;
                }
                int newId = sd.findStockIdByName(itemName);
                if (newId > 0) {
                    dbItemToId.put(key, newId);
                }
                processed++;
            }
        }
        if (processed == 0) {
            return false;
        }
        System.out.println("DB 에 발주목록 저장완료");

        // 발주 완료 후 장바구니 데이터 초기화
        StockCartState.clear();
        view.stock.PopUp.clearSaved();
        return true;
    }

    // 주어진 재고 ID의 품목 정보를 수정하고 성공 여부를 반환한다
    public boolean editStock(int stockId, String itemName, String category, int quantity, int safeStock, String unit) {
        if (stockId <= 0 || itemName == null || itemName.isBlank()) {
            return false;
        }
        return sd.editStockTable(itemName.trim(), category, quantity, safeStock, unit, stockId);
    }

    public boolean isUsedInRecipe(int stockId) {
        return sd.isUsedInRecipe(stockId);
    }

    // 주어진 재고 ID에 해당하는 품목을 DB에서 삭제하고 성공 여부를 반환한다
    public boolean deleteStock(int stockId) {
        if (stockId <= 0) {
            return false;
        }
        return sd.deleteStockTable(stockId);
    }
}
