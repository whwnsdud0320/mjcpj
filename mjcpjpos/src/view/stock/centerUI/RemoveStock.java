package view.stock.centerUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import view.stock.ColorSettings;
import view.stock.RefreshManager;
import view.stock.Refreshable;
import view.stock.Stocklogic;
import view.stock.TextSettings;

public class RemoveStock extends JPanel implements ActionListener, Refreshable {
    private static final String ALL_OPTION = "전체";

    private static final String CMD_UPDATE = "UPDATE_STOCK";
    private static final String CMD_DELETE = "DELETE_STOCK";
    private static final String CMD_CANCEL = "CANCEL_STOCK";

    private final ColorSettings cs = new ColorSettings();
    private final Stocklogic stockl = new Stocklogic();
    private final TextSettings ts = new TextSettings();

    private DefaultTableModel tableModel, tableModel2;
    private JTable table, table2;
    private final TableRowSorter<DefaultTableModel> sorter;

    private final JComboBox<String> nameComboBox;
    private final JComboBox<String> statusComboBox;
    private final JComboBox<String> categoryComboBox;

    private final JButton b1;
    private final JButton b2;
    private final JButton b3;

    private Integer selectedStockId = null;
    private int currentSourceModelRow = -1;

    // DB에서 재고 목록을 불러와 상단 필터·전체 테이블·하단 편집 테이블·버튼 패널을 초기화한다
    public RemoveStock() {
        setLayout(new BorderLayout(0, 8));

        // 1. 상·하단 동일 컬럼명 정의 (0: ID, 1: 재고명, 2: 보유수량, 3: 최저수량, 4: 단위, 5: 상태, 6: 카테고리, 7: 최근 주문 날짜)
        String[] columns = {"ID", "재고명", "보유수량", "최저수량", "단위", "상태", "카테고리", "최근 주문 날짜"};

        // 2. 상단 전체 테이블 모델 (셀 직접 수정 불가)
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // 3. 하단 선택 행 테이블 모델 (재고명, 보유수량, 최저수량, 단위, 카테고리 수정 가능; 상태는 자동 계산)
        tableModel2 = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1 || column == 2 || column == 3 || column == 4 || column == 6;
            }
        };

        // 4. 초기 행 추가 및 콤보박스 옵션 수집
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

        // 5. 상·하단 테이블 및 정렬/필터 설정
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        table2 = new JTable(tableModel2);
        table2.setRowHeight(26);
        table2.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 6. Row 클릭 감지 리스너 추가
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewRow = table.rowAtPoint(e.getPoint());
                if (viewRow != -1) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    handleRowClick(modelRow, e);
                }
            }
        });

        // 7. 상단 필터 콤보박스 패널 (NORTH)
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

        // 8. 하단 선택 행 패널 + 한 줄 버튼 패널 (SOUTH)
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 4));
        JPanel buttonBottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));

        b1 = new JButton(ts.t31());
        b2 = new JButton(ts.t32());
        b3 = new JButton(ts.t15());

        b1.setActionCommand(CMD_UPDATE);
        b2.setActionCommand(CMD_DELETE);
        b3.setActionCommand(CMD_CANCEL);

        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);

        buttonBottomPanel.setBackground(cs.getBeige());
        buttonBottomPanel.add(b1);
        buttonBottomPanel.add(b2);
        buttonBottomPanel.add(b3);

        bottomPanel.setBackground(cs.getBeige());
        bottomPanel.setPreferredSize(new Dimension(0, 120));
        bottomPanel.add(new JScrollPane(table2), BorderLayout.CENTER);
        bottomPanel.add(buttonBottomPanel, BorderLayout.SOUTH);

        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
            int firstModelRow = table.convertRowIndexToModel(0);
            loadRowToBottomTable(firstModelRow);
        }
    }

    // 버튼 명령(수정/삭제/취소)을 판별하여 해당 처리 메서드를 호출한다
    @Override
    public void actionPerformed(ActionEvent ae) {
        String command = ae.getActionCommand();

        if (CMD_UPDATE.equals(command)) {
            updateSelectedStock();
        } else if (CMD_DELETE.equals(command)) {
            deleteSelectedStock();
        } else if (CMD_CANCEL.equals(command)) {
            cancelSelectionAndEdit();
        }
    }

    // 하단 테이블에서 편집된 재고 정보를 DB에 반영하고 상단 테이블 행도 갱신한다
    private void updateSelectedStock() {
        if (table2.isEditing()) {
            table2.getCellEditor().stopCellEditing();
        }

        if (selectedStockId == null || currentSourceModelRow < 0 || tableModel2.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "수정할 물품을 먼저 선택해 주세요.");
            return;
        }

        try {
            Object rawName = tableModel2.getValueAt(0, 1);
            String itemName = (rawName == null) ? "" : rawName.toString().trim();

            if (itemName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "물품명을 입력하세요.");
                return;
            }
            if (itemName.length() > 50) {
                JOptionPane.showMessageDialog(this, "품목명은 50자 이하로 입력하세요.");
                return;
            }

            // [A] 특수문자 검증
            if (Pattern.compile("[^가-힣a-zA-Z0-9\\s\\-]").matcher(itemName).find()) {
                JOptionPane.showMessageDialog(this, "품목명에 특수문자를 사용할 수 없습니다.");
                return;
            }

            for (String[] row : stockl.getAllTableRows()) {
                if (row != null && row.length >= 2 && row[0] != null && row[1] != null) {
                    int existingId = Integer.parseInt(row[0]);
                    if (existingId != selectedStockId && row[1].trim().equalsIgnoreCase(itemName)) {
                        JOptionPane.showMessageDialog(this, "이미 등록되어 있는 품목명입니다.");
                        return;
                    }
                }
            }

            // [B] 보유수량 및 최저수량 검증 (보유수량 0 허용)
            int quantity = Integer.parseInt(String.valueOf(tableModel2.getValueAt(0, 2)).trim());
            if (quantity < 0) {
                JOptionPane.showMessageDialog(this, "보유수량은 0 이상의 숫자를 입력하세요.");
                return;
            }
            int safeStock = Integer.parseInt(String.valueOf(tableModel2.getValueAt(0, 3)).trim());
            if (safeStock <= 0) {
                JOptionPane.showMessageDialog(this, "최저수량은 1 이상의 숫자를 입력하세요.");
                return;
            }

            Object rawUnit = tableModel2.getValueAt(0, 4);
            Object rawCat = tableModel2.getValueAt(0, 6);
            String unit = (rawUnit == null) ? "" : rawUnit.toString().trim();
            String category = (rawCat == null) ? "" : rawCat.toString().trim();
            if (unit.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "단위와 카테고리를 모두 입력하세요.");
                return;
            }
            if (unit.length() > 10) {
                JOptionPane.showMessageDialog(this, "단위는 10자 이하로 입력하세요.");
                return;
            }
            if (category.length() > 20) {
                JOptionPane.showMessageDialog(this, "카테고리는 20자 이하로 입력하세요.");
                return;
            }

            boolean updated = stockl.editStock(selectedStockId, itemName, category, quantity, safeStock, unit);
            if (updated) {
                String newStatus = (quantity > safeStock) ? "정상" : "부족";
                tableModel2.setValueAt(itemName, 0, 1);
                tableModel2.setValueAt(String.valueOf(quantity), 0, 2);
                tableModel2.setValueAt(String.valueOf(safeStock), 0, 3);
                tableModel2.setValueAt(unit, 0, 4);
                tableModel2.setValueAt(newStatus, 0, 5);
                tableModel2.setValueAt(category, 0, 6);
                for (int col = 0; col < tableModel2.getColumnCount(); col++) {
                    tableModel.setValueAt(tableModel2.getValueAt(0, col), currentSourceModelRow, col);
                }
                RefreshManager.refresh();
                JOptionPane.showMessageDialog(this, "수정 사항이 DB에 반영되었습니다.");
            } else {
                JOptionPane.showMessageDialog(this, "DB 수정에 실패했습니다.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "보유수량과 최저수량은 숫자로 입력해 주세요.");
        }
    }

    // 선택된 재고를 DB에서 삭제하고 상단 테이블에서 해당 행을 제거한다
    private void deleteSelectedStock() {
        if (table2.isEditing()) {
            table2.getCellEditor().stopCellEditing();
        }

        if (selectedStockId == null || currentSourceModelRow < 0 || tableModel2.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "제거할 물품을 먼저 선택해 주세요.");
            return;
        }

        String itemName = String.valueOf(tableModel2.getValueAt(0, 1));

        if (stockl.isUsedInRecipe(selectedStockId)) {
            JOptionPane.showMessageDialog(this,
                    "[" + itemName + "] 품목은 레시피에서 사용 중이므로 삭제할 수 없습니다.\n레시피에서 먼저 제거해 주세요.",
                    "삭제 불가",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "[" + itemName + "] 물품을 DB에서 삭제하시겠습니까?",
                "물품 제거",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean deleted = stockl.deleteStock(selectedStockId);
        if (deleted) {
            tableModel.removeRow(currentSourceModelRow);
            tableModel2.setRowCount(0);
            selectedStockId = null;
            currentSourceModelRow = -1;
            table.clearSelection();
            RefreshManager.refresh();
            JOptionPane.showMessageDialog(this, "물품이 DB에서 제거되었습니다.");
        } else {
            JOptionPane.showMessageDialog(this, "DB 삭제에 실패했습니다.");
        }
    }

    // 테이블 선택 및 하단 편집 내용을 취소하고 초기 상태로 되돌린다
    private void cancelSelectionAndEdit() {
        if (table2.isEditing()) {
            table2.getCellEditor().cancelCellEditing();
        }
        table.clearSelection();
        tableModel2.setRowCount(0);
        selectedStockId = null;
        currentSourceModelRow = -1;
    }

    // 상단 테이블의 지정 행 데이터를 하단 편집 테이블에 복사하고 선택 ID를 저장한다
    private void loadRowToBottomTable(int modelRow) {
        currentSourceModelRow = modelRow;

        Object[] rowData = new Object[tableModel.getColumnCount()];
        for (int col = 0; col < tableModel.getColumnCount(); col++) {
            rowData[col] = tableModel.getValueAt(modelRow, col);
        }

        selectedStockId = parseStockId(rowData[0]);

        tableModel2.setRowCount(0);
        tableModel2.addRow(rowData);
    }

    // 테이블 셀의 ID 값을 Integer로 파싱하며 null이나 오류 시 null을 반환한다
    private Integer parseStockId(Object idObj) {
        if (idObj == null) return null;
        try {
            return Integer.parseInt(idObj.toString().trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    // 콤보박스에서 선택된 조건으로 상단 테이블을 필터링하고 첫 행을 하단에 로드한다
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
            int firstModelRow = table.convertRowIndexToModel(0);
            loadRowToBottomTable(firstModelRow);
        } else {
            selectedStockId = null;
            currentSourceModelRow = -1;
            tableModel2.setRowCount(0);
        }
    }

    // 현재 하단 테이블에서 선택된 재고의 ID를 반환한다
    public Integer getSelectedStockId() {
        return selectedStockId;
    }

    // 상단 전체 재고 테이블의 DefaultTableModel을 반환한다
    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    // 상단 재고 목록을 표시하는 JTable 인스턴스를 반환한다
    public JTable getTable() {
        return table;
    }

    // 상단 테이블 행 클릭 시 해당 행을 하단 편집 테이블에 로드하고 로그를 출력한다
    private void handleRowClick(int modelRow, MouseEvent e) {
        loadRowToBottomTable(modelRow);

        System.out.println("선택된 모델 행: " + modelRow
                + " | ID: " + tableModel.getValueAt(modelRow, 0)
                + " | 재고명: " + tableModel.getValueAt(modelRow, 1)
                + " | 보유수량: " + tableModel.getValueAt(modelRow, 2)
                + " | 단위: " + tableModel.getValueAt(modelRow, 4));
    }

    // DB에서 최신 재고 데이터를 다시 불러와 테이블·콤보박스·선택 상태를 초기화한다 (기존 필터 선택 유지)
    @Override
    public void refresh() {
        String prevName = (String) nameComboBox.getSelectedItem();
        String prevCat = (String) categoryComboBox.getSelectedItem();

        tableModel.setRowCount(0);
        tableModel2.setRowCount(0);
        selectedStockId = null;
        currentSourceModelRow = -1;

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
