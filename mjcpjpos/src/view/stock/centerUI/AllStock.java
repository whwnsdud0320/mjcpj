package view.stock.centerUI;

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

import view.stock.ColorSettings;
import view.stock.Refreshable;
import view.stock.Stocklogic;
import view.stock.TextSettings;

public class AllStock extends JPanel implements Refreshable {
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

    // DB에서 재고 데이터를 불러와 테이블·필터·차트를 초기화하고 화면에 배치한다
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

        for (String[] row : stockl.getAllTableRows()) {
            if (row != null && row.length >= 6) {
                tableModel.addRow(row);
                if (row[1] != null) {
                    supplyNames.add(row[1]);
                }
                if (row.length >= 7 && row[6] != null && !row[6].isBlank()) {
                    categories.add(row[6]);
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
        } else {
            chartPanel.clearStockData("조회된 품목 없음");
        }
    }

    // 테이블 행 선택 변경 시 차트를 자동으로 동기화하는 리스너를 등록한다
    private void linkTableAndChart() {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncChartWithSelectedRow();
            }
        });
    }

    // 현재 선택된 테이블 행의 재고 정보를 읽어 차트 패널에 반영한다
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

    // 콤보박스에서 선택된 재고명·상태·카테고리 조건으로 테이블 행을 필터링한다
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

    // 테이블 셀 값을 double 숫자로 변환하며 null이나 파싱 오류 시 0을 반환한다
    private double parseNumber(Object value) {
        if (value == null) return 0;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(value.toString().replaceAll("[^0-9.-]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // 재고 테이블의 DefaultTableModel을 반환한다
    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    // 재고 목록을 표시하는 JTable 인스턴스를 반환한다
    public JTable getTable() {
        return table;
    }

    // 재고 막대 차트 패널 인스턴스를 반환한다
    public StockBarChartPanel getChartPanel() {
        return chartPanel;
    }

    // DB에서 최신 재고 데이터를 다시 불러와 테이블과 콤보박스를 갱신한다 (기존 필터 선택 유지)
    @Override
    public void refresh() {
        String prevName = (String) nameComboBox.getSelectedItem();
        String prevCat = (String) categoryComboBox.getSelectedItem();

        tableModel.setRowCount(0);

        LinkedHashSet<String> supplyNames = new LinkedHashSet<>();
        supplyNames.add(ALL_OPTION);
        LinkedHashSet<String> categories = new LinkedHashSet<>();
        categories.add(ALL_OPTION);

        for (String[] row : stockl.getAllTableRows()) {
            if (row != null && row.length >= 6) {
                tableModel.addRow(row);
                if (row[1] != null) supplyNames.add(row[1]);
                if (row.length >= 7 && row[6] != null && !row[6].isBlank()) {
                    categories.add(row[6]);
                }
            }
        }

        nameComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(supplyNames.toArray(new String[0])));
        categoryComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(categories.toArray(new String[0])));

        if (prevName != null && supplyNames.contains(prevName)) {
            nameComboBox.setSelectedItem(prevName);
        }
        if (prevCat != null && categories.contains(prevCat)) {
            categoryComboBox.setSelectedItem(prevCat);
        }

        applyFilter();
    }
}