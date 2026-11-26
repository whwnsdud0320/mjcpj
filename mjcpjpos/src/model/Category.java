package model;

// CATEGORY 테이블 한 행 (메뉴 카테고리)
public class Category {
    private int categoryId;
    private String categoryName;
    private int sortOrder;

    public Category(int categoryId, String categoryName, int sortOrder) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.sortOrder = sortOrder;
    }

    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public int getSortOrder() { return sortOrder; }
}
