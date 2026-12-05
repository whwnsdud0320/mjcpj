package view;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

import shared.*;
import db.*;
import model.*;
import model.Menu;
import exception.MinusException;
import exception.OutOfStockException;
import thread.OrderReceiver;
import thread.PosClock;

// ============================================================
// [화면 3] 카운터 직원 POS  — 개발자: 조준영
//
//  배치 : JFrame(BorderLayout)
//         NORTH  : JToolBar (새로고침 · 출근 · 퇴근 · 오늘 기록 삭제)
//         CENTER : 위 = 주문 대기 목록(BorderLayout, JTable + 제조 버튼 GridLayout)
//                  아래 = JSplitPane( 왼쪽 카테고리 탭 메뉴판 | 오른쪽 결제 패널(GridLayout) )
//         SOUTH  : 상태 줄 (FlowLayout, 근무자 · 현재 시각)
//         메뉴바 : 파일 (새로고침, 로그아웃, 종료)
//
//  이벤트 : ActionEvent(버튼·메뉴), KeyEvent(금액 입력), ListSelectionEvent(주문 선택),
//           WindowEvent(창 닫기)
//  스레드 : OrderReceiver(주문 수신, wait·notifyAll), PosClock(시계, Runnable)
//  DB     : SELL·SELL_DETAIL 조회·삽입·수정, ATTENDANCE 삽입·수정·삭제,
//           STAFF·CATEGORY·MENU·RECIPE 조회, STOCK 수정, CUSTOMER 수정, STAMP_LOG 조회·삽입
//
//  [추가 12/3 조준영 · 보너스 기능]
//   ① 주문 대기 시간 경고 : '경과' 열 + 5분 넘으면 노란색, 10분 넘으면 빨간색 (PosClock이 1초마다 갱신)
//   ② 대기·제조 중 건수 표시 : 도구 막대 오른쪽에 "대기 n건 · 제조 중 n건"
//   ③ 영수증 : 결제 후 자동 표시, [영수증 재출력], 텍스트 파일 저장 (ReceiptDialog)
//   ④ 마감 정산 : 오늘 매출·결제 수단별 합계·메뉴 TOP5·시재 차액 계산 (DailyCloseDialog)
//   ⑤ 장바구니 편집 : 고른 줄 [+1] [-1] [선택 삭제]
//   ⑥ 단축키 : F1 제조 시작, F2 제조 완료, F5 새로고침, F7 영수증, F9 결제, F12 마감 정산, Esc 주문 비우기
//   ⑦ [새로고침] 때 메뉴판도 다시 읽기 → 관리자가 바꾼 품절·가격이 바로 반영
// ============================================================
public class StaffPosWin extends JFrame implements ActionListener {

    // ---- 공유 자원 (MakeWindow → LoginWin → 여기로 전달) ----
    private OrderBuffer orderBuffer;
    private OrderNumber orderNumber;
    private StockManager stockManager;
    private StampManager stampManager;
    private CallBoard callBoard;
    private Staff staff;   // 로그인한 직원

    // ---- DB 처리 객체 ----
    private SellDB sellDB = new SellDB();
    private AttendanceDB attendanceDB = new AttendanceDB();
    private MenuDB menuDB = new MenuDB();

    // ---- 스레드 ----
    private OrderReceiver receiver;
    private Thread clockThread;

    // ---- 주문 대기 목록 ----
    private DefaultTableModel queueModel;
    private JTable queueTable;
    private List<Sell> queueOrders = new ArrayList<>();   // 표의 각 행에 해당하는 결제 정보
    private JLabel lblAlert;

    // ---- 카운터 주문 (장바구니) ----
    private List<CartItem> cart = new ArrayList<>();
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JTextArea txtDetail;
    private JRadioButton rbDineIn, rbTakeout;
    private JLabel lblTotal, lblCard, lblChange;
    private JTextField txtCash, txtReceived;

    // ---- 상태 줄 ----
    private JLabel lblClock;

    // ---- 버튼 이름 (ActionCommand) ----
    private static final String CMD_REFRESH = "새로고침";
    private static final String CMD_IN = "출근";
    private static final String CMD_OUT = "퇴근";
    private static final String CMD_DEL_ATT = "오늘 출퇴근 기록 삭제";
    private static final String CMD_START = "제조 시작";
    private static final String CMD_DONE = "제조 완료";
    private static final String CMD_PAY = "결제";
    private static final String CMD_CHANGE = "결제 변경";
    private static final String CMD_CANCEL = "결제 취소";
    private static final String CMD_CLEAR = "주문 비우기";
    private static final String CMD_ALL_CASH = "전액 현금";
    private static final String CMD_ALL_CARD = "전액 카드";
    private static final String CMD_LOGOUT = "로그아웃";
    private static final String CMD_EXIT = "종료";
    // [추가 12/3 조준영 · 보너스]
    private static final String CMD_RECEIPT = "영수증 재출력";
    private static final String CMD_CLOSE = "마감 정산";
    private static final String CMD_CART_PLUS = "+1";
    private static final String CMD_CART_MINUS = "-1";
    private static final String CMD_CART_DEL = "선택 삭제";

    // [추가 12/3 조준영 · 보너스] 주문 대기 경고 기준 (분)
    private static final int WARN_MIN = 5;     // 노란색
    private static final int LATE_MIN = 10;    // 빨간색
    private static final int COL_ELAPSED = 6;  // '경과' 열 번호
    private JLabel lblCount;                   // 대기·제조 중 건수
    private JSplitPane split;                  // 새로고침 때 메뉴판을 바꿔 끼우기 위해 필드로

