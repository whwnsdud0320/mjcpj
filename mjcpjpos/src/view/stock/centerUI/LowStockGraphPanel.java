package view.stock.centerUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import db.StockDB;
import view.stock.ColorSettings;
import view.stock.Refreshable;

public class LowStockGraphPanel extends JPanel implements Refreshable {
    private static final Color BG_COLOR = new ColorSettings().getBeige();
    private static final Color TRACK_COLOR = new Color(70, 72, 75);
    private static final Color TRACK_BORDER = new Color(150, 145, 136);
    private static final Color LOW_FILL_COLOR = new Color(220, 76, 62);
    private static final Color TEXT_COLOR = new ColorSettings().getBlack();

    private final StockDB stockDB = new StockDB();
    private final JPanel listPanel = new JPanel();

    // 재고 상태가 '부족'인 품목만 최저수량(100%) 기준 막대 그래프로 표시하는 패널을 초기화한다
    public LowStockGraphPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);
        setPreferredSize(new Dimension(290, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("부족 재고 현황 (최저수량=100%)");
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 2, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(BG_COLOR);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    // DB에서 부족 재고 목록을 다시 조회하여 그래프 행을 갱신한다
    @Override
    public void refresh() {
        listPanel.removeAll();
        List<Object[]> lowItems = stockDB.getLowStockItems();

        if (lowItems.isEmpty()) {
            JLabel emptyLabel = new JLabel("부족한 재고가 없습니다.");
            emptyLabel.setForeground(TEXT_COLOR);
            emptyLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            listPanel.add(emptyLabel);
        } else {
            for (Object[] item : lowItems) {
                String name = (String) item[0];
                int qty = (int) item[1];
                int safeStock = (int) item[2];
                int percent = (safeStock > 0) ? (int) Math.round((qty * 100.0) / safeStock) : 0;
                percent = Math.max(0, percent);

                listPanel.add(createRow(name, qty, safeStock, percent));
                listPanel.add(Box.createVerticalStrut(8));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    // 품목명과 100% 기준 비율 막대를 가로로 배치한 한 행을 생성한다
    private JPanel createRow(String name, int qty, int safeStock, int percent) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(BG_COLOR);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setForeground(TEXT_COLOR);
        nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        nameLabel.setPreferredSize(new Dimension(95, 22));
        nameLabel.setToolTipText(name + " (" + qty + " / " + safeStock + ")");

        ProgressBarItem bar = new ProgressBarItem(percent);
        bar.setToolTipText(name + ": 보유 " + qty + " / 최저 " + safeStock + " (" + percent + "%)");

        row.add(nameLabel, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    // 최저수량(100%) 대비 보유수량 비율을 빨간색 막대와 퍼센트 텍스트로 그리는 컴포넌트
    private static class ProgressBarItem extends JComponent {
        private final int percent;

        ProgressBarItem(int percent) {
            this.percent = percent;
            setPreferredSize(new Dimension(150, 22));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int arc = 6;

            g2.setColor(TRACK_COLOR);
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

            int clamped = Math.min(100, Math.max(0, percent));
            int fillW = (int) Math.round((w - 2) * (clamped / 100.0));
            if (fillW > 0) {
                g2.setColor(LOW_FILL_COLOR);
                g2.fillRoundRect(1, 1, fillW, h - 2, arc, arc);
            }

            g2.setColor(TRACK_BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

            String text = percent + "%";
            g2.setFont(new Font("맑은 고딕", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(text)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(Color.WHITE);
            g2.drawString(text, tx, ty);

            g2.dispose();
        }
    }
}
