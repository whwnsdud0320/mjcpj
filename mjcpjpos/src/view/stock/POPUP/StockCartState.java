package view.stock.POPUP;

import java.util.ArrayList;
import java.util.List;

public class StockCartState {
    private final static List<String> food = new ArrayList<>();
    private final static List<Integer> count = new ArrayList<>();
    private final static List<String> g = new ArrayList<>();
    private final static List<String> category = new ArrayList<>();
    private final static List<Integer> lCount = new ArrayList<>();

    // 품목명·수량·단위·카테고리·최소 수량을 장바구니 각 목록에 추가한다
    public void addItem(String itemName, int qty, String unit, String itemCategory, int lc) {
        food.add(itemName);
        count.add(qty);
        g.add(unit);
        lCount.add(lc);
        category.add(itemCategory != null ? itemCategory : "");
    }

    // 주어진 인덱스에 해당하는 항목을 모든 장바구니 목록에서 제거한다
    public void removeAt(int index) {
        food.remove(index);
        count.remove(index);
        g.remove(index);
        lCount.remove(index);
        category.remove(index);
    }

    // 장바구니에 동일한 품목명이 이미 존재하는지 확인하여 중복 여부를 반환한다
    public boolean isDuplicateFood(String itemName) {
        if (itemName == null) return false;
        String normalized = itemName.trim();
        for (String existing : food) {
            if (existing != null && existing.trim().equalsIgnoreCase(normalized)) return true;
        }
        return false;
    }

    // 장바구니에 담긴 품목명 목록을 반환한다
    public static List<String> getFood() {
        return food;
    }

    // 장바구니에 담긴 각 품목의 수량 목록을 반환한다
    public static List<Integer> getCount() {
        return count;
    }

    // 장바구니에 담긴 각 품목의 단위 목록을 반환한다
    public static List<String> getG() {
        return g;
    }

    // 장바구니에 담긴 각 품목의 카테고리 목록을 반환한다
    public static List<String> getCategory() {
        return category;
    }

    // 장바구니에 담긴 각 품목의 최소 수량 목록을 반환한다
    public static List<Integer> getLCount() {
        return lCount;
    }

    // 장바구니의 모든 품목 데이터를 초기화한다
    public static void clear() {
        food.clear();
        count.clear();
        g.clear();
        category.clear();
        lCount.clear();
    }
}
