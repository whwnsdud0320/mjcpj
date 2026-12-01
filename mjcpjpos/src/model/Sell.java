package model;

// SELL 테이블 한 행 (결제 1건)
public class Sell {
    private int sellId;
    private String sellTime;
    private Integer staffId, custId;
    private int orderNo;
    private String orderType;
    private int totalPrice, cardAmount, cashAmount, pointAmount;
    private String payStatus, orderStatus;
    private String itemSummary = "";   // 화면 표시용: "아메리카노(ICE) x2, 카페라떼(HOT) x1"

    public Sell(int sellId, String sellTime, Integer staffId, Integer custId, int orderNo, String orderType,
                int totalPrice, int cardAmount, int cashAmount, int pointAmount, String payStatus, String orderStatus) {
        this.sellId = sellId;
        this.sellTime = sellTime;
        this.staffId = staffId;
        this.custId = custId;
        this.orderNo = orderNo;
        this.orderType = orderType;
        this.totalPrice = totalPrice;
        this.cardAmount = cardAmount;
        this.cashAmount = cashAmount;
        this.pointAmount = pointAmount;
        this.payStatus = payStatus;
        this.orderStatus = orderStatus;
    }

    public int getSellId() { return sellId; }
    public String getSellTime() { return sellTime; }
    public Integer getStaffId() { return staffId; }
    public Integer getCustId() { return custId; }
    public int getOrderNo() { return orderNo; }
    public String getOrderType() { return orderType; }
    public int getTotalPrice() { return totalPrice; }
    public int getCardAmount() { return cardAmount; }
    public int getCashAmount() { return cashAmount; }
    public int getPointAmount() { return pointAmount; }
    public String getPayStatus() { return payStatus; }
    public String getOrderStatus() { return orderStatus; }

    public String getItemSummary() { return itemSummary; }
    public void setItemSummary(String itemSummary) { this.itemSummary = itemSummary == null ? "" : itemSummary; }
}
