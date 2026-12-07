package view.stock.POPUP;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.regex.Pattern;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import view.stock.Stocklogic;
import view.stock.TextSettings;

public class StockRegisterPanel extends JPanel implements ActionListener {
    private static final String AUTO_REGISTER_CMD = "AUTO_REGISTER_LOW_STOCK";
    private static final String MANUAL_REGISTER_CMD = "MANUAL_REGISTER_STOCK";

    private final TextSettings ts;
    private final Stocklogic stockl;
    private final StockCartState cartState;
    private final Runnable onCartChanged;

    private final JTextField f1 = new JTextField(15);
    private final JTextField f2 = new JTextField(15);
    private final JTextField f3 = new JTextField(15);
    private final JTextField f4 = new JTextField(15);
    private final JTextField f5 = new JTextField(15);
    private final JTextField extraPercentField = new JTextField(5);

    private final JButton registerBtn = new JButton();
    private final JButton autoRegisterBtn = new JButton();

    // 의존 객체를 주입받아 수동·자동 재고 등록 UI를 초기화하는 생성자
    public StockRegisterPanel(TextSettings ts, Stocklogic stockl, StockCartState cartState, Runnable onCartChanged) {
        this.ts = ts;
        this.stockl = stockl;
        this.cartState = cartState;
        this.onCartChanged = onCartChanged;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        registerBtn.setText(ts.t33());
        autoRegisterBtn.setText(ts.t34());

        JPanel manualRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        manualRow.add(new JLabel(ts.t19()));
        manualRow.add(f1);
        manualRow.add(new JLabel(ts.t20()));
        manualRow.add(f2);
        manualRow.add(new JLabel(ts.t21()));
        manualRow.add(f3);
        manualRow.add(new JLabel(ts.t24()));
        manualRow.add(f4);
        manualRow.add(new JLabel(ts.t25()));
        manualRow.add(f5);

        registerBtn.setActionCommand(MANUAL_REGISTER_CMD);
        registerBtn.addActionListener(this);
        manualRow.add(registerBtn);

        JPanel autoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        extraPercentField.setText("0");
        autoRegisterBtn.setActionCommand(AUTO_REGISTER_CMD);
        autoRegisterBtn.addActionListener(this);

        autoRow.add(new JLabel("최저치 추가(%):"));
        autoRow.add(extraPercentField);
        autoRow.add(new JLabel("%"));
        autoRow.add(autoRegisterBtn);

        add(manualRow);
        add(autoRow);
    }

    // 수동 입력 필드 5개를 모두 빈 문자열로 초기화하는 메서드
    public void clearInputs() {
        f1.setText("");
        f2.setText("");
        f3.setText("");
        f4.setText("");
        f5.setText("");
    }

    // 입력 필드 값을 검증하고 중복 여부를 확인한 뒤 장바구니에 재고 항목을 수동으로 추가하는 메서드
    private void registerManualStock() {
        String itemName = f1.getText();
        if (itemName == null || itemName.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "물품명을 입력하세요.");
            return;
        }

        // [A] 특수문자 검증
        if (Pattern.compile("[^가-힣a-zA-Z0-9\\s\\-]").matcher(itemName.trim()).find()) {
            JOptionPane.showMessageDialog(this, "품목명에 특수문자를 사용할 수 없습니다.");
            return;
        }

        String trimmedName = itemName.trim();
        if (trimmedName.length() > 50) {
            JOptionPane.showMessageDialog(this, "품목명은 50자 이하로 입력하세요.");
            return;
        }

        // STOCK DB에 동일 품목명이 존재하는지 확인 (결번 안전)
        for (String[] row : stockl.getAllTableRows()) {
            if (row != null && row.length >= 2 && row[1] != null
                    && row[1].trim().equalsIgnoreCase(trimmedName)) {
                JOptionPane.showMessageDialog(this, "이미 등록되어 있는 물품입니다.! 물품 자동추가로 등록해주세요.!");
                return;
            }
        }

        if (cartState.isDuplicateFood(trimmedName)) {
            JOptionPane.showMessageDialog(this, "이미 등록되어 있는 물품입니다.! 물품 자동추가로 등록해주세요.!");
            return;
        }

