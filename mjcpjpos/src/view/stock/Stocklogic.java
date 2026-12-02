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
        int count = 0, min, max;
        for (int i = 1; i <= ts.stockCount(); i++) {
            max = (ts.stockQty(i));
            min = (ts.minQty(i));

            if (max <= min) {
                count++;
            }
        }
        return count;
    }

    // 주어진 재고 번호(num)에 해당하는 재고 정보를 문자열 배열로 반환한다
    public String[] getTableRow(int num) {
        // SUPPLY_ID, SUPPLY_NAME, UNIT, STOCK_QTY, MIN_QTY, STATUS 순서대로 저장
        String[] s = new String[8];
        // DB에 입있는 SUPPLY_ID 와 대조 후 ID 열 가져오기
        if (num == ts.supplyId(num)) {
            for (int i = 0; i < s.length; i++) {
                // 0 번째에 Supply_ID 저장
                s[i] = String.valueOf(ts.supplyId(num));
                i++;
                s[i] = ts.supplyName(num);
                i++;
                s[i] = String.valueOf(ts.stockQty(num));
                i++;
                s[i] = String.valueOf(ts.minQty(num));
                i++;
                s[i] = ts.unit(num);
                i++;
                s[i] = ts.status(num);
                i++;
                s[i] = ts.Category(num);
                i++;
                s[i] = ts.updateTime(num);
            }
        }
        return s;
    }

    // 장바구니에 담긴 발주 목록을 순회하여 신규 품목은 등록, 기존 품목은 DB에 업데이트한다
    public void InsrtStockDB() {
        System.out.println("발주버튼 클릭");
        System.out.println("DB 에 발주목록 저장중");

        List<String> item_name  = StockCartState.getFood();
        List<String> category   = StockCartState.getCategory();
        List<String> unit       = StockCartState.getG();
        List<Integer> cartCount  = StockCartState.getCount();
        List<Integer> cartlCount = StockCartState.getLCount();

        if (cartCount.isEmpty()) {
            System.out.println("발주 목록이 비어 있습니다.");
            return;
        }

        // DB에 등록된 품목명 → STOCK_ID 매핑 (null/gap 안전)
        Map<String, Integer> dbItemToId = new LinkedHashMap<>();
        for (int i = 1; i <= ts.stockCount(); i++) {
            String name = ts.supplyName(i);
            if (name != null && !name.isBlank()) {
                dbItemToId.put(name, ts.supplyId(i));
            }
        }

        for (int i = 0; i < cartCount.size(); i++) {
            String itemName  = item_name.get(i);
            String cat       = category.get(i);
            String u         = unit.get(i);
            int    qty       = cartCount.get(i);
            int    lc        = cartlCount.get(i);

            if (itemName == null || itemName.isBlank()) {
                System.out.println("빈 품목명 항목 건너뜀 (index=" + i + ")");
                continue;
            }

            if (dbItemToId.containsKey(itemName)) {
                // 이미 등록된 품목: 입력한 정보로 직접 덮어쓰기
                int existingId = dbItemToId.get(itemName);
                System.out.println("기존 품목 업데이트: " + itemName + " (STOCK_ID=" + existingId + ")");
                sd.editStockTable(itemName, cat, qty, lc, u, existingId);
            } else {
                // 미등록 품목: 신규 등록 후 중복 방지를 위해 Map에 추가
                System.out.println("신규 품목 등록: " + itemName);
                sd.insertStockTable(itemName, cat, qty, lc, u);
                // 같은 발주 목록 내 중복 등록 방지
                dbItemToId.put(itemName, -1);
            }
        }
        System.out.println("DB 에 발주목록 저장완료");

        // 발주 완료 후 장바구니 데이터 초기화
        StockCartState.clear();
        view.stock.PopUp.clearSaved();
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
