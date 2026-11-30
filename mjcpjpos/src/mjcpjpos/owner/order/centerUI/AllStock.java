package mjcpjpos.owner.order.centerUI;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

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
import mjcpjpos.owner.order.Stocklogic;
import mjcpjpos.owner.order.TextSettings;

public class AllStock extends JPanel {
    private static final String ALL_OPTION = "전체";

    private final ColorSettings cs = new ColorSettings();
    private final Stocklogic stockl = new Stocklogic();
    private final TextSettings ts = new TextSettings();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JComboBox<String> nameComboBox;
    private final JComboBox<String> statusComboBox;
    private final JComboBox<String> categoryComboBox;
    private final StockBarChartPanel chartPanel;

    public AllStock() {
        setLayout(new BorderLayout());

        // 1. 컬럼명 정의 (0: ID, 1: 재고명, 2: 보유수량, 3: 최저수량, 4: 단위, 5: 상태, 6: 카테고리 7:주문 날짜)
        String[] columns = {"ID", "재고명", "보유수량", "최저수량", "단위", "상태", "카테고리", "최근 주문 날짜"};

        // 2. 모델 생성 및 셀 직접 수정 막기
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // 3. 초기 행 추가 및 콤보박스 옵션 수집
        Set<String> supplyNames = new LinkedHashSet<>();
        supplyNames.add(ALL_OPTION);

        Set<String> categories = new LinkedHashSet<>();
        categories.add(ALL_OPTION);

        for (int i = 1; i <= ts.stockCount(); i++) {
            Object[] row = stockl.getTableRow(i);
            if (row != null && row.length >= 6) {
                tableModel.addRow(row);
                if (row[1] != null) {
                    supplyNames.add(row[1].toString());
                }
                if (row.length >= 7 && row[6] != null && !row[6].toString().isBlank()) {
                    categories.add(row[6].toString());
                }
            }
        }

        // 4. 테이블 및 정렬/필터 설정
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // 5. 상단 필터 콤보박스 패널
        nameComboBox = new JComboBox<>(supplyNames.toArray(new String[0]));
        statusComboBox = new JComboBox<>(new String[]{ALL_OPTION, "정상", "부족"});
        categoryComboBox = new JComboBox<>(categories.toArray(new String[0]));

        nameComboBox.addActionListener(e -> applyFilter());
        statusComboBox.addActionListener(e -> applyFilter());
        categoryComboBox.addActionListener(e -> applyFilter());

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(cs.getBeige());
        filterPanel.add(new JLabel("재고명:"));
        filterPanel.add(nameComboBox);
        filterPanel.add(new JLabel("상태:"));
        filterPanel.add(statusComboBox);
        filterPanel.add(new JLabel("카테고리:"));
        filterPanel.add(categoryComboBox);

        // 그래프 패널 생성 및 표-그래프 연동 설정
        chartPanel = new StockBarChartPanel();
        linkTableAndChart();

        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(chartPanel, BorderLayout.SOUTH);

        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    // 표 행 선택 변경 시 그래프와 동기화
    private void linkTableAndChart() {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncChartWithSelectedRow();
            }
        });
    }

    private void syncChartWithSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);

        String name = String.valueOf(tableModel.getValueAt(modelRow, 1));
        double stockQty = parseNumber(tableModel.getValueAt(modelRow, 2));
        double minQty = parseNumber(tableModel.getValueAt(modelRow, 3));
        String unit = String.valueOf(tableModel.getValueAt(modelRow, 4));

        chartPanel.setStockData(name, stockQty, minQty, unit);
    }

    private void applyFilter() {
        String selectedName = (String) nameComboBox.getSelectedItem();
        String selectedStatus = (String) statusComboBox.getSelectedItem();
        String selectedCategory = (String) categoryComboBox.getSelectedItem();

        List<RowFilter<DefaultTableModel, Integer>> filters = new ArrayList<>();

        if (selectedName != null && !ALL_OPTION.equals(selectedName)) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedName) + "$", 1));
        }

        if (selectedStatus != null && !ALL_OPTION.equals(selectedStatus)) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedStatus) + "$", 5));
        }

        if (selectedCategory != null && !ALL_OPTION.equals(selectedCategory)) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedCategory) + "$", 6));
        }

        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));

        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
            syncChartWithSelectedRow();
        } else {
            chartPanel.clearStockData("조회된 품목 없음");
        }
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

    public StockBarChartPanel getChartPanel() {
        return chartPanel;
    }
}