    // 장바구니 한 줄
    private static class CartItem {
        Menu menu;
        int qty, unitPrice, shotCount;
        String temp, cupSize;
        String optionText = "";   // [추가 12/3 조준영] 사이즈·얼음·펄 등 옵션 글자

        CartItem(Menu menu, int qty, String temp, String cupSize, int shotCount, int unitPrice) {
            this.menu = menu; this.qty = qty; this.temp = temp;
            this.cupSize = cupSize; this.shotCount = shotCount; this.unitPrice = unitPrice;
        }

        // [추가 12/3 조준영] 장바구니·주문 요약에 보일 이름 : 아메리카노(ICE · 라지, 샷+1)
        String label() {
            String t = "NONE".equals(temp) ? "" : temp;
            String o = optionText.isEmpty() ? t : (t.isEmpty() ? optionText : t + " · " + optionText);
            return o.isEmpty() ? menu.getMenuName() : menu.getMenuName() + "(" + o + ")";
        }
        int subTotal() { return unitPrice * qty; }
    }

    public StaffPosWin(OrderBuffer ob, OrderNumber on, StockManager sm, StampManager stm,
                       CallBoard cb, Staff staff) {
        this.orderBuffer = ob;
        this.orderNumber = on;
        this.stockManager = sm;
        this.stampManager = stm;
        this.callBoard = cb;
        this.staff = staff;

        setTitle("스마트 카페 - 카운터 직원 POS (" + staff.getName() + "님)");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(createMenuBar());
        add(createToolBar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        center.add(createQueuePanel(), BorderLayout.NORTH);
        split = new JSplitPane(   // [수정 12/3 조준영] 지역 변수 → 필드 (새로고침 때 메뉴판 교체)
                JSplitPane.HORIZONTAL_SPLIT, createMenuBoard(), createPayPanel());
        split.setDividerLocation(560);
        center.add(split, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        add(createStatusBar(), BorderLayout.SOUTH);

        // 창 닫기(X) = 로그아웃과 같은 처리 (WindowEvent)
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });

        // 오늘의 대기·제조 중 주문 불러오기 (프로그램을 다시 켜도 유지)
        reloadOrders();

        // 스레드 시작
        receiver = new OrderReceiver(orderBuffer, this);
        receiver.start();
        // [수정 12/3 조준영 · 보너스] 시계가 1초마다 주문 경과 시간도 갱신
        clockThread = new Thread(new PosClock(lblClock, this::updateElapsed));
        clockThread.start();
    }

