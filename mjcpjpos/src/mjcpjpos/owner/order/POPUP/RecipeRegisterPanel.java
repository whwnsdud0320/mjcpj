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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import mjcpjpos.owner.order.TextSettings;

public class RecipeRegisterPanel extends JPanel implements ActionListener {
    private static final String ADD_ROW_CMD = "ADD_RECIPE_ROW";

    private final TextSettings ts;
    private final List<JTextField> recipeFields = new ArrayList<>();
    private JTextField recipeNameField;

    public RecipeRegisterPanel(TextSettings ts) {
        this.ts = ts;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        initHeader();
    }

    private void initHeader() {
        JLabel l4 = new JLabel(ts.t22());
        recipeNameField = new JTextField(15);
        l4.setAlignmentX(Component.CENTER_ALIGNMENT);
        recipeNameField.setMaximumSize(new Dimension(300, 28));
        recipeNameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(l4);
        add(recipeNameField);
        add(Box.createVerticalStrut(5));

        JButton addBtn = new JButton(ts.t18());
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.setActionCommand(ADD_ROW_CMD);
        addBtn.addActionListener(this);
        add(addBtn);

        add(Box.createVerticalStrut(10));
    }

    public void resetPanel() {
        removeAll();
        recipeFields.clear();
        initHeader();
        revalidate();
        repaint();
    }

    public List<JTextField> getRecipeFields() {
        return recipeFields;
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ADD_ROW_CMD.equals(ae.getActionCommand())) {
            int rowIndex = recipeFields.size() + 1;

            JLabel numLabel = new JLabel(rowIndex + ". ");
            JTextField newField = new JTextField(20);
            newField.setMaximumSize(new Dimension(300, 28));
            recipeFields.add(newField);

            Box rowBox = Box.createHorizontalBox();
            rowBox.setAlignmentX(Component.CENTER_ALIGNMENT);
            rowBox.add(numLabel);
            rowBox.add(newField);

            add(rowBox);
            add(Box.createVerticalStrut(5));
            revalidate();
            repaint();
        }
    }
}
