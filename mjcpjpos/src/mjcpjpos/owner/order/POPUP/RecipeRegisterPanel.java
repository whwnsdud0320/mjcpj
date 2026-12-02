package mjcpjpos.owner.order.POPUP;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import mjcpjpos.owner.order.RecipeLogic;
import mjcpjpos.owner.order.TextSettings;

public class RecipeRegisterPanel extends JPanel implements ActionListener {
    private static final String ADD_ROW_CMD = "ADD_RECIPE_ROW";
    private static final String SAVE_RECIPE_CMD = "SAVE_RECIPE";

    private final TextSettings ts;
    private final RecipeLogic recipeLogic = new RecipeLogic();
    // 각 원소: [물품이름 필드, 개수 필드, 수량 필드]
    private final List<JTextField[]> ingredientRows = new ArrayList<>();

    private JTextField recipeNameField;
    private JTextField priceField;
    private JComboBox<String> categoryCombo;

    // 텍스트 설정을 주입받아 패널 레이아웃과 헤더를 초기화하는 생성자
    public RecipeRegisterPanel(TextSettings ts) {
        this.ts = ts;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        initHeader();
    }

    // 메뉴명·정가·카테고리 입력 필드와 재료 행 추가·저장 버튼을 패널에 배치하는 메서드
    private void initHeader() {
        // 1. 메뉴명 (MENU.MENU)
        JLabel nameLabel = new JLabel(ts.t22());
        recipeNameField = new JTextField(15);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        recipeNameField.setMaximumSize(new Dimension(300, 28));
        recipeNameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(nameLabel);
        add(recipeNameField);
        add(Box.createVerticalStrut(5));

        // 2. 정가 (MENU.PRICE)
        JLabel priceLabel = new JLabel("메뉴 정가 (원)");
        priceField = new JTextField("0", 15);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        priceField.setMaximumSize(new Dimension(300, 28));
        priceField.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(priceLabel);
        add(priceField);
        add(Box.createVerticalStrut(5));

        // 3. 카테고리 (MENU.CATEGORY: 커피/논커피/디저트)
        JLabel categoryLabel = new JLabel("카테고리");
        categoryCombo = new JComboBox<>(new String[]{"커피", "논커피", "디저트"});
        categoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        categoryCombo.setMaximumSize(new Dimension(300, 28));
        categoryCombo.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(categoryLabel);
        add(categoryCombo);
        add(Box.createVerticalStrut(8));

        // 4. 재료 행 컬럼 헤더
        Box colHeader = Box.createHorizontalBox();
        colHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        colHeader.add(Box.createHorizontalStrut(28));
        colHeader.add(makeHeaderLabel("물품이름", 140));
        colHeader.add(Box.createHorizontalStrut(5));
        colHeader.add(makeHeaderLabel("개수", 55));
        colHeader.add(Box.createHorizontalStrut(5));
        colHeader.add(makeHeaderLabel("수량", 75));
        add(colHeader);
        add(Box.createVerticalStrut(3));

        // 5. 재료 입력 줄 추가 버튼 & 저장 버튼
        JButton addBtn = new JButton(ts.t18());
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.setActionCommand(ADD_ROW_CMD);
        addBtn.addActionListener(this);
        add(addBtn);

        add(Box.createVerticalStrut(5));

        JButton saveBtn = new JButton(ts.t16());
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.setActionCommand(SAVE_RECIPE_CMD);
        saveBtn.addActionListener(this);
        add(saveBtn);

        add(Box.createVerticalStrut(8));
    }

    // 지정한 너비와 텍스트를 가진 고정 크기 열 헤더 레이블을 생성하는 메서드
    private JLabel makeHeaderLabel(String text, int width) {
        JLabel lbl = new JLabel(text);
        lbl.setPreferredSize(new Dimension(width, 20));
        lbl.setMaximumSize(new Dimension(width, 20));
        return lbl;
    }

    // 패널의 모든 컴포넌트와 재료 행 목록을 초기화하고 헤더를 다시 그리는 메서드
    public void resetPanel() {
        removeAll();
        ingredientRows.clear();
        initHeader();
        revalidate();
        repaint();
    }

    // 입력값을 검증한 뒤 레시피(메뉴명·정가·카테고리·재료)를 DB에 저장하는 메서드
    private void handleSaveRecipe() {
        String menuName = recipeNameField.getText().trim();
        if (menuName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "메뉴명을 입력해 주세요.");
            return;
        }

        int price;
        try {
            price = Integer.parseInt(priceField.getText().trim());
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "정가는 0원 이상으로 입력해 주세요.");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "메뉴 정가는 숫자로 입력해 주세요.");
            return;
        }

        String category = (String) categoryCombo.getSelectedItem();

        List<String> inputs = new ArrayList<>();
        for (JTextField[] row : ingredientRows) {
            String name = row[0].getText().trim();
            String countStr = row[1].getText().trim();
            String qtyStr = row[2].getText().trim();

            if (name.isEmpty()) continue;

            int count;
            double qty;
            try {
                count = Integer.parseInt(countStr.isEmpty() ? "1" : countStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "개수는 정수로 입력해 주세요: " + name);
                return;
            }
            try {
                qty = Double.parseDouble(qtyStr.isEmpty() ? "1" : qtyStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "수량은 숫자로 입력해 주세요: " + name);
                return;
            }

            inputs.add(name + ":" + (count * qty));
        }

        if (inputs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "재료 항목을 하나 이상 입력해 주세요.");
            return;
        }

        boolean saved = recipeLogic.saveRecipe(menuName, price, category, inputs);
        if (saved) {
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
            int rowIndex = ingredientRows.size() + 1;

            JTextField nameField = new JTextField();
            nameField.setPreferredSize(new Dimension(140, 28));
            nameField.setMaximumSize(new Dimension(140, 28));

            JTextField countField = new JTextField("1");
            countField.setPreferredSize(new Dimension(55, 28));
            countField.setMaximumSize(new Dimension(55, 28));

            JTextField qtyField = new JTextField("1");
            qtyField.setPreferredSize(new Dimension(75, 28));
            qtyField.setMaximumSize(new Dimension(75, 28));

            ingredientRows.add(new JTextField[]{nameField, countField, qtyField});

            Box rowBox = Box.createHorizontalBox();
            rowBox.setAlignmentX(Component.CENTER_ALIGNMENT);
            rowBox.add(new JLabel(rowIndex + ". "));
            rowBox.add(nameField);
            rowBox.add(Box.createHorizontalStrut(5));
            rowBox.add(countField);
            rowBox.add(Box.createHorizontalStrut(5));
            rowBox.add(qtyField);

            add(rowBox);
            add(Box.createVerticalStrut(5));
            revalidate();
            repaint();
        } else if (SAVE_RECIPE_CMD.equals(cmd)) {
            handleSaveRecipe();
        }
    }
}