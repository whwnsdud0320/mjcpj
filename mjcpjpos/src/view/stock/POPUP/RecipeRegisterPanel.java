package view.stock.POPUP;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import view.stock.RecipeLogic;
import view.stock.RefreshManager;
import view.stock.TextSettings;

public class RecipeRegisterPanel extends JPanel implements ActionListener {
    private static final String ADD_ROW_CMD = "ADD_RECIPE_ROW";
    private static final String SAVE_RECIPE_CMD = "SAVE_RECIPE";

    private final TextSettings ts;
    private final RecipeLogic recipeLogic = new RecipeLogic();
    // 각 원소: [물품이름 콤보박스, 개수 필드, 수량 필드]
    private static class IngredientRow {
        final JComboBox<String> nameCombo;
        final JTextField countField;
        final JTextField qtyField;

        IngredientRow(JComboBox<String> nameCombo, JTextField countField, JTextField qtyField) {
            this.nameCombo = nameCombo;
            this.countField = countField;
            this.qtyField = qtyField;
        }
    }

    private final List<IngredientRow> ingredientRows = new ArrayList<>();

    private JComboBox<String> menuNameCombo;
    private JPanel rowsContainer;

    // 텍스트 설정을 주입받아 패널 레이아웃과 헤더를 초기화하는 생성자
    public RecipeRegisterPanel(TextSettings ts) {
        this.ts = ts;
        setLayout(new BorderLayout());
        initHeader();
    }

    // 메뉴명 입력 필드와 재료 행 추가·저장 버튼, 스크롤 가능한 재료 행 영역을 패널에 배치하는 메서드
    private void initHeader() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        // 1. 메뉴명 (MENU.MENU_NAME 중 RECIPE 미등록 메뉴만 표시)
        JLabel nameLabel = new JLabel(ts.t22());
        menuNameCombo = new JComboBox<>();
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuNameCombo.setMaximumSize(new Dimension(300, 28));
        menuNameCombo.setAlignmentX(Component.CENTER_ALIGNMENT);
        refreshMenuList();

        topPanel.add(nameLabel);
        topPanel.add(menuNameCombo);
        topPanel.add(Box.createVerticalStrut(8));

        // 2. 재료 입력 줄 추가 버튼 & 저장 버튼 (메뉴명 아래 가로 배치)
        JButton addBtn = new JButton(ts.t18());
        addBtn.setActionCommand(ADD_ROW_CMD);
        addBtn.addActionListener(this);

        JButton saveBtn = new JButton(ts.t16());
        saveBtn.setActionCommand(SAVE_RECIPE_CMD);
        saveBtn.addActionListener(this);

        Box btnBox = Box.createHorizontalBox();
        btnBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBox.add(addBtn);
        btnBox.add(Box.createHorizontalStrut(10));
        btnBox.add(saveBtn);
        topPanel.add(btnBox);
        topPanel.add(Box.createVerticalStrut(10));

        // 3. 재료 행 컬럼 헤더
        Box colHeader = Box.createHorizontalBox();
        colHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        colHeader.add(Box.createHorizontalStrut(28));
        colHeader.add(makeHeaderLabel("물품이름", 140));
        colHeader.add(Box.createHorizontalStrut(5));
        colHeader.add(makeHeaderLabel("개수", 55));
        colHeader.add(Box.createHorizontalStrut(5));
        colHeader.add(makeHeaderLabel("수량", 75));
        colHeader.add(Box.createHorizontalStrut(5));
        colHeader.add(makeHeaderLabel("단위", 55));
        topPanel.add(colHeader);
        topPanel.add(Box.createVerticalStrut(3));

