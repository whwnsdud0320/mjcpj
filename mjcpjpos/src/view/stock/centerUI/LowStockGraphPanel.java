package view.stock.centerUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.OverlayLayout;
import javax.swing.SwingConstants;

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

    // 재고 상태가 '부족'인 품목만 최저수량(100%) 기준 JLabel 막대 그래프로 표시하는 패널을 초기화한다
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

    // DB에서 부족 재고 목록을 다시 조회하여 JLabel 그래프 행을 갱신한다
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

    // 품목명과 JLabel 기반 비율 막대를 가로로 배치한 한 행을 생성한다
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

        JPanel barPanel = createBarLabelPanel(percent, name + ": 보유 " + qty + " / 최저 " + safeStock + " (" + percent + "%)");

        row.add(nameLabel, BorderLayout.WEST);
        row.add(barPanel, BorderLayout.CENTER);
        return row;
    }

    // OverlayLayout 위에 퍼센트 JLabel과 채움 JLabel을 겹쳐 막대 그래프를 구성한다
    private JPanel createBarLabelPanel(int percent, String tooltip) {
        int clamped = Math.min(100, Math.max(0, percent));

        JPanel barContainer = new JPanel();
        barContainer.setLayout(new OverlayLayout(barContainer));
        barContainer.setPreferredSize(new Dimension(150, 22));
        barContainer.setBackground(TRACK_COLOR);
        barContainer.setBorder(BorderFactory.createLineBorder(TRACK_BORDER));
        barContainer.setToolTipText(tooltip);

        JLabel textLabel = new JLabel(percent + "%", SwingConstants.CENTER);
        textLabel.setForeground(Color.WHITE);
        textLabel.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        textLabel.setOpaque(false);
        textLabel.setAlignmentX(0.5f);
        textLabel.setAlignmentY(0.5f);
        textLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel trackPanel = new JPanel(new BorderLayout());
        trackPanel.setOpaque(false);
        trackPanel.setAlignmentX(0.5f);
        trackPanel.setAlignmentY(0.5f);
        trackPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel fillLabel = new JLabel();
        fillLabel.setOpaque(true);
        fillLabel.setBackground(LOW_FILL_COLOR);
        fillLabel.setPreferredSize(new Dimension((int) Math.round(150 * (clamped / 100.0)), 22));
        trackPanel.add(fillLabel, BorderLayout.WEST);

        barContainer.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = Math.max(0, barContainer.getWidth() - 2);
                int fillW = (int) Math.round(w * (clamped / 100.0));
                fillLabel.setPreferredSize(new Dimension(fillW, barContainer.getHeight()));
                trackPanel.revalidate();
            }
        });

        barContainer.add(textLabel);
        barContainer.add(trackPanel);
        return barContainer;
    }
}
