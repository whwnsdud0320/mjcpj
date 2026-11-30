package mjcpjpos.owner.order.centerUI;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class StockBarChartPanel extends JPanel {
    private String supplyName = "품목 미선택";
    private String unit = "";
    private double stockQty = 0;
    private double minQty = 0;

    public StockBarChartPanel() {
        setPreferredSize(new Dimension(0, 190));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));
    }

    public void setStockData(String supplyName, double stockQty, double minQty, String unit) {
        this.supplyName = (supplyName != null) ? supplyName : "";
        this.stockQty = Math.max(0, stockQty);
        this.minQty = Math.max(0, minQty);
        this.unit = (unit != null) ? unit : "";
        repaint();
    }

    public void clearStockData(String message) {
        this.supplyName = (message != null) ? message : "조회된 품목 없음";
        this.stockQty = 0;
        this.minQty = 0;
        this.unit = "";
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int topMargin = 45;
        int bottomMargin = 35;
        int leftMargin = 60;
        int rightMargin = 40;
        int chartWidth = Math.max(100, width - leftMargin - rightMargin);
        int chartHeight = Math.max(40, height - topMargin - bottomMargin);
        int baseY = topMargin + chartHeight;

        boolean isLow = stockQty < minQty;
        g2.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        g2.setColor(Color.DARK_GRAY);
        String title = supplyName + "  |  상태: " + (isLow ? "부족 (발주 필요)" : "정상");
        g2.drawString(title, 16, 24);

        g2.setColor(new Color(200, 200, 200));
        g2.drawLine(leftMargin, baseY, leftMargin + chartWidth, baseY);

        double maxVal = Math.max(stockQty, minQty);
        if (maxVal <= 0) {
            maxVal = 1;
        }

        int barWidth = Math.min(90, Math.max(40, chartWidth / 5));
        int stockX = leftMargin + chartWidth / 4 - barWidth / 2;
        int minX = leftMargin + (chartWidth * 3) / 4 - barWidth / 2;

        int stockBarH = (int) Math.round((stockQty / maxVal) * chartHeight);
        int minBarH = (int) Math.round((minQty / maxVal) * chartHeight);

        Color stockColor = isLow ? new Color(220, 76, 62) : new Color(56, 132, 224);
        g2.setColor(stockColor);
        g2.fillRoundRect(stockX, baseY - stockBarH, barWidth, stockBarH, 8, 8);

        g2.setColor(new Color(145, 155, 170));
        g2.fillRoundRect(minX, baseY - minBarH, barWidth, minBarH, 8, 8);

        int minLineY = baseY - minBarH;
        g2.setColor(new Color(220, 76, 62));
        g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5f, 4f}, 0));
        g2.drawLine(leftMargin, minLineY, leftMargin + chartWidth, minLineY);

        g2.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();

        String stockValText = formatQty(stockQty) + unit;
        String minValText = formatQty(minQty) + unit;

        g2.setColor(stockColor);
        g2.drawString(stockValText, stockX + (barWidth - fm.stringWidth(stockValText)) / 2, baseY - stockBarH - 6);

        g2.setColor(new Color(90, 95, 105));
        g2.drawString(minValText, minX + (barWidth - fm.stringWidth(minValText)) / 2, baseY - minBarH - 6);

        g2.setColor(Color.DARK_GRAY);
        String stockLabel = "보유수량";
        String minLabel = "최저수량";
        g2.drawString(stockLabel, stockX + (barWidth - fm.stringWidth(stockLabel)) / 2, baseY + 20);
        g2.drawString(minLabel, minX + (barWidth - fm.stringWidth(minLabel)) / 2, baseY + 20);

        g2.dispose();
    }

    private String formatQty(double val) {
        if (val == (long) val) {
            return String.format("%d", (long) val);
        }
        return String.format("%.1f", val);
    }
}