package mjcpjpos.owner.order.centerUI;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashSet;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import mjcpjpos.owner.order.ColorSettings;
import mjcpjpos.owner.order.TextSettings;
import mjcpjpos.owner.order.supplylogic;

public class AllSupply extends JPanel {
	ColorSettings cs = new ColorSettings();
    private static final String ALL_OPTION = "전체";

    private final supplylogic supplyl = new supplylogic();
    private final TextSettings ts = new TextSettings();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JComboBox<String> nameComboBox;
    private final JComboBox<String> statusComboBox;
    private final StockBarChartPanel chartPanel;

    public AllSupply() {
        setLayout(new BorderLayout());

        // 1. 컬럼명 정의 (0: ID, 1: 재고명, 2: 보유수량, 3: 최저수량, 4: 단위, 5: 상태)
        String[] columns = {"ID", "재고명", "보유수량", "최저수량", "단위", "상태"};

        // 2. 모델 생성 및 셀 직접 수정 막기
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // 3. 초기 행 추가 및 재고명 목록 수집 (중복 제거)
        Set<String> supplyNames = new LinkedHashSet<>();
        supplyNames.add(ALL_OPTION);

        for (int i = 1; i <= ts.supplyCount(); i++) {
            Object[] row = supplyl.getTableRow(i);
            if (row != null && row.length >= 6) {
                tableModel.addRow(row);
                if (row[1] != null) {
                    supplyNames.add(row[1].toString());
                }
            }
        }

        // 4. JTable 및 정렬/필터(TableRowSorter) 설정
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // 5. 상단 필터 패널 (재고명 콤보박스 + 상태 콤보박스)
        nameComboBox = new JComboBox<>(supplyNames.toArray(new String[0]));
        statusComboBox = new JComboBox<>(new String[]{ALL_OPTION, "정상", "부족"});

        nameComboBox.addActionListener(e -> applyFilter());
        statusComboBox.addActionListener(e -> applyFilter());

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(cs.getBeige());
        filterPanel.add(new JLabel("재고명:"));
        filterPanel.add(nameComboBox);
        filterPanel.add(new JLabel("상태:"));
        filterPanel.add(statusComboBox);

        // 6. 하단 막대 그래프 패널 생성 및 테이블 행 선택 리스너 연결
        chartPanel = new StockBarChartPanel();
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateChartFromSelectedRow();
            }
        });

        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(chartPanel, BorderLayout.SOUTH);

        // 초기 화면에서 첫 번째 행이 있으면 자동 선택하여 그래프 표시
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    // 검색 적용 필터
    private void applyFilter() {
        String selectedName = (String) nameComboBox.getSelectedItem();
        String selectedStatus = (String) statusComboBox.getSelectedItem();

        RowFilter<DefaultTableModel, Integer> nameFilter = null;
        if (selectedName != null && !ALL_OPTION.equals(selectedName)) {
            nameFilter = RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(selectedName) + "$", 1);
        }

        RowFilter<DefaultTableModel, Integer> statusFilter = null;
        if (selectedStatus != null && !ALL_OPTION.equals(selectedStatus)) {
            statusFilter = RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(selectedStatus) + "$", 5);
        }

        if (nameFilter != null && statusFilter != null) {
            sorter.setRowFilter(RowFilter.andFilter(java.util.List.of(nameFilter, statusFilter)));
        } else if (nameFilter != null) {
            sorter.setRowFilter(nameFilter);
        } else if (statusFilter != null) {
            sorter.setRowFilter(statusFilter);
        } else {
            sorter.setRowFilter(null);
        }

        // 필터 변경 후 보이는 행이 있으면 첫 번째 행 그래프 표시
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        } else {
            chartPanel.setStockData("조회된 품목 없음", 0, 0, "");
        }
    }

    // 선택된 행의 보유수량/최저수량을 그래프에 반영
    private void updateChartFromSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return;
        }
        // 필터/정렬 상태에서도 정확한 원본 모델 인덱스로 변환
        int modelRow = table.convertRowIndexToModel(viewRow);

        String name = String.valueOf(tableModel.getValueAt(modelRow, 1));
        double stockQty = parseNumber(tableModel.getValueAt(modelRow, 2));
        double minQty = parseNumber(tableModel.getValueAt(modelRow, 3));
        String unit = String.valueOf(tableModel.getValueAt(modelRow, 4));

        chartPanel.setStockData(name, stockQty, minQty, unit);
    }

    private double parseNumber(Object value) {
        if (value == null) return 0;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(value.toString().replaceAll("[^0-9.-]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JTable getTable() {
        return table;
    }

    // 하단 막대 그래프 전용 내부 패널 클래스
    private static class StockBarChartPanel extends JPanel {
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

            // 1. 상단 제목 및 상태 배지 텍스트
            boolean isLow = stockQty < minQty;
            g2.setFont(new Font("맑은 고딕", Font.BOLD, 14));
            g2.setColor(Color.DARK_GRAY);
            String title = supplyName + "  |  상태: " + (isLow ? "부족 (발주 필요)" : "정상");
            g2.drawString(title, 16, 24);

            // 2. 바닥 기준선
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

            // 3. 보유수량 막대 (부족이면 빨간색, 정상은 파란색)
            Color stockColor = isLow ? new Color(220, 76, 62) : new Color(56, 132, 224);
            g2.setColor(stockColor);
            g2.fillRoundRect(stockX, baseY - stockBarH, barWidth, stockBarH, 8, 8);

            // 4. 최저수량 막대 (회색)
            g2.setColor(new Color(145, 155, 170));
            g2.fillRoundRect(minX, baseY - minBarH, barWidth, minBarH, 8, 8);

            // 5. 최저수량 점선 가이드 라인
            int minLineY = baseY - minBarH;
            g2.setColor(new Color(220, 76, 62));
            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5f, 4f}, 0));
            g2.drawLine(leftMargin, minLineY, leftMargin + chartWidth, minLineY);

            // 6. 수치 및 하단 라벨 텍스트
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
}