        int qty, lc;
        try {
            qty = Integer.parseInt(f2.getText().trim());
            lc = Integer.parseInt(f5.getText().trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "수량은 1 이상의 숫자를 입력하세요.");
                return;
            }
            // [B] 안전재고 검증
            if (lc <= 0) {
                JOptionPane.showMessageDialog(this, "안전재고는 1 이상의 숫자를 입력하세요.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "수량에는 숫자를 입력하세요.");
            return;
        }

        String unit = f3.getText() != null ? f3.getText().trim() : "";
        String itemCategory = f4.getText() != null ? f4.getText().trim() : "";
        if (unit.isEmpty() || itemCategory.isEmpty()) {
            JOptionPane.showMessageDialog(this, "단위와 카테고리를 모두 입력하세요.");
            return;
        }
        if (unit.length() > 10) {
            JOptionPane.showMessageDialog(this, "단위는 10자 이하로 입력하세요.");
            return;
        }
        if (itemCategory.length() > 20) {
            JOptionPane.showMessageDialog(this, "카테고리는 20자 이하로 입력하세요.");
            return;
        }
        cartState.addItem(trimmedName, qty, unit, itemCategory, lc);

        if (onCartChanged != null) {
            onCartChanged.run();
        }

        f1.setText("");
        f2.setText("");
        f3.setText("");
        f4.setText("");
        f5.setText("");
    }

    // 재고 테이블에서 부족 상태인 물품을 추가 비율을 적용하여 자동으로 발주 목록에 등록하는 메서드
    private void autoRegisterLowStock() {
        double extraPercent;
        try {
            extraPercent = Double.parseDouble(extraPercentField.getText().trim());
            if (extraPercent < 0) {
                JOptionPane.showMessageDialog(this, "추가 비율(%)은 0 이상으로 입력하세요.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "추가 비율(%)에 숫자를 입력하세요. (예: 20)");
            return;
        }

        double multiplier = 1.0 + (extraPercent / 100.0);
        int addedCount = 0;
        int skippedCount = 0;

        for (String[] row : stockl.getAllTableRows()) {
            if (row == null || row.length < 6) {
                continue;
            }

            String itemName = row[1] != null ? row[1].toString() : "";
            double stockQty = parseDoubleSafe(row[2]);
            double minQty = parseDoubleSafe(row[3]);
            String unit = row[4] != null ? row[4].toString() : "";
            String status = row[5] != null ? row[5].toString() : "";
            String itemCategory = (row.length >= 7 && row[6] != null) ? row[6].toString() : "";

            if ("부족".equals(status) && !itemName.isEmpty()) {
                if (cartState.isDuplicateFood(itemName)) {
                    skippedCount++;
                    continue;
                }

                int orderQty = (int) Math.ceil(minQty * multiplier);
                if (orderQty <= 0 && stockQty <= minQty) {
                    orderQty = 1;
                }

                // 기존 품목의 안전재고(SAFE_STOCK) 기준은 유지한다
                int lCount = (int) Math.round(minQty);
                if (lCount <= 0 && stockQty <= minQty) {
                    lCount = 1;
                }

                cartState.addItem(itemName, orderQty, unit, itemCategory, lCount);
                addedCount++;
            }
        }

        if (onCartChanged != null) {
            onCartChanged.run();
        }

        if (addedCount > 0) {
            JOptionPane.showMessageDialog(this, "부족 물품 " + addedCount + "개가 물품삭제 탭 목록에 추가되었습니다.");
        } else {
            JOptionPane.showMessageDialog(this, "부족한 물품이 없거나 발주 목록에 들어가있습니다.");
        }
    }

    // 객체 값을 double로 안전하게 변환하며 변환 실패 시 0.0을 반환하는 메서드
    private double parseDoubleSafe(Object val) {
        if (val == null) return 0.0;
        if (val instanceof Number) return ((Number) val).doubleValue();
        try {
            return Double.parseDouble(val.toString().replaceAll("[^0-9.-]", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // 버튼 클릭 이벤트를 처리하여 수동 등록 또는 자동 부족 재고 등록을 실행하는 메서드
    @Override
    public void actionPerformed(ActionEvent ae) {
        String cmd = ae.getActionCommand();
        if (MANUAL_REGISTER_CMD.equals(cmd)) {
            registerManualStock();
        } else if (AUTO_REGISTER_CMD.equals(cmd)) {
            autoRegisterLowStock();
        }
    }
}