    // ============================================================
    // 화면 만들기
    // ============================================================

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu mFile = new JMenu("파일");
        String[] items = { CMD_REFRESH, CMD_LOGOUT, CMD_EXIT };
        for (String s : items) {
            if (s.equals(CMD_EXIT)) mFile.addSeparator();
            JMenuItem mi = new JMenuItem(s);
            mi.addActionListener(this);
            if (s.equals(CMD_REFRESH)) mi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));   // [추가 12/3 조준영]
            mFile.add(mi);
        }
        bar.add(mFile);

        // [추가 12/3 조준영 · 보너스] 주문 메뉴 + 단축키 (KeyStroke)
        JMenu mOrder = new JMenu("주문");
        addMenuItem(mOrder, CMD_START, KeyEvent.VK_F1);
        addMenuItem(mOrder, CMD_DONE, KeyEvent.VK_F2);
        mOrder.addSeparator();
        addMenuItem(mOrder, CMD_PAY, KeyEvent.VK_F9);
        addMenuItem(mOrder, CMD_CLEAR, KeyEvent.VK_ESCAPE);
        addMenuItem(mOrder, CMD_RECEIPT, KeyEvent.VK_F7);
        bar.add(mOrder);

        JMenu mClose = new JMenu("마감");
        addMenuItem(mClose, CMD_CLOSE, KeyEvent.VK_F12);
        bar.add(mClose);
        return bar;
    }

    // [추가 12/3 조준영 · 보너스] 메뉴 항목 + 단축키 한 번에 만들기
    private void addMenuItem(JMenu menu, String cmd, int key) {
        JMenuItem mi = new JMenuItem(cmd);
        mi.setAccelerator(KeyStroke.getKeyStroke(key, 0));
        mi.addActionListener(this);
        menu.add(mi);
    }

    private JToolBar createToolBar() {
        JToolBar tb = new JToolBar();
        tb.setFloatable(false);
        // [수정 12/3 조준영 · 보너스] 영수증 재출력 · 마감 정산 버튼 추가
        String[] names = { CMD_REFRESH, CMD_IN, CMD_OUT, CMD_DEL_ATT, CMD_RECEIPT, CMD_CLOSE };
        for (String s : names) {
            JButton b = new JButton(s);
            b.addActionListener(this);
            tb.add(b);
            tb.addSeparator();
        }
        lblAlert = new JLabel(" ");
        lblAlert.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblAlert.setForeground(new Color(200, 30, 30));
        tb.add(Box.createHorizontalStrut(20));
        tb.add(lblAlert);

        // [추가 12/3 조준영 · 보너스] 오른쪽 끝에 대기·제조 중 건수
        tb.add(Box.createHorizontalGlue());
        lblCount = new JLabel("대기 0건 · 제조 중 0건  ");
        lblCount.setFont(new Font("SansSerif", Font.BOLD, 14));
        tb.add(lblCount);
        return tb;
    }

    // 주문 대기 목록 (BorderLayout: 가운데 표, 오른쪽 제조 버튼)
    private JPanel createQueuePanel() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setBorder(BorderFactory.createTitledBorder("주문 대기 목록"));
        p.setPreferredSize(new Dimension(100, 230));

        // [수정 12/3 조준영 · 보너스] '경과' 열 추가 (주문 후 몇 분 지났는지)
        String[] cols = { "주문번호", "주문 시각", "매장/포장", "주문 내역", "금액", "제조 상태", "경과" };
        queueModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        queueTable = new JTable(queueModel);
        queueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        queueTable.setRowHeight(24);
        queueTable.getColumnModel().getColumn(3).setPreferredWidth(380);
        queueTable.setDefaultRenderer(Object.class, new WaitTimeRenderer());   // [추가 12/3 조준영 · 보너스]

        // 주문을 고르면 오른쪽 상세 칸에 메뉴별 옵션 표시 (ListSelectionEvent)
        queueTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) showSelectedDetail();
            }
        });
        p.add(new JScrollPane(queueTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(2, 1, 0, 8));
        btns.setPreferredSize(new Dimension(160, 100));
        JButton bStart = new JButton(CMD_START);
        JButton bDone = new JButton(CMD_DONE);
        bStart.addActionListener(this);
        bDone.addActionListener(this);
        btns.add(bStart);
        btns.add(bDone);
        p.add(btns, BorderLayout.EAST);
        return p;
    }

    // 왼쪽: 카테고리 탭별 메뉴 버튼 (FlowLayout 안의 GridLayout)
    private JComponent createMenuBoard() {
        JTabbedPane tabs = new JTabbedPane();
        List<Category> categories = menuDB.getCategoryList();
        for (Category c : categories) {
            JPanel grid = new JPanel(new GridLayout(0, 3, 8, 8));
            for (Menu m : menuDB.getMenuList(c.getCategoryId())) {
                JButton b = new JButton("<html><center>" + m.getMenuName() + "<br>"
                        + won(m.getPrice()) + (m.isSoldOut() ? "<br>(품절)" : "") + "</center></html>");
                b.setPreferredSize(new Dimension(160, 70));
                b.setEnabled(!m.isSoldOut());
                b.addActionListener(e -> addToCart(m, c.getCategoryName()));   // [수정 12/3 조준영] 카테고리별 옵션
                grid.add(b);
            }
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
            wrap.add(grid);
            tabs.addTab(c.getCategoryName(), new JScrollPane(wrap));
        }
        if (categories.isEmpty()) {
            tabs.addTab("메뉴", new JLabel("메뉴를 불러오지 못했습니다. DB 연결을 확인하세요.", SwingConstants.CENTER));
        }
        return tabs;
    }

    // 오른쪽: 결제 패널 (GridLayout 2행: 위 = 주문 목록 | 주문 상세, 아래 = 결제 입력)
    private JPanel createPayPanel() {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 8));
        p.setBorder(BorderFactory.createTitledBorder("카운터 주문 · 결제"));

        // 위: 주문 목록(장바구니) + 주문 상세
        JPanel top = new JPanel(new GridLayout(1, 2, 8, 0));
        cartModel = new DefaultTableModel(new String[] { "메뉴", "수량", "금액" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // [수정 12/3 조준영 · 보너스] 장바구니 아래에 [+1] [-1] [선택 삭제] 버튼
        JPanel spCart = new JPanel(new BorderLayout(0, 4));
        spCart.setBorder(BorderFactory.createTitledBorder("주문 목록"));
        spCart.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        JPanel cartBtns = new JPanel(new GridLayout(1, 3, 4, 0));
        for (String c : new String[] { CMD_CART_PLUS, CMD_CART_MINUS, CMD_CART_DEL }) {
            JButton b = new JButton(c);
            b.setMargin(new Insets(2, 4, 2, 4));
            b.addActionListener(this);
            cartBtns.add(b);
        }
        spCart.add(cartBtns, BorderLayout.SOUTH);
        txtDetail = new JTextArea();
        txtDetail.setEditable(false);
        txtDetail.setLineWrap(true);
        JScrollPane spDetail = new JScrollPane(txtDetail);
        spDetail.setBorder(BorderFactory.createTitledBorder("주문 상세"));
        top.add(spCart);
        top.add(spDetail);
        p.add(top);

        // 아래: 매장/포장, 합계, 현금 금액, 받은 돈, 버튼
        JPanel bottom = new JPanel(new GridLayout(6, 1, 0, 4));

        JPanel rowType = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rbDineIn = new JRadioButton("매장", true);
        rbTakeout = new JRadioButton("포장");
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbDineIn);
        bg.add(rbTakeout);
        rowType.add(new JLabel("이용 방식 : "));
        rowType.add(rbDineIn);
        rowType.add(rbTakeout);
        bottom.add(rowType);

        lblTotal = new JLabel("합계 : 0원");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        bottom.add(lblTotal);

        JPanel rowCash = new JPanel(new GridLayout(1, 3, 6, 0));
        txtCash = new JTextField("0");
        txtCash.setHorizontalAlignment(JTextField.RIGHT);
        lblCard = new JLabel("카드 금액(자동) : 0원");
        rowCash.add(new JLabel("현금으로 낼 금액", SwingConstants.RIGHT));
        rowCash.add(txtCash);
        rowCash.add(lblCard);
        bottom.add(rowCash);

        JPanel rowRecv = new JPanel(new GridLayout(1, 3, 6, 0));
        txtReceived = new JTextField();
        txtReceived.setHorizontalAlignment(JTextField.RIGHT);
        lblChange = new JLabel("거스름돈 : 0원");
        lblChange.setForeground(new Color(15, 118, 110));
        rowRecv.add(new JLabel("손님이 건넨 현금", SwingConstants.RIGHT));
        rowRecv.add(txtReceived);
        rowRecv.add(lblChange);
        bottom.add(rowRecv);

        // 금액을 입력할 때마다 카드 금액·거스름돈 자동 계산 (KeyEvent)
        KeyAdapter autoCalc = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updatePayPreview();
            }
        };
        txtCash.addKeyListener(autoCalc);
        txtReceived.addKeyListener(autoCalc);

        JPanel rowBtn = new JPanel(new GridLayout(1, 3, 6, 0));
        for (String s : new String[] { CMD_PAY, CMD_CHANGE, CMD_CANCEL }) {
            JButton b = new JButton(s);
            b.addActionListener(this);
            rowBtn.add(b);
        }
        bottom.add(rowBtn);

        // 빠른 입력: [전액 현금] [전액 카드] [주문 비우기]
        JPanel rowQuick = new JPanel(new GridLayout(1, 3, 6, 0));
        for (String s : new String[] { CMD_ALL_CASH, CMD_ALL_CARD, CMD_CLEAR }) {
            JButton b = new JButton(s);
            b.addActionListener(this);
            rowQuick.add(b);
        }
        bottom.add(rowQuick);

        p.add(bottom);
        return p;
    }

    // 상태 줄 (FlowLayout)
    private JPanel createStatusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 4));
        p.setBorder(BorderFactory.createEtchedBorder());
        p.add(new JLabel("근무자 : " + staff.getName() + " (사번 " + staff.getStaffId() + ")"));
        lblClock = new JLabel();
        p.add(lblClock);
        return p;
    }

    // ============================================================
    // 이벤트 처리 (ActionEvent) — 버튼·메뉴 이름으로 구분
    // ============================================================
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        switch (cmd) {
            case CMD_REFRESH: reloadOrders(); reloadMenuBoard(); break;   // [수정 12/3 조준영] 메뉴판도 다시 읽기
            case CMD_IN:      clockIn(); break;
            case CMD_OUT:     clockOut(); break;
            case CMD_DEL_ATT: deleteTodayAttendance(); break;
            case CMD_START:   changeOrderStatus("대기", "제조 중"); break;
            case CMD_DONE:    changeOrderStatus("제조 중", "완료"); break;
            case CMD_PAY:     payCounterOrder(); break;
            case CMD_CHANGE:  changePayment(); break;
            case CMD_CANCEL:  cancelPayment(); break;
            case CMD_CLEAR:   confirmClearCart(); break;   // [수정 12/3 조준영] Esc로 실수로 지우지 않게 확인
            case CMD_ALL_CASH: setAllCash(); break;
            case CMD_ALL_CARD: setAllCard(); break;
            case CMD_LOGOUT:  logout(); break;
            case CMD_EXIT:    System.exit(0); break;
            // [추가 12/3 조준영 · 보너스]
            case CMD_RECEIPT:    reprintReceipt(); break;
            case CMD_CLOSE:      new DailyCloseDialog(this, staff).setVisible(true); break;
            case CMD_CART_PLUS:  changeCartQty(+1); break;
            case CMD_CART_MINUS: changeCartQty(-1); break;
            case CMD_CART_DEL:   removeCartItem(); break;
        }
    }

    // ============================================================
    // 1) 주문 대기 목록 / 주문 수신
    // ============================================================

    // OrderReceiver 스레드가 새 주문을 꺼냈을 때 호출 (스레드 → 화면은 invokeLater로)
    public void receiveOrder(OrderInfo info) {
        SwingUtilities.invokeLater(() -> {
            Toolkit.getDefaultToolkit().beep();   // 알림음
            lblAlert.setText("새 주문 도착! " + info.orderNo + "번");
            reloadOrders();
        });
    }

    // DB에서 오늘의 대기·제조 중 주문을 다시 읽어 표를 채운다
    private void reloadOrders() {
        int selectedSellId = getSelectedSellId();
        try {
            queueOrders = sellDB.getActiveOrdersToday();
        } catch (SQLException ex) {
            ex.printStackTrace();
            lblAlert.setText("주문 목록을 불러오지 못했습니다 (DB 오류)");
            return;
        }
        queueModel.setRowCount(0);
        for (Sell s : queueOrders) {
            queueModel.addRow(new Object[] { s.getOrderNo() + "번", s.getSellTime(), s.getOrderType(),
                    s.getItemSummary(), won(s.getTotalPrice()), s.getOrderStatus(),
                    elapsedText(s) });   // [수정 12/3 조준영 · 보너스] 경과 시간
        }
        updateCountLabel();   // [추가 12/3 조준영 · 보너스]
        // 고르고 있던 주문을 다시 선택
        for (int i = 0; i < queueOrders.size(); i++) {
            if (queueOrders.get(i).getSellId() == selectedSellId) {
                queueTable.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private Sell getSelectedOrder() {
        int row = queueTable.getSelectedRow();
        if (row < 0 || row >= queueOrders.size()) return null;
        return queueOrders.get(row);
    }

    private int getSelectedSellId() {
        Sell s = getSelectedOrder();
        return s == null ? -1 : s.getSellId();
    }

    // 3) 주문 상세 보기
    private void showSelectedDetail() {
        Sell s = getSelectedOrder();
        if (s == null) { txtDetail.setText(""); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("주문 ").append(s.getOrderNo()).append("번 (").append(s.getOrderType()).append(")\n");
        sb.append("접수 ").append(s.getSellTime()).append(" / ").append(s.getOrderStatus()).append("\n");
        sb.append("--------------------------\n");
        try {
            for (SellDetail d : sellDB.getDetails(s.getSellId())) {
                sb.append(d.getMenuName()).append(" x").append(d.getQuantity()).append("\n");
                // [수정 12/3 조준영] 옵션 글자가 있으면 그것을 보여 준다 (제조할 때 보는 내용)
                if (d.getOptionText().isEmpty()) {
                    sb.append("  ").append(d.getTemp()).append(" / ").append(d.getCupSize())
                      .append(" / 샷 추가 ").append(d.getShotCount()).append("\n");
                } else {
                    sb.append("  ").append("NONE".equals(d.getTemp()) ? "" : d.getTemp() + " / ")
                      .append(d.getOptionText()).append("\n");
                }
                sb.append("  ").append(won(d.getSubTotal())).append("\n");
            }
        } catch (SQLException ex) {
            sb.append("(상세를 불러오지 못했습니다)\n");
        }
        sb.append("--------------------------\n");
        sb.append("합계 ").append(won(s.getTotalPrice())).append("\n");
        sb.append("카드 ").append(won(s.getCardAmount()))
          .append(" / 현금 ").append(won(s.getCashAmount()))
          .append(" / 포인트 ").append(won(s.getPointAmount()));
        txtDetail.setText(sb.toString());
        txtDetail.setCaretPosition(0);
    }

    // 2) 제조 상태 변경 : 대기 → 제조 중 → 완료 순서로만
    private void changeOrderStatus(String from, String to) {
        Sell s = getSelectedOrder();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "주문 대기 목록에서 주문을 먼저 고르세요.");
            return;
        }
        if (!s.getOrderStatus().equals(from)) {
            JOptionPane.showMessageDialog(this, "'" + from + "' 상태인 주문만 [" +
                    (to.equals("완료") ? CMD_DONE : CMD_START) + "]를 누를 수 있습니다.\n"
                    + "(현재 상태: " + s.getOrderStatus() + ")");
            return;
        }
        try {
            sellDB.updateOrderStatus(s.getSellId(), to);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "제조 상태를 바꾸지 못했습니다.", "DB 오류", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (to.equals("완료")) {
            callBoard.callOrder(s.getOrderNo());   // 호출 화면 스레드를 깨운다 (생산자)
            lblAlert.setText(s.getOrderNo() + "번 제조 완료 → 호출 화면에 표시");
        }
        reloadOrders();
    }

    // ============================================================
    // 4) 카운터 주문 (장바구니)
    // ============================================================
    // [수정 12/3 조준영] 옵션 창에서 고른 온도·사이즈·샷·옵션 가격을 그대로 담는다
    //  - 카테고리 이름을 넘겨 카테고리에 맞는 옵션만 보이게 하고,
    //    '매장'이 선택되어 있으면 텀블러 할인은 고를 수 없게 한다
    private void addToCart(Menu m, String categoryName) {
        OptionDialog dlg = new OptionDialog(this, m, categoryName, rbTakeout.isSelected());
        dlg.setVisible(true);                          // 모달 창 → 닫힐 때까지 기다림
        if (!dlg.isConfirmed()) return;

        CartItem item = new CartItem(m, dlg.getQuantity(), dlg.getTemp(), dlg.getCupSize(),
                dlg.getShotCount(), dlg.getUnitPrice());
        item.optionText = dlg.getOptionText();
        cart.add(item);
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem c : cart) {
            cartModel.addRow(new Object[] { c.label(), c.qty, won(c.subTotal()) });   // [수정 12/3 조준영] 옵션 표시
        }
        lblTotal.setText("합계 : " + won(cartTotal()));
        updatePayPreview();
    }

    private int cartTotal() {
        int sum = 0;
        for (CartItem c : cart) sum += c.subTotal();
        return sum;
    }

    private void clearCart() {
        cart.clear();
        txtCash.setText("0");
        txtReceived.setText("");
        refreshCart();
    }

    // ============================================================
    // 5) 복합 결제
    // ============================================================

    // 금액 계산 → {현금 결제 금액, 카드 결제 금액, 거스름돈}
    // 잘못된 금액이면 MinusException, 숫자가 아니면 NumberFormatException을 호출한 곳으로 던진다 (예외 전파)
    private int[] calcPayment(int payable) throws MinusException {
        String cashText = txtCash.getText().trim().replace(",", "");
        int cash = cashText.isEmpty() ? 0 : Integer.parseInt(cashText);
        if (cash < 0) throw new MinusException("금액은 0원 이상으로 입력하세요.");
        if (cash > payable) {
            throw new MinusException("현금으로 낼 금액이 합계보다 " + won(cash - payable) + " 많습니다.");
        }
        int card = payable - cash;

        int received = cash;   // 받은 돈을 비워 두면 현금 금액만큼 받은 것으로 본다
        String recvText = txtReceived.getText().trim().replace(",", "");
        if (!recvText.isEmpty()) received = Integer.parseInt(recvText);
        if (received < cash) {
            throw new MinusException("받은 금액이 " + won(cash - received) + " 부족합니다.");
        }
        return new int[] { cash, card, received - cash };
    }

    // [전액 현금] : 현금으로 낼 금액 = 합계, 손님이 건넨 현금 칸으로 이동
    private void setAllCash() {
        txtCash.setText(String.valueOf(cartTotal()));
        txtReceived.setText("");
        updatePayPreview();
        txtReceived.requestFocus();
    }

    // [전액 카드] : 현금 0원, 건넨 현금 없음 → 합계 전부 카드
    private void setAllCard() {
        txtCash.setText("0");
        txtReceived.setText("");
        updatePayPreview();
    }

    // 입력할 때마다 카드 금액 · 거스름돈 미리 보기
    private void updatePayPreview() {
        try {
            int[] r = calcPayment(cartTotal());
            lblCard.setText("카드 금액(자동) : " + won(r[1]));
            lblChange.setText("거스름돈 : " + won(r[2]));
        } catch (NumberFormatException | MinusException ex) {
            lblCard.setText("카드 금액(자동) : -");
            lblChange.setText("거스름돈 : -");
        }
    }

    private void payCounterOrder() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "메뉴판에서 메뉴를 먼저 담으세요.");
            return;
        }
        int total = cartTotal();
        int[] pay;
        try {
            pay = calcPayment(total);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "금액은 숫자로만 입력하세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            txtCash.requestFocus();
            return;
        } catch (MinusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "입력 오류", JOptionPane.WARNING_MESSAGE);
            txtReceived.requestFocus();
            return;
        }
        int cash = pay[0], card = pay[1], change = pay[2];

        // [추가 12/3 조준영] 카드 결제 금액이 5만원을 넘으면 서명을 받아야 결제 진행
        if (!askSignature(card)) {
            JOptionPane.showMessageDialog(this, "서명을 하지 않아 결제가 진행되지 않았습니다.");
            return;
        }
        String orderType = rbDineIn.isSelected() ? "매장" : "포장";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);   // 재고 차감 · SELL · SELL_DETAIL을 한 번에 (하나라도 실패하면 전부 취소)

            // ① 주문번호 발급 (동기화) 후 SELL 저장
            int orderNo = orderNumber.getNextOrderNo();
            int sellId = sellDB.insertSellGetId(conn, staff.getStaffId(), null, orderNo, orderType,
                    total, card, cash, 0, "대기");

            // ② 메뉴별 SELL_DETAIL 저장
            for (CartItem c : cart) {
                sellDB.insertDetail(conn, sellId, c.menu.getMenuId(), c.qty, c.unitPrice,
                        c.temp, c.cupSize, c.shotCount, c.optionText);   // [수정 12/3 조준영] 옵션 글자 저장
            }

            // ③ 장바구니 전체 재료 확인 후 차감 (SELL_DETAIL의 CUP_SIZE·SHOT_COUNT 반영, 부족 시 OutOfStockException으로 롤백)
            stockManager.checkAndDecreaseStock(conn, sellId);

            conn.commit();

            // ④ 주문 대기열에 넣기 (생산자) → 수신 스레드가 깨어나 목록에 추가
            orderBuffer.putOrder(new OrderInfo(orderNo, cartSummary()));

            JOptionPane.showMessageDialog(this, "결제가 완료되었습니다.\n\n주문번호 : " + orderNo + "번\n"
                    + "현금 " + won(cash) + " / 카드 " + won(card) + "\n거스름돈 : " + won(change));
            clearCart();
            showReceipt(sellId, cash > 0 ? cash + change : -1, change);   // [추가 12/3 조준영 · 보너스] 영수증 자동 표시

        } catch (OutOfStockException ex) {
            rollback(conn);
            JOptionPane.showMessageDialog(this, ex.getMessage() + "\n결제가 진행되지 않았습니다.",
                    "재고 부족", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            rollback(conn);
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "결제를 저장하지 못했습니다.\n" + ex.getMessage(),
                    "DB 오류", JOptionPane.ERROR_MESSAGE);
        } finally {
            close(conn);
        }
    }

    // ============================================================
    // 6) 결제 취소 : 상태 '취소', 재고 복구, 스탬프 회수/반환
    // ============================================================
    private void cancelPayment() {
        Sell s = getSelectedOrder();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "취소할 주문을 주문 대기 목록에서 고르세요.");
            return;
        }
        int ans = JOptionPane.showConfirmDialog(this,
                s.getOrderNo() + "번 주문 (" + won(s.getTotalPrice()) + ")의 결제를 취소할까요?\n"
                + "재고와 스탬프가 되돌려집니다.", "결제 취소", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            sellDB.updatePayStatus(conn, s.getSellId(), "취소");
            stockManager.restoreStock(conn, s.getSellId());
            stampManager.rollbackStamps(conn, s.getSellId());
            conn.commit();

            JOptionPane.showMessageDialog(this, s.getOrderNo() + "번 주문의 결제를 취소했습니다.");
            reloadOrders();
        } catch (SQLException ex) {
            rollback(conn);
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "결제를 취소하지 못했습니다.\n" + ex.getMessage(),
                    "DB 오류", JOptionPane.ERROR_MESSAGE);
        } finally {
            close(conn);
        }
    }

    // ============================================================
    // 7) 결제 변경 : 원 결제 '변경' + 같은 메뉴·같은 주문번호로 새 결제 '승인'
    //               (메뉴가 같으므로 재고는 다시 줄이지 않는다)
    // ============================================================
    private void changePayment() {
        Sell s = getSelectedOrder();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "결제 수단을 바꿀 주문을 주문 대기 목록에서 고르세요.");
            return;
        }
        int payable = s.getTotalPrice() - s.getPointAmount();   // 포인트로 낸 금액은 그대로
        String input = JOptionPane.showInputDialog(this,
                s.getOrderNo() + "번 주문\n"
                + "현재 : 현금 " + won(s.getCashAmount()) + " / 카드 " + won(s.getCardAmount()) + "\n\n"
                + "새로 현금으로 받을 금액을 입력하세요 (나머지 " + won(payable) + " 중 남는 금액은 카드)",
                "결제 변경", JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;   // 취소 누름

        int newCash;
        try {
            newCash = parseNewCash(input, payable);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "금액은 숫자로만 입력하세요.", "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (MinusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "입력 오류", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int newCard = payable - newCash;
        // [추가 12/3 조준영] 바뀐 카드 금액이 5만원을 넘으면 서명
        if (newCard != s.getCardAmount() && !askSignature(newCard)) {
            JOptionPane.showMessageDialog(this, "서명을 하지 않아 결제 변경이 진행되지 않았습니다.");
            return;
        }
        if (newCash == s.getCashAmount() && newCard == s.getCardAmount()) {
            JOptionPane.showMessageDialog(this, "기존 결제와 같습니다. 변경하지 않았습니다.");
            return;
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            sellDB.updatePayStatus(conn, s.getSellId(), "변경");
            int newSellId = sellDB.insertSellGetId(conn, staff.getStaffId(), s.getCustId(), s.getOrderNo(),
                    s.getOrderType(), s.getTotalPrice(), newCard, newCash, s.getPointAmount(), s.getOrderStatus());
            sellDB.copyDetails(conn, s.getSellId(), newSellId);
            stampManager.moveStampLogs(conn, s.getSellId(), newSellId);
            conn.commit();

            JOptionPane.showMessageDialog(this, s.getOrderNo() + "번 주문의 결제를 변경했습니다.\n"
                    + "현금 " + won(newCash) + " / 카드 " + won(newCard));
            reloadOrders();
        } catch (SQLException ex) {
            rollback(conn);
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "결제를 변경하지 못했습니다.\n" + ex.getMessage(),
                    "DB 오류", JOptionPane.ERROR_MESSAGE);
        } finally {
            close(conn);
        }
    }

    // [추가 12/3 조준영] 카드 결제 금액이 5만원을 넘으면 서명 안내 (JOptionPane)
    //  - 5만원 이하 : 바로 true
    //  - 5만원 초과 : "서명을 받아 주세요" 안내 → [서명 완료]면 true, [취소]면 false (결제 안 함)
    private static final int SIGN_LIMIT = 50000;

    private boolean askSignature(int cardAmount) {
        if (cardAmount <= SIGN_LIMIT) return true;
        String[] buttons = { "서명 완료", "취소" };
        int ans = JOptionPane.showOptionDialog(this,
                "카드 결제 금액이 " + won(cardAmount) + "으로 5만원을 넘습니다.\n"
                + "고객님께 서명을 받아 주세요.",
                "서명 필요", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, buttons, buttons[0]);
        return ans == 0;
    }

    private int parseNewCash(String input, int payable) throws MinusException {
        String t = input.trim().replace(",", "");
        int cash = t.isEmpty() ? 0 : Integer.parseInt(t);
        if (cash < 0) throw new MinusException("금액은 0원 이상으로 입력하세요.");
        if (cash > payable) throw new MinusException("현금 금액이 결제 금액보다 " + won(cash - payable) + " 많습니다.");
        return cash;
    }

    // ============================================================
    // 8) 출퇴근 기록 (ATTENDANCE 삽입 · 수정 · 삭제)
    // ============================================================
    private void clockIn() {
        try {
            if (attendanceDB.findToday(staff.getStaffId()) != null) {
                JOptionPane.showMessageDialog(this, "오늘은 이미 출근 기록이 있습니다.");
                return;
            }
            Calendar now = Calendar.getInstance();
            int h = now.get(Calendar.HOUR_OF_DAY), m = now.get(Calendar.MINUTE), s = now.get(Calendar.SECOND);
            attendanceDB.insertClockIn(staff.getStaffId(), h, m, s);
            JOptionPane.showMessageDialog(this, String.format("출근 기록 완료 : %02d시 %02d분 %02d초", h, m, s));
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "출근 기록을 저장하지 못했습니다.", "DB 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clockOut() {
        try {
            Attendance a = attendanceDB.findToday(staff.getStaffId());
            if (a == null) {
                JOptionPane.showMessageDialog(this, "오늘 출근 기록이 없습니다. 먼저 [출근]을 누르세요.");
                return;
            }
            if (a.hasClockOut()) {
                JOptionPane.showMessageDialog(this, "오늘은 이미 퇴근 기록이 있습니다.\n"
                        + "잘못 눌렀다면 [오늘 출퇴근 기록 삭제] 후 다시 기록하세요.");
                return;
            }
            Calendar now = Calendar.getInstance();
            int h = now.get(Calendar.HOUR_OF_DAY), m = now.get(Calendar.MINUTE), s = now.get(Calendar.SECOND);
            int minutes = AttendanceDB.calcWorkMinutes(a.getInHour(), a.getInMin(), a.getInSec(), h, m, s);
            attendanceDB.updateClockOut(a.getAttendId(), h, m, s, minutes);
            JOptionPane.showMessageDialog(this, String.format(
                    "퇴근 기록 완료 : %02d시 %02d분 %02d초\n출근 %02d:%02d:%02d → 오늘 근무 시간 %d시간 %d분 (%d분)",
                    h, m, s, a.getInHour(), a.getInMin(), a.getInSec(), minutes / 60, minutes % 60, minutes));
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "퇴근 기록을 저장하지 못했습니다.", "DB 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTodayAttendance() {
        int ans = JOptionPane.showConfirmDialog(this, "오늘 출퇴근 기록을 삭제할까요?", "기록 삭제",
                JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;
        try {
            int n = attendanceDB.deleteToday(staff.getStaffId());
            JOptionPane.showMessageDialog(this, n > 0 ? "오늘 출퇴근 기록을 삭제했습니다." : "삭제할 오늘 기록이 없습니다.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "기록을 삭제하지 못했습니다.", "DB 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================================
    // 10) 로그아웃 : 스레드 멈춤 → 로그인 화면으로
    // ============================================================
    private void logout() {
        int ans = JOptionPane.showConfirmDialog(this, "로그아웃할까요?", "로그아웃", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;
        receiver.interrupt();      // wait() 중인 주문 수신 스레드 종료
        clockThread.interrupt();   // sleep() 중인 시계 스레드 종료
        dispose();
        new LoginWin(orderBuffer, orderNumber, stockManager, stampManager, callBoard).setVisible(true);
    }

    // ============================================================
    // [추가 12/3 조준영 · 보너스 기능]
    // ============================================================

    // ① 주문 후 지난 시간(분). 주문 시각은 "HH:mm:ss" (오늘 주문만 목록에 있음)
    private static int elapsedMinutes(Sell s) {
        try {
            java.time.LocalTime t = java.time.LocalTime.parse(s.getSellTime());
            long sec = java.time.Duration.between(t, java.time.LocalTime.now()).getSeconds();
            return (int) Math.max(0, sec / 60);
        } catch (Exception e) {
            return -1;   // 시각 형식이 다르면 표시하지 않음
        }
    }

    private static String elapsedText(Sell s) {
        int m = elapsedMinutes(s);
        if (m < 0) return "-";
        return m == 0 ? "방금" : m + "분";
    }

    // PosClock 스레드가 1초마다 (invokeLater로) 부르는 메소드 → '경과' 칸만 고친다 (선택은 그대로)
    private void updateElapsed() {
        for (int i = 0; i < queueOrders.size() && i < queueModel.getRowCount(); i++) {
            String text = elapsedText(queueOrders.get(i));
            if (!text.equals(queueModel.getValueAt(i, COL_ELAPSED))) {
                queueModel.setValueAt(text, i, COL_ELAPSED);
            }
        }
    }

    // 오래 기다린 주문 줄에 색을 칠하는 표 그리기 객체
    private class WaitTimeRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (isSelected || row >= queueOrders.size()) return c;
            int m = elapsedMinutes(queueOrders.get(row));
            if (m >= LATE_MIN) c.setBackground(new Color(255, 205, 205));        // 10분 이상 : 빨강
            else if (m >= WARN_MIN) c.setBackground(new Color(255, 240, 180));   // 5분 이상 : 노랑
            else c.setBackground(Color.WHITE);
            return c;
        }
    }

    // ② 대기·제조 중 건수
    private void updateCountLabel() {
        int wait = 0, making = 0;
        for (Sell s : queueOrders) {
            if ("대기".equals(s.getOrderStatus())) wait++;
            else if ("제조 중".equals(s.getOrderStatus())) making++;
        }
        lblCount.setText("대기 " + wait + "건 · 제조 중 " + making + "건  ");
    }

    // ③ 영수증 (결제 직후 : 받은 돈·거스름돈 포함 / 재출력 : -1)
    private void showReceipt(int sellId, int received, int change) {
        try {
            Sell s = sellDB.getSell(sellId);
            if (s == null) return;
            new ReceiptDialog(this, s, sellDB.getDetails(sellId), staff.getName(), received, change).setVisible(true);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "영수증을 만들지 못했습니다.", "DB 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reprintReceipt() {
        Sell s = getSelectedOrder();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "영수증을 다시 뽑을 주문을 주문 대기 목록에서 고르세요.");
            return;
        }
        showReceipt(s.getSellId(), -1, -1);
    }

    // ⑤ 장바구니 수량 바꾸기 / 줄 삭제
    private void changeCartQty(int delta) {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "주문 목록에서 바꿀 메뉴를 고르세요.");
            return;
        }
        CartItem c = cart.get(row);
        if (c.qty + delta < 1) {
            removeCartItem();
            return;
        }
        c.qty += delta;
        refreshCart();
        cartTable.setRowSelectionInterval(row, row);
    }

    private void removeCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "주문 목록에서 지울 메뉴를 고르세요.");
            return;
        }
        cart.remove(row);
        refreshCart();
    }

    // [주문 비우기] / Esc : 담긴 메뉴가 있으면 한 번 묻고 비운다
    private void confirmClearCart() {
        if (cart.isEmpty()) return;
        int ans = JOptionPane.showConfirmDialog(this, "담은 메뉴 " + cart.size() + "개를 모두 지울까요?",
                CMD_CLEAR, JOptionPane.YES_NO_OPTION);
        if (ans == JOptionPane.YES_OPTION) clearCart();
    }

    // ⑦ 메뉴판 다시 읽기 (품절·가격 변경 반영), 나눔 위치는 그대로
    private void reloadMenuBoard() {
        int divider = split.getDividerLocation();
        split.setLeftComponent(createMenuBoard());
        split.setDividerLocation(divider);
    }

    // ============================================================
    // 도우미 메소드
    // ============================================================
    private static String won(int amount) {
        return String.format("%,d원", amount);
    }

    // 장바구니 → (메뉴 번호 → 수량) : 같은 메뉴는 수량을 합친다
    private static Map<Integer, Integer> toMenuQtyMap(List<CartItem> items) {
        Map<Integer, Integer> map = new HashMap<>();
        for (CartItem c : items) map.merge(c.menu.getMenuId(), c.qty, Integer::sum);
        return map;
    }

    private String cartSummary() {
        StringBuilder sb = new StringBuilder();
        for (CartItem c : cart) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(c.menu.getMenuName()).append(" x").append(c.qty);
        }
        return sb.toString();
    }

    private static void rollback(Connection conn) {
        if (conn == null) return;
        try { conn.rollback(); } catch (SQLException ignore) { }
    }

    private static void close(Connection conn) {
        if (conn == null) return;
        try { conn.close(); } catch (SQLException ignore) { }
    }
}
