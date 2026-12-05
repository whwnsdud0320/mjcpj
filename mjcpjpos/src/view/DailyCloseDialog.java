package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import db.SellDB;
import db.SellDB.DailySummary;
import exception.MinusException;
import model.Staff;

// ============================================================
// [추가 12/3 조준영 · 보너스] 마감 정산 창 — 화면 3(카운터 POS)에서 사용
//
//  - 오늘 결제 건수, 총매출, 현금·카드·스탬프 금액, 매장/포장 건수, 취소 건수·금액을 보여 준다
//  - 오늘 많이 팔린 메뉴 TOP 5를 보여 준다
//  - 시재(금고 현금) 확인 : 시작 시재 + 오늘 현금 매출 = 금고에 있어야 할 돈
//                          실제로 센 돈을 입력하면 차액(남음/모자람)을 바로 계산한다 (KeyEvent)
//  - [정산서 저장]을 누르면 receipts 폴더에 텍스트 파일로 저장한다
//  배치 : JDialog(BorderLayout)
//         NORTH  : 날짜 · [내가 받은 결제만] 체크 (FlowLayout)
//         CENTER : 왼쪽 매출 요약 표 | 오른쪽 메뉴 TOP 5 표 (GridLayout 1×2)
//         SOUTH  : 시재 확인 (GridLayout) + 버튼 (FlowLayout)
//  DB    : SELL · SELL_DETAIL · MENU 조회
// ============================================================
public class DailyCloseDialog extends JDialog {

    private SellDB sellDB = new SellDB();
    private Staff staff;

    private JCheckBox chkMine;
    private DefaultTableModel sumModel, rankModel;
    private JTextField txtStartCash, txtCounted;
    private JLabel lblExpected, lblDiff;
    private DailySummary summary = new DailySummary();

