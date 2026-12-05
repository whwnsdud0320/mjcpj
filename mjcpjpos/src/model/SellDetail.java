package model;

// SELL_DETAIL 테이블 한 행 (결제 1건 안의 메뉴 1줄)
public class SellDetail {
    private int detailId, sellId, menuId, quantity, unitPrice, subTotal, shotCount;
    private String temp, cupSize;
    private String menuName = "";
    private String optionText = "";   // [추가 12/3 조준영] 사이즈·얼음·펄 등 옵션 글자 (OPTION_TEXT)   // 화면 표시용 (MENU 테이블과 조인해서 채움)

    public SellDetail(int detailId, int sellId, int menuId, int quantity, int unitPrice, int subTotal, String temp, String cupSize, int shotCount) {
        this.detailId = detailId;
        this.sellId = sellId;
        this.menuId = menuId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subTotal = subTotal;
        this.temp = temp;
        this.cupSize = cupSize;
        this.shotCount = shotCount;
    }

    public int getDetailId() { return detailId; }
    public int getSellId() { return sellId; }
    public int getMenuId() { return menuId; }
    public int getQuantity() { return quantity; }
    public int getUnitPrice() { return unitPrice; }
    public int getSubTotal() { return subTotal; }
    public String getTemp() { return temp; }
    public String getCupSize() { return cupSize; }
    public int getShotCount() { return shotCount; }

    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }

    // [추가 12/3 조준영]
    public String getOptionText() { return optionText; }
    public void setOptionText(String optionText) { this.optionText = optionText == null ? "" : optionText; }
}
