package view.stock.centerUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class StockBarChartPanel extends JPanel {
    private static final int BAR_WIDTH = 72;
    private static final int MAX_BAR_HEIGHT = 90;
    private static final Color LOW_COLOR = new Color(220, 76, 62);
    private static final Color NORMAL_COLOR = new Color(56, 132, 224);
    private static final Color MIN_COLOR = new Color(145, 155, 170);
    private static final Color MIN_TEXT_COLOR = new Color(90, 95, 105);

    private final JLabel titleLabel = new JLabel("품목 미선택  |  상태: 정상");
    private final JLabel stockValLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel minValLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel stockBarLabel = new JLabel();
    private final JLabel minBarLabel = new JLabel();

    public StockBarChartPanel() {
        setLayout(new BorderLayout(0, 6));
        setPreferredSize(new Dimension(0, 190));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        titleLabel.setForeground(Color.DARK_GRAY);
        add(titleLabel, BorderLayout.NORTH);

        JPanel barsRow = new JPanel(new GridLayout(1, 2, 40, 0));
        barsRow.setBackground(Color.WHITE);
        barsRow.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)));

        barsRow.add(createBarColumn(stockValLabel, stockBarLabel, NORMAL_COLOR));
        barsRow.add(createBarColumn(minValLabel, minBarLabel, MIN_COLOR));
        add(barsRow, BorderLayout.CENTER);

        JPanel labelsRow = new JPanel(new GridLayout(1, 2, 40, 0));
        labelsRow.setBackground(Color.WHITE);

        JLabel stockNameLabel = new JLabel("보유수량", SwingConstants.CENTER);
        stockNameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        stockNameLabel.setForeground(Color.DARK_GRAY);

        JLabel minNameLabel = new JLabel("최저수량", SwingConstants.CENTER);
        minNameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        minNameLabel.setForeground(Color.DARK_GRAY);

        labelsRow.add(stockNameLabel);
        labelsRow.add(minNameLabel);
        add(labelsRow, BorderLayout.SOUTH);
    }

    // 수치 JLabel과 막대 JLabel을 하단 정렬로 배치한 열 패널을 생성한다
    private JPanel createBarColumn(JLabel valLabel, JLabel barLabel, Color barColor) {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(Color.WHITE);

        valLabel.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        valLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        barLabel.setOpaque(true);
        barLabel.setBackground(barColor);
        barLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        setBarHeight(barLabel, 0);

        col.add(Box.createVerticalGlue());
        col.add(valLabel);
        col.add(Box.createVerticalStrut(4));
        col.add(barLabel);
        return col;
    }

    public void setStockData(String supplyName, double stockQty, double minQty, String unit) {
        String safeName = (supplyName != null) ? supplyName : "";
        double safeStockQty = Math.max(0, stockQty);
        double safeMinQty = Math.max(0, minQty);
        String safeUnit = (unit != null) ? unit : "";

        boolean isLow = safeStockQty <= safeMinQty;
        titleLabel.setText(safeName + "  |  상태: " + (isLow ? "부족 (발주 필요)" : "정상"));

        Color stockColor = isLow ? LOW_COLOR : NORMAL_COLOR;
        stockValLabel.setText(formatQty(safeStockQty) + safeUnit);
        stockValLabel.setForeground(stockColor);
        minValLabel.setText(formatQty(safeMinQty) + safeUnit);
        minValLabel.setForeground(MIN_TEXT_COLOR);

        double maxVal = Math.max(safeStockQty, safeMinQty);
        int stockH = (maxVal > 0) ? (int) Math.round((safeStockQty / maxVal) * MAX_BAR_HEIGHT) : 0;
        int minH = (maxVal > 0) ? (int) Math.round((safeMinQty / maxVal) * MAX_BAR_HEIGHT) : 0;

        stockBarLabel.setBackground(stockColor);
        setBarHeight(stockBarLabel, stockH);
        setBarHeight(minBarLabel, minH);

        revalidate();
        repaint();
    }

    public void clearStockData(String message) {
        String safeMsg = (message != null) ? message : "조회된 품목 없음";
        titleLabel.setText(safeMsg + "  |  상태: 정상");
        stockValLabel.setText("0");
        stockValLabel.setForeground(NORMAL_COLOR);
        minValLabel.setText("0");
        minValLabel.setForeground(MIN_TEXT_COLOR);

        stockBarLabel.setBackground(NORMAL_COLOR);
        setBarHeight(stockBarLabel, 0);
        setBarHeight(minBarLabel, 0);

        revalidate();
        repaint();
    }

    private void setBarHeight(JLabel barLabel, int height) {
        int clamped = Math.max(0, Math.min(MAX_BAR_HEIGHT, height));
        Dimension size = new Dimension(BAR_WIDTH, clamped);
        barLabel.setPreferredSize(size);
        barLabel.setMinimumSize(size);
        barLabel.setMaximumSize(size);
    }

    private String formatQty(double val) {
        if (val == (long) val) {
            return String.format("%d", (long) val);
        }
        return String.format("%.1f", val);
    }
}
