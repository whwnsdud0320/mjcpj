package view;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;

public class MenuManageWin extends JPanel implements ActionListener {
    //UI 컴포넌트 선언
    private JTextArea orderArea;
    private JLabel totalPriceLabel;
    private JLabel cardPriceLabel;
    private JTextField cashInputField;
    private JTextField receivedMoneyField;
    private JComboBox<String> orderTypeCombo;
    private JButton payButton;

    //데이터 관리 변수 및 벡터
    private int totalAmount = 0;
    private Vector<Integer> categoryIds = new Vector<>();
    private Vector<String> categoryNames = new Vector<>();
    private Vector<Integer> menuCategoryIds = new Vector<>();
    private Vector<String> menuNames = new Vector<>();
    private Vector<Integer> menuPrices = new Vector<>();

    //현재 장바구니(주문 내역) 벡터
    private Vector<String> orderNames = new Vector<>();
    private Vector<Integer> orderQtys = new Vector<>();
    private Vector<Integer> orderTotals = new Vector<>();

    public MenuManageWin() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10));

        //데이터베이스에서 카테고리 및 메뉴 정보 로드
        loadDataFromDB();

        //중앙 패널 구성: 좌측(메뉴 영역)과 우측(주문 및 결제 영역)을 1행 2열로 배치
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.add(createMenuSection());
        centerPanel.add(createOrderPaymentSection());
        add(centerPanel, BorderLayout.CENTER);
    }

    //데이터베이스로부터 카테고리 및 메뉴 데이터를 불러오는 메서드
    private void loadDataFromDB() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/mjcpos?serverTimezone=UTC", "root", "1234");
            stmt = conn.createStatement();
            
            //활성화된 카테고리 목록 조회
            rs = stmt.executeQuery("SELECT CATEGORY_ID, CATEGORY_NAME FROM CATEGORY WHERE IS_ACTIVE = TRUE ORDER BY SORT_ORDER");
            while (rs.next()) {
                categoryIds.add(rs.getInt("CATEGORY_ID"));
                categoryNames.add(rs.getString("CATEGORY_NAME"));
            }
            rs.close();

            //품절되지 않은 메뉴 목록 조회
            rs = stmt.executeQuery("SELECT CATEGORY_ID, MENU_NAME, PRICE FROM MENU WHERE IS_SOLD_OUT = FALSE");
            while (rs.next()) {
                menuCategoryIds.add(rs.getInt("CATEGORY_ID"));
                menuNames.add(rs.getString("MENU_NAME"));
                menuPrices.add(rs.getInt("PRICE"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB 오류: " + e.getMessage());
        } finally {
            //사용한 데이터베이스 자원 해제
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
            }
        }
    }

    //메뉴 이름을 기반으로 해당 메뉴의 가격을 찾아 반환하는 메서드
    private int getMenuPrice(String menuName) {
        for (int i = 0; i < menuNames.size(); i++) {
            if (menuNames.get(i).equals(menuName)) {
                return menuPrices.get(i);
            }
        }
        return 0;
    }

    //좌측 메뉴 탭 영역을 생성하는 메서드
    private JPanel createMenuSection() {
        JTabbedPane categoryTabs = new JTabbedPane();
        categoryTabs.setFont(new Font("맑은 고딕", Font.PLAIN, 13));

        //카테고리별로 탭 생성 및 메뉴 버튼 그리드 추가
        for (int i = 0; i < categoryIds.size(); i++) {
            categoryTabs.addTab(categoryNames.get(i), createMenuGridPanel(categoryIds.get(i)));
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(categoryTabs, BorderLayout.NORTH);
        return wrapper;
    }

    //특정 카테고리 ID에 속하는 메뉴 버튼들을 그리드 형태로 배치하는 패널 생성 메서드
    private JPanel createMenuGridPanel(int categoryId) {
        JPanel panel = new JPanel(new GridLayout(0, 3, 10, 10));

        for (int i = 0; i < menuNames.size(); i++) {
            if (menuCategoryIds.get(i) == categoryId) {
                String menuName = menuNames.get(i);
                JButton btn = new JButton(menuName);
                btn.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
                //메뉴 버튼 클릭 시 장바구니에 추가하는 이벤트 리스너 등록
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

    //우측 주문 내역 및 결제 영역을 생성하는 메서드
    private JPanel createOrderPaymentSection() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 10));

        //주문 내역을 보여주는 텍스트 영역
        orderArea = new JTextArea();
        orderArea.setEditable(false);
        orderArea.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        JScrollPane orderScroll = new JScrollPane(orderArea);

        //결제 정보 및 입력 컴포넌트들을 담을 패널
        JPanel paymentPanel = new JPanel(new GridLayout(4, 1, 5, 5));

        //주문 타입(매장/포장) 및 총 합계 금액 표시
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        orderTypeCombo = new JComboBox<>(new String[]{"매장", "포장"});
        totalPriceLabel = new JLabel("합계 0원");
        totalPriceLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        row1.add(orderTypeCombo);
        row1.add(totalPriceLabel);

        //현금 결제 금액 입력 및 카드 결제 금액 자동 계산 표시
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        row2.add(new JLabel("현금 결제 금액"));
        cashInputField = new JTextField(10);
        cardPriceLabel = new JLabel("→ 카드 결제 금액 0원");
        row2.add(cashInputField);
        row2.add(cardPriceLabel);

        //현금 입력 필드 키 입력 시 결제 금액 분할 자동 업데이트
        cashInputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updatePaymentAmounts();
            }
        });

        //받은 돈 입력 필드
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        row3.add(new JLabel("받은 돈"));
        receivedMoneyField = new JTextField(10);
        row3.add(receivedMoneyField);

        //결제 실행 버튼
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

    //주문 내역 텍스트 영역의 내용을 갱신하는 메서드
    private void updateOrderArea() {
        String text = "";
        for (int i = 0; i < orderNames.size(); i++) {
            text = text + orderNames.get(i) + "  x" + orderQtys.get(i) + "  " + orderTotals.get(i) + "원\n";
        }
        orderArea.setText(text);
    }

    //메뉴 버튼 클릭 시 주문 목록에 추가하거나 수량을 증가시키는 메서드
    private void addMenuToOrder(String menuName) {
        int price = getMenuPrice(menuName);
        boolean found = false;

        //이미 주문 목록에 있는 메뉴라면 수량과 총가격 증가
        for (int i = 0; i < orderNames.size(); i++) {
            if (orderNames.get(i).equals(menuName)) {
                int qty = orderQtys.get(i) + 1;
                orderQtys.set(i, qty);
                orderTotals.set(i, qty * price);
                found = true;
                break;
            }
        }

        //목록에 없는 메뉴라면 새로 추가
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

    //현금 입력에 따라 카드 결제 금액을 자동 계산하고 버튼 텍스트를 갱신하는 메서드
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

    //버튼 클릭 이벤트 처리 메서드 (결제 버튼 동작)
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == payButton) {
            //주문 항목 존재 여부 확인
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

            //받은 돈이 현금 결제 금액보다 적은지 확인
            if (cash > 0 && received < cash) {
                JOptionPane.showMessageDialog(this, "받은 돈이 현금 결제 금액보다 적습니다.");
                return;
            }

            //거스름돈 계산
            int change = 0;
            if (cash > 0) change = received - cash;

            //결제 완료 메시지 출력
            String msg = "결제가 완료되었습니다.";
            if (change > 0) msg = msg + "\n거스름돈: " + change + "원";
            JOptionPane.showMessageDialog(this, msg);

            //결제 완료 후 화면 및 데이터 초기화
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
