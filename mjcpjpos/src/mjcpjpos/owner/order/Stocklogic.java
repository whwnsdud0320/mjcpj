package mjcpjpos.owner.order;

import java.util.List;

import db.StockDB;
import mjcpjpos.owner.order.POPUP.StockCartState;

public class Stocklogic {
    TextSettings ts = new TextSettings();
    StockDB sd = new StockDB();
    StockCartState cartstate;

    // 최소 재고 랑 같거나 작은 수량 모두 카운트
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

    // 저장할 STOCK_ID 입력 num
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

    // 저장한 STOCK 배열 DB에 저장하는 로직
    public void InsrtStockDB() {
        System.out.println("발주버튼 클릭");
        System.out.println("DB 에 발주목록 저장중");

        // 물품 이름
        List<String> item_name = StockCartState.getFood();
        // 카테고리
        List<String> category = StockCartState.getCategory();
        // 단위
        List<String> unit = StockCartState.getG();
        // 개수
        List<Integer> cartCount = StockCartState.getCount();
        // 최저 개수
        List<Integer> cartlCount = StockCartState.getLCount();

        // 비교 를 위한 가변형에서 배열 변환
        String[] item_name_s = new String[cartCount.size()];
        String[] category_s = new String[cartCount.size()];
        String[] unit_s = new String[cartCount.size()];
        Integer[] count_i = new Integer[cartCount.size()];
        Integer[] lcount_i = new Integer[cartCount.size()];
        String[] item_name_db = new String[ts.stockCount()];
        int stock_id = 0;

        for (int i = 0; i < cartCount.size(); i++) {
            item_name_s[i] = item_name.get(i);
            category_s[i] = category.get(i);
            unit_s[i] = unit.get(i);
            count_i[i] = cartCount.get(i);
            lcount_i[i] = cartlCount.get(i);
        }
        for (int i = 0; i < ts.stockCount(); i++) {
            // DB이름 복사해오기
            item_name_db[i] = ts.supplyName(i + 1);
        }

        // 다음 순서대로 등록 필요 ID, LASTUPDATE 자동 업데이트
        // ID(다종등롣됨 고려대상 x) -> ITEM_NAME -> CATEGORY -> QUANTITY -> UNIT

        for (int i = 0; i < cartCount.size(); i++) {
            int checkIndex = -1;
            for (int j = 0; j < ts.stockCount(); j++) {
                if (item_name_db[j].equals(item_name_s[i])) {
                    stock_id = j + 1;
                    checkIndex = 1;
                }
            }

            if (checkIndex == -1) {
                System.out.println("DB에 등록된 이름이 없습니다.! 새로 등록시작");
                System.out.println("");
                sd.insertStockTable(item_name_s[i], category_s[i], count_i[i], lcount_i[i], unit_s[i]);
            } else if (checkIndex == 1) {
                System.out.println("DB에 등록된 이름 입니다.! id 를 제외한 나머지 덮어쓰기 시작");
                System.out.println("");
                // ITEM_NAME 이 같으면 이미등록되어 있음 => 입력된 값만 등록 j = STOCK_ID 과 같음
                sd.updateStockTable(item_name_s[i], category_s[i], count_i[i], lcount_i[i], unit_s[i], stock_id);
            }
        }
        System.out.println("DB 에 발주목록 저장완료");
    }

    // 수정한 값으로 STOCK 테이블 업데이트
    public boolean editStock(int stockId, String itemName, String category, int quantity, int safeStock, String unit) {
        if (stockId <= 0 || itemName == null || itemName.isBlank()) {
            return false;
        }
        return sd.editStockTable(itemName.trim(), category, quantity, safeStock, unit, stockId);
    }

    // 선택한 물품 STOCK 테이블에서 제거
    public boolean deleteStock(int stockId) {
        if (stockId <= 0) {
            return false;
        }
        return sd.deleteStockTable(stockId);
    }
}