package mjcpjpos.owner.order.POPUP;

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
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;

public class RecipeDeletePanel extends JPanel implements ActionListener {
    private static final String DELETE_RECIPE_CMD = "DELETE_SELECTED_RECIPE";

    private final List<String> recipes = new ArrayList<>();
    private final List<JRadioButton> radioList = new ArrayList<>();

    public RecipeDeletePanel() {
        refreshList();
    }

    public void setRecipes(List<String> items) {
        recipes.clear();
        if (items != null) {
            recipes.addAll(items);
        }
        refreshList();
    }

    public void refreshList() {
        removeAll();
        setLayout(new BorderLayout());
        radioList.clear();

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton deleteBtn = new JButton("레시피 삭제");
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

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (DELETE_RECIPE_CMD.equals(ae.getActionCommand())) {
            for (int i = radioList.size() - 1; i >= 0; i--) {
                if (radioList.get(i).isSelected()) {
                    recipes.remove(i);
                }
            }
            refreshList();
        }
    }
}