        rowsContainer = new JPanel();
        rowsContainer.setLayout(new BoxLayout(rowsContainer, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(rowsContainer);
        scrollPane.setBorder(null);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    // 지정한 너비와 텍스트를 가진 고정 크기 열 헤더 레이블을 생성하는 메서드
    private JLabel makeHeaderLabel(String text, int width) {
        JLabel lbl = new JLabel(text);
        lbl.setPreferredSize(new Dimension(width, 20));
        lbl.setMaximumSize(new Dimension(width, 20));
        return lbl;
    }

    // MENU 테이블에서 RECIPE 미등록 메뉴명 목록을 다시 불러와 콤보박스를 갱신하는 메서드
    public void refreshMenuList() {
        if (menuNameCombo == null) {
            return;
        }
        List<String> unregisteredMenus = recipeLogic.loadUnregisteredMenuNames();
        menuNameCombo.setModel(new DefaultComboBoxModel<>(unregisteredMenus.toArray(new String[0])));
    }

    // 패널의 모든 컴포넌트와 재료 행 목록을 초기화하고 헤더를 다시 그리는 메서드
    public void resetPanel() {
        removeAll();
        ingredientRows.clear();
        initHeader();
        revalidate();
        repaint();
    }

    // 입력값을 검증한 뒤 레시피(메뉴명·재료)를 DB에 저장하는 메서드 (정가·카테고리는 기존 MENU 테이블 값 유지)
    private void handleSaveRecipe() {
        Object selectedMenu = menuNameCombo.getSelectedItem();
        String menuName = (selectedMenu == null) ? "" : selectedMenu.toString().trim();
        if (menuName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "등록할 메뉴명을 선택해 주세요.");
            return;
        }

        List<String> inputs = new ArrayList<>();
        Set<String> seenIngredients = new HashSet<>();
        for (IngredientRow row : ingredientRows) {
            Object selectedItem = row.nameCombo.getSelectedItem();
            String name = (selectedItem == null) ? "" : selectedItem.toString().trim();
            String countStr = row.countField.getText().trim();
            String qtyStr = row.qtyField.getText().trim();

            if (name.isEmpty()) continue;

            if (!seenIngredients.add(name.toLowerCase())) {
                JOptionPane.showMessageDialog(this, "동일한 재료가 중복 선택되었습니다: " + name);
                return;
            }

            // [C] count 파싱 및 검증
            int count;
            try {
                count = Integer.parseInt(countStr.isEmpty() ? "1" : countStr);
                if (count <= 0) {
                    JOptionPane.showMessageDialog(this, "개수는 1 이상의 정수를 입력하세요: " + name);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "개수는 정수로 입력해 주세요: " + name);
                return;
            }

            // [D] qty 파싱 및 검증 (DB USE_AMOUNT가 INT이므로 반올림 1 이상 필요)
            double qty;
            try {
                qty = Double.parseDouble(qtyStr.isEmpty() ? "1" : qtyStr);
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(this, "수량은 0보다 큰 값을 입력하세요: " + name);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "수량은 숫자로 입력해 주세요: " + name);
                return;
            }

            long totalAmount = Math.round(count * qty);
            if (totalAmount <= 0) {
                JOptionPane.showMessageDialog(this, "총 사용량(개수 × 수량)은 반올림 기준 1 이상이어야 합니다: " + name);
                return;
            }

            inputs.add(name + ":" + totalAmount);
        }

        if (inputs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "재료 항목을 하나 이상 추가해 주세요.");
            return;
        }

        boolean saved = recipeLogic.saveRecipe(menuName, inputs);
        if (saved) {
            RefreshManager.refresh();
            JOptionPane.showMessageDialog(this, "레시피가 DB에 저장되었습니다.");
            resetPanel();
        } else {
            JOptionPane.showMessageDialog(this, "레시피 저장에 실패했습니다. STOCK 테이블에 등록된 재고명인지 확인해 주세요.");
        }
    }

    // 버튼 클릭 이벤트를 처리하여 재료 행 추가 또는 레시피 저장을 실행하는 메서드
    @Override
    public void actionPerformed(ActionEvent ae) {
        String cmd = ae.getActionCommand();

        if (ADD_ROW_CMD.equals(cmd)) {
            Map<String, String> stockUnits = recipeLogic.loadStockItemUnits();
            if (stockUnits.isEmpty()) {
                JOptionPane.showMessageDialog(this, "STOCK 테이블에 등록된 물품이 없습니다.");
                return;
            }

            int rowIndex = ingredientRows.size() + 1;

            JComboBox<String> nameCombo = new JComboBox<>(stockUnits.keySet().toArray(new String[0]));
            nameCombo.setPreferredSize(new Dimension(140, 28));
            nameCombo.setMaximumSize(new Dimension(140, 28));

            JTextField countField = new JTextField("1");
            countField.setPreferredSize(new Dimension(55, 28));
            countField.setMaximumSize(new Dimension(55, 28));

            JTextField qtyField = new JTextField("1");
            qtyField.setPreferredSize(new Dimension(75, 28));
            qtyField.setMaximumSize(new Dimension(75, 28));

            Object initialItem = nameCombo.getSelectedItem();
            String initialUnit = (initialItem == null) ? "" : stockUnits.getOrDefault(initialItem.toString(), "");
            JLabel unitLabel = new JLabel(initialUnit);
            unitLabel.setPreferredSize(new Dimension(55, 28));
            unitLabel.setMaximumSize(new Dimension(55, 28));

            nameCombo.addActionListener(e -> {
                Object selected = nameCombo.getSelectedItem();
                String unit = (selected == null) ? "" : stockUnits.getOrDefault(selected.toString(), "");
                unitLabel.setText(unit);
            });

            ingredientRows.add(new IngredientRow(nameCombo, countField, qtyField));

            Box rowBox = Box.createHorizontalBox();
            rowBox.setAlignmentX(Component.CENTER_ALIGNMENT);
            rowBox.add(new JLabel(rowIndex + ". "));
            rowBox.add(nameCombo);
            rowBox.add(Box.createHorizontalStrut(5));
            rowBox.add(countField);
            rowBox.add(Box.createHorizontalStrut(5));
            rowBox.add(qtyField);
            rowBox.add(Box.createHorizontalStrut(5));
            rowBox.add(unitLabel);

            rowsContainer.add(rowBox);
            rowsContainer.add(Box.createVerticalStrut(5));
            rowsContainer.revalidate();
            rowsContainer.repaint();
            revalidate();
            repaint();
        } else if (SAVE_RECIPE_CMD.equals(cmd)) {
            handleSaveRecipe();
        }
    }
}
