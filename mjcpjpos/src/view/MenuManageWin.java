package view;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;

public class MenuManageWin extends JPanel implements ActionListener {
    private JTextArea orderArea;
    private JLabel totalPriceLabel;
    private JLabel cardPriceLabel;
    private JTextField cashInputField;
    private JTextField receivedMoneyField;
    private JComboBox<String> orderTypeCombo;
    private JButton payButton;

    private int totalAmount = 0;
    private Vector<Integer> categoryIds = new Vector<>();
    private Vector<String> categoryNames = new Vector<>();
    private Vector<Integer> menuCategoryIds = new Vector<>();
    private Vector<String> menuNames = new Vector<>();
    private Vector<Integer> menuPrices = new Vector<>();

    private Vector<String> orderNames = new Vector<>();
    private Vector<Integer> orderQtys = new Vector<>();
    private Vector<Integer> orderTotals = new Vector<>();

    public MenuManageWin() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10));

        loadDataFromDB();

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.add(createMenuSection());
        centerPanel.add(createOrderPaymentSection());
        add(centerPanel, BorderLayout.CENTER);
    }

    private void loadDataFromDB() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/mjcpos?serverTimezone=UTC", "root", "1234");
            stmt = conn.createStatement();

            rs = stmt.executeQuery("SELECT CATEGORY_ID, CATEGORY_NAME FROM CATEGORY WHERE IS_ACTIVE = TRUE ORDER BY SORT_ORDER");
            while (rs.next()) {
                categoryIds.add(rs.getInt("CATEGORY_ID"));
                categoryNames.add(rs.getString("CATEGORY_NAME"));
            }
            rs.close();

            rs = stmt.executeQuery("SELECT CATEGORY_ID, MENU_NAME, PRICE FROM MENU WHERE IS_SOLD_OUT = FALSE");
            while (rs.next()) {
                menuCategoryIds.add(rs.getInt("CATEGORY_ID"));
                menuNames.add(rs.getString("MENU_NAME"));
                menuPrices.add(rs.getInt("PRICE"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB 오류: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
            }
        }
    }

    private int getMenuPrice(String menuName) {
        for (int i = 0; i < menuNames.size(); i++) {
            if (menuNames.get(i).equals(menuName)) {
                return menuPrices.get(i);
            }
        }
        return 0;
    }

    private JPanel createMenuSection() {
        JTabbedPane categoryTabs = new JTabbedPane();
        categoryTabs.setFont(new Font("맑은 고딕", Font.PLAIN, 13));

        for (int i = 0; i < categoryIds.size(); i++) {
            categoryTabs.addTab(categoryNames.get(i), createMenuGridPanel(categoryIds.get(i)));
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(categoryTabs, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel createMenuGridPanel(int categoryId) {
        JPanel panel = new JPanel(new GridLayout(0, 3, 10, 10));

        for (int i = 0; i < menuNames.size(); i++) {
            if (menuCategoryIds.get(i) == categoryId) {
                String menuName = menuNames.get(i);
                JButton btn = new JButton(menuName);
                btn.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
                btn.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        addMenuToOrder(menuName);
                    }
                });
                panel.add(btn);
            }
        }
        return panel;
    }

    private JPanel createOrderPaymentSection() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 10));

        orderArea = new JTextArea();
        orderArea.setEditable(false);
        orderArea.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        JScrollPane orderScroll = new JScrollPane(orderArea);

        JPanel paymentPanel = new JPanel(new GridLayout(4, 1, 5, 5));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        orderTypeCombo = new JComboBox<>(new String[]{"매장", "포장"});
        totalPriceLabel = new JLabel("합계 0원");
        totalPriceLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        row1.add(orderTypeCombo);
        row1.add(totalPriceLabel);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        row2.add(new JLabel("현금 결제 금액"));
        cashInputField = new JTextField(10);
        cardPriceLabel = new JLabel("→ 카드 결제 금액 0원");
        row2.add(cashInputField);
        row2.add(cardPriceLabel);

        cashInputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updatePaymentAmounts();
            }
        });

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        row3.add(new JLabel("받은 돈"));
        receivedMoneyField = new JTextField(10);
        row3.add(receivedMoneyField);

        JPanel row4 = new JPanel(new BorderLayout());
        payButton = new JButton("결제 (카드 0원 + 현금 0원)");
        payButton.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        payButton.setBackground(new Color(128, 168, 160));
        payButton.setForeground(Color.WHITE);
        payButton.addActionListener(this);
        row4.add(payButton, BorderLayout.CENTER);

        paymentPanel.add(row1);
        paymentPanel.add(row2);
        paymentPanel.add(row3);
        paymentPanel.add(row4);

        rightPanel.add(orderScroll, BorderLayout.CENTER);
        rightPanel.add(paymentPanel, BorderLayout.SOUTH);
        return rightPanel;
    }

    private void updateOrderArea() {
        String text = "";
        for (int i = 0; i < orderNames.size(); i++) {
            text = text + orderNames.get(i) + "  x" + orderQtys.get(i) + "  " + orderTotals.get(i) + "원\n";
        }
        orderArea.setText(text);
    }

    private void addMenuToOrder(String menuName) {
        int price = getMenuPrice(menuName);
        boolean found = false;

        for (int i = 0; i < orderNames.size(); i++) {
            if (orderNames.get(i).equals(menuName)) {
                int qty = orderQtys.get(i) + 1;
                orderQtys.set(i, qty);
                orderTotals.set(i, qty * price);
                found = true;
                break;
            }
        }

        if (!found) {
            orderNames.add(menuName);
            orderQtys.add(1);
            orderTotals.add(price);
        }

        updateOrderArea();
        totalAmount += price;
        totalPriceLabel.setText("합계 " + totalAmount + "원");
        updatePaymentAmounts();
    }

    private void updatePaymentAmounts() {
        int cash = 0;
        try {
            cash = Integer.parseInt(cashInputField.getText());
        } catch (Exception ex) {
            cash = 0;
        }
        if (cash < 0) cash = 0;
        if (cash > totalAmount) cash = totalAmount;

        int card = totalAmount - cash;
        cardPriceLabel.setText("→ 카드 결제 금액 " + card + "원");
        payButton.setText("결제 (카드 " + card + "원 + 현금 " + cash + "원)");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == payButton) {
            if (totalAmount == 0) {
                JOptionPane.showMessageDialog(this, "주문할 메뉴를 먼저 선택해주세요.");
                return;
            }

            int cash = 0;
            int received = 0;
            try {
                if (!cashInputField.getText().equals("")) {
                    cash = Integer.parseInt(cashInputField.getText());
                }
                if (!receivedMoneyField.getText().equals("")) {
                    received = Integer.parseInt(receivedMoneyField.getText());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "금액은 숫자만 입력해주세요.");
                return;
            }

            if (cash > 0 && received < cash) {
                JOptionPane.showMessageDialog(this, "받은 돈이 현금 결제 금액보다 적습니다.");
                return;
            }

            int change = 0;
            if (cash > 0) change = received - cash;

            String msg = "결제가 완료되었습니다.";
            if (change > 0) msg = msg + "\n거스름돈: " + change + "원";
            JOptionPane.showMessageDialog(this, msg);

            orderNames.clear();
            orderQtys.clear();
            orderTotals.clear();
            orderArea.setText("");
            totalAmount = 0;
            cashInputField.setText("");
            receivedMoneyField.setText("");
            totalPriceLabel.setText("합계 0원");
            updatePaymentAmounts();
        }
    }
}
