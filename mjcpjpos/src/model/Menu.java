package model;

public class Menu {
    private int menuId, categoryId, price;
    private String menuName, seasonType;
    private boolean isSoldOut;

    public Menu(int menuId, int categoryId, String menuName, int price, String seasonType, boolean isSoldOut) {
        this.menuId = menuId;
        this.categoryId = categoryId;
        this.menuName = menuName;
        this.price = price;
        this.seasonType = seasonType;
        this.isSoldOut = isSoldOut;
    }

    public int getMenuId() { return menuId; }
    public String getMenuName() { return menuName; }
    public int getPrice() { return price; }
    public boolean isSoldOut() { return isSoldOut; }
    // [추가 12/3 조준영] 옵션 창에서 카테고리·시즌(MD 상품 여부)을 알기 위해
    public int getCategoryId() { return categoryId; }
    public String getSeasonType() { return seasonType; }
}