package view;

import javax.swing.*;
import java.awt.*;
import shared.StockManager;
import view.stock.order;

// [화면 5] 관리자 재고·발주 관리 — 개발자: 양현준
// 실제 화면은 view.stock 패키지(order, centerUI, POPUP)에 있다.
public class StockManageWin extends JPanel {
    public StockManageWin(StockManager sm) {
        setLayout(new BorderLayout());
        add(new order(sm), BorderLayout.CENTER);
    }
}
