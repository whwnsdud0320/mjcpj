package view.stock.POPUP;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;

import view.stock.RecipeLogic;
import view.stock.RefreshManager;
import view.stock.TextSettings;

public class RecipeDeletePanel extends JPanel implements ActionListener {
    private static final String DELETE_RECIPE_CMD = "DELETE_SELECTED_RECIPE";

    private final TextSettings ts = new TextSettings();
    private final RecipeLogic recipeLogic = new RecipeLogic();
    private final List<String> recipes = new ArrayList<>();
    private final List<JRadioButton> radioList = new ArrayList<>();

    // DB에서 레시피 목록을 불러와 패널을 초기화하는 생성자
    public RecipeDeletePanel() {
        loadFromDB();
    }

    // DB에서 최신 레시피 이름 목록을 불러와 화면 목록을 갱신하는 메서드
    public void loadFromDB() {
        recipes.clear();
        recipes.addAll(recipeLogic.loadRecipeNames());
        refreshList();
    }

    // 외부에서 전달받은 레시피 이름 목록으로 내부 목록을 교체하고 화면을 갱신하는 메서드
    public void setRecipes(List<String> items) {
        recipes.clear();
        if (items != null) {
            recipes.addAll(items);
        }
        refreshList();
    }

    // 패널을 초기화하고 레시피 목록을 라디오 버튼 형태로 다시 렌더링하는 메서드
    public void refreshList() {
        removeAll();
        setLayout(new BorderLayout());
        radioList.clear();

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton deleteBtn = new JButton(ts.t35());
        deleteBtn.setActionCommand(DELETE_RECIPE_CMD);
        deleteBtn.addActionListener(this);
        topPanel.add(deleteBtn);
        add(topPanel, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        for (int i = 0; i < recipes.size(); i++) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

            // ButtonGroup을 묶지 않아 여러 라디오 버튼을 중복 선택 가능
            JRadioButton rb = new JRadioButton(recipes.get(i));
            radioList.add(rb);
            rowPanel.add(rb);
            rowPanel.add(new JLabel("항목 #" + (i + 1)));

            listPanel.add(rowPanel);
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    // 삭제 버튼 클릭 시 선택된 레시피를 확인 후 DB에서 삭제하고 목록을 갱신하는 메서드
    @Override
    public void actionPerformed(ActionEvent ae) {
        if (DELETE_RECIPE_CMD.equals(ae.getActionCommand())) {
            List<String> selectedNames = new ArrayList<>();
            for (int i = 0; i < radioList.size(); i++) {
                if (radioList.get(i).isSelected()) {
                    selectedNames.add(recipes.get(i));
                }
            }

            if (selectedNames.isEmpty()) {
                JOptionPane.showMessageDialog(this, "삭제할 레시피를 하나 이상 선택해 주세요.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "선택한 " + selectedNames.size() + "개 레시피를 DB에서 삭제하시겠습니까?",
                    "레시피 삭제",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            boolean deleted = recipeLogic.deleteRecipes(selectedNames);
            if (deleted) {
                RefreshManager.refresh();
                JOptionPane.showMessageDialog(this, "선택한 레시피가 삭제되었습니다.");
                loadFromDB();
            } else {
                JOptionPane.showMessageDialog(this, "DB에서 레시피 삭제에 실패했습니다.");
            }
        }
    }
}
