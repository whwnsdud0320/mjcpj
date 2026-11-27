package mjcpjpos.owner.menu;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;


public class manu extends JPanel implements ActionListener {
    // 주문 목록 테이블 및 화면 전환(안내 문구 <-> 주문 표) 관련 컴포넌트
    private DefaultTableModel orderTableModel;
    private JTable orderTable;
    private CardLayout tableCardLayout;
    private JPanel tableCardPanel;

    // 금액 표시, 입력 필드, 콤보박스, 결제 버튼 컴포넌트
    private JLabel totalPriceLabel, cardPriceLabel, clockLabel;
    private JTextField cashInputField, receivedMoneyField;
    private JComboBox<String> orderTypeCombo;
    private JButton payButton;

    // 총 주문 금액 및 메뉴별 가격 저장용 Map
    private int totalAmount = 0;
    private Map<String, Integer> menuPriceMap = new HashMap<>();

    // 생성자: JPanel로서 화면 구성 초기화
    public manu() {

        setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10)); // 전체 패널 레이아웃 설정
        setBorder(new EmptyBorder(10, 15, 10, 15));

        initMenuData(); // 메뉴 가격 데이터 초기화

        // 중앙 영역을 좌(메뉴 선택) / 우(주문 및 결제) 1행 2열로 분할
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.setBorder(new EmptyBorder(5, 0, 5, 0));

        centerPanel.add(createMenuSection());         // 왼쪽: 카테고리별 메뉴 버튼 패널
        centerPanel.add(createOrderPaymentSection()); // 오른쪽: 주문 내역 및 결제 패널

        add(centerPanel, BorderLayout.CENTER);

    }

    // 메뉴 이름과 가격 정보를 Map에 등록
    private void initMenuData() {
        menuPriceMap.put("아메리카노", 3500);
        menuPriceMap.put("에스프레소", 3000);
        menuPriceMap.put("콜드브루", 4000);
        menuPriceMap.put("카페라떼", 4500);
        menuPriceMap.put("바닐라라떼", 4800);
        menuPriceMap.put("카푸치노", 4500);
        menuPriceMap.put("레몬에이드", 5000);
        menuPriceMap.put("자몽에이드", 5200);
        menuPriceMap.put("청포도에이드", 5200);
        menuPriceMap.put("치즈케이크", 6000);
        menuPriceMap.put("티라미수", 6500);
        menuPriceMap.put("초코브라우니", 5500);
    }

    // 왼쪽 메뉴 선택 영역 (JTabbedPane으로 카테고리 구분)
    private JPanel createMenuSection() {
        JTabbedPane categoryTabs = new JTabbedPane();
        categoryTabs.setFont(new Font("맑은 고딕", Font.PLAIN, 13));

        // 각 카테고리 탭에 메뉴 버튼 그리드 패널 추가
        categoryTabs.addTab("커피", createMenuGridPanel(new String[]{"아메리카노", "에스프레소", "콜드브루"}));
        categoryTabs.addTab("라떼", createMenuGridPanel(new String[]{"카페라떼", "바닐라라떼", "카푸치노"}));
        categoryTabs.addTab("에이드", createMenuGridPanel(new String[]{"레몬에이드", "자몽에이드", "청포도에이드"}));
        categoryTabs.addTab("디저트", createMenuGridPanel(new String[]{"치즈케이크", "티라미수", "초코브라우니"}));
        categoryTabs.setSelectedIndex(1); // 기본 선택 탭을 '라떼'로 설정

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(categoryTabs, BorderLayout.NORTH);
        return wrapper;
    }

    // 카테고리 내부 메뉴 버튼들을 3열 격자(GridLayout)로 배치하는 메소드
    private JPanel createMenuGridPanel(String[] menus) {
        JPanel panel = new JPanel(new GridLayout(0, 3, 10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (String menuName : menus) {
            JButton btn = new JButton(menuName);
            btn.setPreferredSize(new Dimension(120, 60));
            btn.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
            // 버튼 클릭 시 해당 메뉴를 오른쪽 주문 내역에 추가
            btn.addActionListener(e -> addMenuToOrder(menuName));
            panel.add(btn);
        }
        return panel;
    }

    // 오른쪽 주문 내역 테이블 및 결제 입력 영역 구성
    private JPanel createOrderPaymentSection() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 10));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // 1. 주문 내역 테이블(JTable) 생성
        String[] orderCols = {"메뉴", "수량", "금액"};
        orderTableModel = new DefaultTableModel(orderCols, 0);
        orderTable = new JTable(orderTableModel);
        orderTable.setRowHeight(26);
        JScrollPane orderScroll = new JScrollPane(orderTable);

        // 2. 장바구니가 비었을 때 보여줄 안내 문구 패널 생성
        JPanel emptyGuidePanel = new JPanel(new BorderLayout());
        emptyGuidePanel.setBackground(Color.WHITE);
        emptyGuidePanel.setBorder(new LineBorder(Color.LIGHT_GRAY));

        JTable dummyHeaderTable = new JTable(new DefaultTableModel(orderCols, 0));
        emptyGuidePanel.add(dummyHeaderTable.getTableHeader(), BorderLayout.NORTH);

        JLabel guideLabel = new JLabel("  왼쪽 메뉴를 눌러 담기");
        guideLabel.setForeground(Color.GRAY);
        guideLabel.setVerticalAlignment(SwingConstants.TOP);
        guideLabel.setBorder(new EmptyBorder(8, 5, 5, 5));
        emptyGuidePanel.add(guideLabel, BorderLayout.CENTER);

        // 3. CardLayout으로 빈 화면("EMPTY")과 주문 표("LIST")를 전환할 수 있게 묶음
        tableCardLayout = new CardLayout();
        tableCardPanel = new JPanel(tableCardLayout);
        tableCardPanel.add(emptyGuidePanel, "EMPTY");
        tableCardPanel.add(orderScroll, "LIST");
        tableCardLayout.show(tableCardPanel, "EMPTY"); // 초기에는 빈 화면 표시

        // 4. 하단 결제 옵션 및 버튼 영역 (BoxLayout으로 세로 배치)
        JPanel paymentPanel = new JPanel();
        paymentPanel.setLayout(new BoxLayout(paymentPanel, BoxLayout.Y_AXIS));

        // 첫 번째 줄: 매장/포장 콤보박스 & 총 합계 금액
        JPanel row1 = new JPanel(new BorderLayout());
        orderTypeCombo = new JComboBox<>(new String[]{"매장", "포장"});
        orderTypeCombo.setPreferredSize(new Dimension(80, 32));
        totalPriceLabel = new JLabel("합계 0원");
        totalPriceLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        row1.add(orderTypeCombo, BorderLayout.WEST);
        row1.add(totalPriceLabel, BorderLayout.EAST);

        // 두 번째 줄: 현금 결제 금액 입력칸 & 자동 계산된 카드 결제 금액
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        row2.add(new JLabel("현금 결제 금액"));
        cashInputField = new JTextField(10);
        cardPriceLabel = new JLabel("→ 카드 결제 금액 0원");
        row2.add(cashInputField);
        row2.add(cardPriceLabel);

        // 현금 입력 시 키보드에서 손을 뗄 때마다 카드 결제 금액 자동 계산
        cashInputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updatePaymentAmounts();
            }
        });

        // 세 번째 줄: 손님에게 받은 돈 입력칸
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        row3.add(new JLabel("받은 돈"));
        receivedMoneyField = new JTextField(10);
        row3.add(receivedMoneyField);

        // 네 번째 줄: 최종 결제 실행 버튼
        payButton = new JButton("결제 (카드 0원 + 현금 0원)");
        payButton.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        payButton.setBackground(new Color(128, 168, 160));
        payButton.setForeground(Color.WHITE);
        payButton.setOpaque(true);
        payButton.setBorderPainted(false);
        payButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        payButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        payButton.addActionListener(this);

        paymentPanel.add(row1);
        paymentPanel.add(Box.createVerticalStrut(8));
        paymentPanel.add(row2);
        paymentPanel.add(row3);
        paymentPanel.add(Box.createVerticalStrut(10));
        paymentPanel.add(payButton);

        rightPanel.add(tableCardPanel, BorderLayout.CENTER);
        rightPanel.add(paymentPanel, BorderLayout.SOUTH);

        return rightPanel;
    }

    // 최하단 상태바 (현재 날짜 및 시간만 표시)
    private JPanel createBottomStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                new EmptyBorder(6, 15, 6, 15)
        ));
        clockLabel = new JLabel();
        statusBar.add(clockLabel, BorderLayout.EAST);
        return statusBar;
    }

    // 메뉴 클릭 시 주문 테이블에 항목 추가 또는 수량 증가
    private void addMenuToOrder(String menuName) {
        int price = menuPriceMap.getOrDefault(menuName, 0);
        boolean found = false;

        // 이미 주문 목록에 있는 메뉴인지 확인 후 수량/금액 누적
        for (int i = 0; i < orderTableModel.getRowCount(); i++) {
            if (orderTableModel.getValueAt(i, 0).equals(menuName)) {
                int qty = (int) orderTableModel.getValueAt(i, 1) + 1;
                orderTableModel.setValueAt(qty, i, 1);
                orderTableModel.setValueAt(qty * price, i, 2);
                found = true;
                break;
            }
        }

        // 새로 추가되는 메뉴라면 새 행 삽입
        if (!found) {
            orderTableModel.addRow(new Object[]{menuName, 1, price});
        }

        // 메뉴가 담겼으므로 화면을 주문 테이블("LIST")로 전환
        tableCardLayout.show(tableCardPanel, "LIST");
        totalAmount += price;
        totalPriceLabel.setText("합계 " + totalAmount + "원");
        updatePaymentAmounts();
    }

    // 현금 입력값에 따라 카드 결제 금액과 결제 버튼 텍스트를 실시간 갱신
    private void updatePaymentAmounts() {
        int cash = 0;
        try {
            String text = cashInputField.getText().trim();
            if (!text.isEmpty()) {
                cash = Integer.parseInt(text);
            }
        } catch (NumberFormatException ex) {
            cash = 0;
        }

        if (cash > totalAmount) cash = totalAmount;
        int card = totalAmount - cash;

        cardPriceLabel.setText("→ 카드 결제 금액 " + card + "원");
        payButton.setText("결제 (카드 " + card + "원 + 현금 " + cash + "원)");
    }

    // 결제 버튼 클릭 이벤트 처리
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
                if (!cashInputField.getText().trim().isEmpty()) {
                    cash = Integer.parseInt(cashInputField.getText().trim());
                }
                if (!receivedMoneyField.getText().trim().isEmpty()) {
                    received = Integer.parseInt(receivedMoneyField.getText().trim());
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "금액은 숫자만 입력해주세요.");
                return;
            }

            // 현금 결제 시 받은 돈 부족 여부 체크
            if (cash > 0 && received < cash) {
                JOptionPane.showMessageDialog(this, "받은 돈이 현금 결제 금액보다 적습니다.");
                return;
            }

            // 거스름돈 계산 및 결제 완료 메시지 출력
            int change = (cash > 0) ? (received - cash) : 0;
            String msg = "결제가 완료되었습니다.";
            if (change > 0) {
                msg += "\n거스름돈: " + change + "원";
            }
            JOptionPane.showMessageDialog(this, msg);

            // 결제 완료 후 주문 내역 및 금액 입력칸 초기화
            orderTableModel.setRowCount(0);
            tableCardLayout.show(tableCardPanel, "EMPTY");
            totalAmount = 0;
            cashInputField.setText("");
            receivedMoneyField.setText("");
            totalPriceLabel.setText("합계 0원");
            updatePaymentAmounts();
        }
    }
    }
