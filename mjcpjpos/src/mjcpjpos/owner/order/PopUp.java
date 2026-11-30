package mjcpjpos.owner.order;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import mjcpjpos.owner.order.POPUP.RecipeDeletePanel;
import mjcpjpos.owner.order.POPUP.RecipeRegisterPanel;
import mjcpjpos.owner.order.POPUP.StockCartState;
import mjcpjpos.owner.order.POPUP.StockDeletePanel;
import mjcpjpos.owner.order.POPUP.StockRegisterPanel;

public class PopUp extends JDialog implements ActionListener {
    private static List<String> savedFood = new ArrayList<>();
    private static List<Integer> savedCount = new ArrayList<>();
    private static List<String> savedG = new ArrayList<>();
    private static List<String> savedCategory = new ArrayList<>();
    private static List<Integer> savedlCount = new ArrayList<>();

    private final TextSettings ts = new TextSettings();
    private final ColorSettings cs = new ColorSettings();
    private final Stocklogic stockl = new Stocklogic();
    private final StockCartState cartState = new StockCartState();

    private final StockRegisterPanel stockRegisterPanel;
    private final StockDeletePanel stockDeletePanel;
    private final RecipeRegisterPanel recipeRegisterPanel;
    private final RecipeDeletePanel recipeDeletePanel;

    PopUp(JFrame parent, String title, boolean mode, String msg) {
        super(parent, title, mode);

        setSize(900, 450);
        setLayout(new BorderLayout());
        setBackground(cs.getBeige());

        restoreSavedItemsToCart();

        stockDeletePanel = new StockDeletePanel(ts, cartState);
        stockRegisterPanel = new StockRegisterPanel(ts, stockl, cartState, stockDeletePanel::refreshList);
        recipeRegisterPanel = new RecipeRegisterPanel(ts);
        recipeDeletePanel = new RecipeDeletePanel();

        JTabbedPane tbp = new JTabbedPane();
        tbp.addTab(ts.t8(), stockRegisterPanel);
        tbp.addTab(ts.t9(), stockDeletePanel);
        tbp.addTab(ts.t10(), recipeRegisterPanel);
        tbp.addTab(ts.t11(), recipeDeletePanel);

        add(tbp, BorderLayout.CENTER);

        JPanel p5 = new JPanel();
        JButton b1 = new JButton(ts.t15());
        JButton b2 = new JButton(ts.t16());
        JButton b3 = new JButton(ts.t17());

        b1.addActionListener(this);
        b2.addActionListener(this);
        b3.addActionListener(this);

        p5.add(b1);
        p5.add(b2);
        p5.add(b3);
        add(p5, BorderLayout.SOUTH);
    }

    private void restoreSavedItemsToCart() {
        for (int i = 0; i < savedFood.size(); i++) {
            String itemName = savedFood.get(i);
            int qty = (i < savedCount.size()) ? savedCount.get(i) : 0;
            String unit = (i < savedG.size()) ? savedG.get(i) : "";
            String cat = (i < savedCategory.size()) ? savedCategory.get(i) : "";
            int lc = (i < savedlCount.size()) ? savedlCount.get(i) : 0;
            cartState.addItem(itemName, qty, unit, cat, lc);
        }
    }

    private void saveArraysAndClose() {
        savedFood = new ArrayList<>(cartState.getFood());
        savedCount = new ArrayList<>(cartState.getCount());
        savedG = new ArrayList<>(cartState.getG());
        savedCategory = new ArrayList<>(cartState.getCategory());
        savedlCount = new ArrayList<>(cartState.getLCount());
        dispose();
    }

    public static String getSavedFood(int i) {
        return savedFood.get(i);
    }

    public static int getSavedCount(int i) {
        return savedCount.get(i);
    }

    public static String getSavedG(int i) {
        return savedG.get(i);
    }

    public static String getSavedCategory(int i) {
        return savedCategory.get(i);
    }

    public static int getSavedFoodCount() {
        return savedFood.size();
    }
    
    public static int getSavedlCount(int i) {
    	return savedlCount.get(i);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        String s = ae.getActionCommand();
        if (s.equals(ts.t15())) {
            dispose();
        } else if (s.equals(ts.t16())) {
            saveArraysAndClose();
        } else if (s.equals(ts.t17())) {
            stockRegisterPanel.clearInputs();
            recipeRegisterPanel.resetPanel();
            recipeDeletePanel.refreshList();
        }
    }
}