    public DailyCloseDialog(JFrame parent, Staff staff) {
        super(parent, "오늘 마감 정산", true);
        this.staff = staff;
        setSize(760, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        // ---- 위 : 날짜, 범위 선택 ----
        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        JLabel lblDate = new JLabel(new SimpleDateFormat("yyyy년 MM월 dd일 (E)").format(new Date()) + " 정산");
        lblDate.setFont(new Font("SansSerif", Font.BOLD, 16));
        chkMine = new JCheckBox("내가 받은 결제만 보기 (" + staff.getName() + ")");
        chkMine.addActionListener(e -> loadData());
        north.add(lblDate);
        north.add(chkMine);
        add(north, BorderLayout.NORTH);

        // ---- 가운데 : 매출 요약 | 메뉴 TOP 5 ----
        JPanel center = new JPanel(new GridLayout(1, 2, 8, 0));
        sumModel = readOnlyModel(new String[] { "항목", "값" });
        JTable sumTable = new JTable(sumModel);
        sumTable.setRowHeight(24);
        JScrollPane sp1 = new JScrollPane(sumTable);
        sp1.setBorder(BorderFactory.createTitledBorder("매출 요약"));
        rankModel = readOnlyModel(new String[] { "순위", "메뉴", "수량", "금액" });
        JTable rankTable = new JTable(rankModel);
        rankTable.setRowHeight(24);
        JScrollPane sp2 = new JScrollPane(rankTable);
        sp2.setBorder(BorderFactory.createTitledBorder("많이 팔린 메뉴 TOP 5"));
        center.add(sp1);
        center.add(sp2);
        add(center, BorderLayout.CENTER);

        // ---- 아래 : 시재 확인 + 버튼 ----
        JPanel south = new JPanel(new BorderLayout());
        JPanel cashBox = new JPanel(new GridLayout(2, 4, 8, 6));
        cashBox.setBorder(BorderFactory.createTitledBorder("시재(금고 현금) 확인"));
        txtStartCash = new JTextField("0");
        txtCounted = new JTextField();
        txtStartCash.setHorizontalAlignment(JTextField.RIGHT);
        txtCounted.setHorizontalAlignment(JTextField.RIGHT);
        lblExpected = new JLabel("있어야 할 현금 : -");
        lblDiff = new JLabel("차액 : -");
        lblDiff.setFont(new Font("SansSerif", Font.BOLD, 14));
        cashBox.add(new JLabel("영업 시작 시재", SwingConstants.RIGHT));
        cashBox.add(txtStartCash);
        cashBox.add(new JLabel("실제로 센 현금", SwingConstants.RIGHT));
        cashBox.add(txtCounted);
        cashBox.add(new JLabel(""));
        cashBox.add(lblExpected);
        cashBox.add(new JLabel(""));
        cashBox.add(lblDiff);
        KeyAdapter calc = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { updateCashCheck(); }
        };
        txtStartCash.addKeyListener(calc);
        txtCounted.addKeyListener(calc);
        south.add(cashBox, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton bReload = new JButton("다시 계산");
        JButton bSave = new JButton("정산서 저장");
        JButton bClose = new JButton("닫기");
        bReload.addActionListener(e -> loadData());
        bSave.addActionListener(e -> saveReport());
        bClose.addActionListener(e -> dispose());
        btns.add(bReload);
        btns.add(bSave);
        btns.add(bClose);
        south.add(btns, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        loadData();
    }

    private static DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // DB에서 오늘 매출을 읽어 두 표를 채운다
    private void loadData() {
        Integer who = chkMine.isSelected() ? staff.getStaffId() : null;
        try {
            summary = sellDB.getTodaySummary(who);
            List<Object[]> rank = sellDB.getTodayMenuRanking(who, 5);

            sumModel.setRowCount(0);
            sumModel.addRow(new Object[] { "결제 건수", summary.count + "건" });
            sumModel.addRow(new Object[] { "총매출", won(summary.total) });
            sumModel.addRow(new Object[] { "  현금", won(summary.cash) });
            sumModel.addRow(new Object[] { "  카드", won(summary.card) });
            sumModel.addRow(new Object[] { "  스탬프(포인트)", won(summary.point) });
            sumModel.addRow(new Object[] { "객단가(1건 평균)",
                    summary.count == 0 ? "-" : won(summary.total / summary.count) });
            sumModel.addRow(new Object[] { "매장 / 포장", summary.dineIn + "건 / " + summary.takeout + "건" });
            sumModel.addRow(new Object[] { "취소", summary.cancelCount + "건 (" + won(summary.cancelAmount) + ")" });

            rankModel.setRowCount(0);
            int i = 1;
            for (Object[] r : rank) {
                rankModel.addRow(new Object[] { i++, r[0], r[1] + "잔", won((Integer) r[2]) });
            }
            if (rank.isEmpty()) rankModel.addRow(new Object[] { "-", "오늘 판매 내역이 없습니다", "", "" });
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "매출을 불러오지 못했습니다.\n" + ex.getMessage(),
                    "DB 오류", JOptionPane.ERROR_MESSAGE);
        }
        updateCashCheck();
    }

    // 입력한 금액 읽기 (빈칸은 0, 음수는 MinusException, 숫자가 아니면 NumberFormatException)
    private static int readMoney(JTextField f) throws MinusException {
        String t = f.getText().trim().replace(",", "");
        int v = t.isEmpty() ? 0 : Integer.parseInt(t);
        if (v < 0) throw new MinusException("금액은 0원 이상으로 입력하세요.");
        return v;
    }

    // 시재 확인 : 있어야 할 현금 = 시작 시재 + 오늘 현금 매출, 차액 = 실제로 센 돈 - 있어야 할 현금
    private void updateCashCheck() {
        try {
            int expected = readMoney(txtStartCash) + summary.cash;
            lblExpected.setText("있어야 할 현금 : " + won(expected));
            if (txtCounted.getText().trim().isEmpty()) {
                lblDiff.setText("차액 : (실제 현금을 입력하세요)");
                lblDiff.setForeground(Color.DARK_GRAY);
                return;
            }
            int diff = readMoney(txtCounted) - expected;
            if (diff == 0) {
                lblDiff.setText("차액 : 0원 (일치)");
                lblDiff.setForeground(new Color(15, 118, 110));
            } else if (diff > 0) {
                lblDiff.setText("차액 : " + won(diff) + " 남음");
                lblDiff.setForeground(new Color(30, 80, 200));
            } else {
                lblDiff.setText("차액 : " + won(-diff) + " 모자람");
                lblDiff.setForeground(new Color(200, 30, 30));
            }
        } catch (NumberFormatException | MinusException ex) {
            lblExpected.setText("있어야 할 현금 : -");
            lblDiff.setText("차액 : 숫자(0 이상)로 입력하세요");
            lblDiff.setForeground(new Color(200, 30, 30));
        }
    }

    // receipts/정산_날짜시각.txt 로 저장
    private void saveReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== 스마트 카페 마감 정산서 =====\n");
        sb.append("작성 : ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()))
          .append(" / ").append(staff.getName()).append("\n");
        sb.append("범위 : ").append(chkMine.isSelected() ? staff.getName() + " 결제만" : "매장 전체").append("\n\n");
        for (int r = 0; r < sumModel.getRowCount(); r++) {
            sb.append(String.format("%-16s %s%n", sumModel.getValueAt(r, 0), sumModel.getValueAt(r, 1)));
        }
        sb.append("\n[많이 팔린 메뉴]\n");
        for (int r = 0; r < rankModel.getRowCount(); r++) {
            sb.append(rankModel.getValueAt(r, 0)).append(". ").append(rankModel.getValueAt(r, 1)).append("  ")
              .append(rankModel.getValueAt(r, 2)).append("  ").append(rankModel.getValueAt(r, 3)).append("\n");
        }
        sb.append("\n[시재 확인]\n");
        sb.append("영업 시작 시재 : ").append(txtStartCash.getText()).append("\n");
        sb.append("실제로 센 현금 : ").append(txtCounted.getText()).append("\n");
        sb.append(lblExpected.getText()).append("\n").append(lblDiff.getText()).append("\n");

        File dir = new File("receipts");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "정산_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(sb.toString());
            JOptionPane.showMessageDialog(this, "정산서를 저장했습니다.\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "정산서를 저장하지 못했습니다.\n" + ex.getMessage(),
                    "저장 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String won(int amount) {
        return String.format("%,d원", amount);
    }
}
