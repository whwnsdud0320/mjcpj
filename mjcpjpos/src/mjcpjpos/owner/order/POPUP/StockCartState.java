package mjcpjpos.owner.order.POPUP;

import java.util.ArrayList;
import java.util.List;

public class StockCartState {
    private final static List<String> food = new ArrayList<>();
    private final static List<Integer> count = new ArrayList<>();
    private final static List<String> g = new ArrayList<>();
    private final static List<String> category = new ArrayList<>();
    private final static List<Integer> lCount = new ArrayList<>();

    public void addItem(String itemName, int qty, String unit, String itemCategory, int lc) {
        food.add(itemName);
        count.add(qty);
        g.add(unit);
        lCount.add(lc);
        category.add(itemCategory != null ? itemCategory : "");
    }

    public void removeAt(int index) {
        food.remove(index);
        count.remove(index);
        g.remove(index);
        lCount.remove(index);
        category.remove(index);
    }

    public boolean isDuplicateFood(String itemName) {
        if (itemName == null) {
            return false;
        }
        return food.contains(itemName);
    }

    public static List<String> getFood() {
        return food;
    }

    public static List<Integer> getCount() {
        return count;
    }

    public static List<String> getG() {
        return g;
    }

    public static List<String> getCategory() {
        return category;
    }
    
    public static List<Integer> getLCount() {
        return lCount;
    }
}
