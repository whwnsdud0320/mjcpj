package view.stock;

import java.awt.BorderLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import view.stock.POPUP.RecipeDeletePanel;
import view.stock.POPUP.RecipeRegisterPanel;
import view.stock.POPUP.StockCartState;
import view.stock.POPUP.StockDeletePanel;
import view.stock.POPUP.StockRegisterPanel;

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
    private final JTabbedPane tbp;

    // 발주 관련 팝업 다이얼로그를 초기화하고 지정한 탭을 선택한 상태로 구성한다
    PopUp(JFrame parent, String title, boolean mode, String msg, int initialTab) {
        this((Window) parent, title, mode, msg, initialTab);
    }

    PopUp(Window parent, String title, boolean mode, String msg, int initialTab) {
        super(parent, title, mode ? ModalityType.APPLICATION_MODAL : ModalityType.MODELESS);

        setSize(900, 450);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        setBackground(cs.getBeige());
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cancelAndClose();
            }
        });

        restoreSavedItemsToCart();

        stockDeletePanel = new StockDeletePanel(ts, cartState);
        stockRegisterPanel = new StockRegisterPanel(ts, stockl, cartState, stockDeletePanel::refreshList);
        recipeRegisterPanel = new RecipeRegisterPanel(ts);
        recipeDeletePanel = new RecipeDeletePanel();

        tbp = new JTabbedPane();
        tbp.addTab(ts.t8(),  stockRegisterPanel);   // 탭 0: 물품 장바구니 등록
        tbp.addTab(ts.t9(),  stockDeletePanel);      // 탭 1: 장바구니 물품 삭제
        tbp.addTab(ts.t10(), recipeRegisterPanel);   // 탭 2: 레시피 등록
        tbp.addTab(ts.t11(), recipeDeletePanel);     // 탭 3: 레시피 삭제
        int safeTab = (initialTab >= 0 && initialTab < tbp.getTabCount()) ? initialTab : 0;
        tbp.setSelectedIndex(safeTab);
        tbp.addChangeListener(e -> {
            int idx = tbp.getSelectedIndex();
            if (idx == 2) {
                recipeRegisterPanel.refreshMenuList();
            } else if (idx == 3) {
                recipeDeletePanel.loadFromDB();
            }
        });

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

    // 이전에 저장된 장바구니 항목을 CartState에 복원하여 팝업 재진입 시 데이터를 유지한다
    private void restoreSavedItemsToCart() {
        StockCartState.clear();
        for (int i = 0; i < savedFood.size(); i++) {
            String itemName = savedFood.get(i);
            int qty = (i < savedCount.size()) ? savedCount.get(i) : 0;
            String unit = (i < savedG.size()) ? savedG.get(i) : "";
            String cat = (i < savedCategory.size()) ? savedCategory.get(i) : "";
            int lc = (i < savedlCount.size()) ? savedlCount.get(i) : 0;
            cartState.addItem(itemName, qty, unit, cat, lc);
        }
    }

    // 현재 CartState의 모든 항목을 정적 리스트에 저장하고 메인 화면을 갱신한 뒤 다이얼로그를 닫는다
    private void saveArraysAndClose() {
        savedFood = new ArrayList<>(cartState.getFood());
        savedCount = new ArrayList<>(cartState.getCount());
        savedG = new ArrayList<>(cartState.getG());
        savedCategory = new ArrayList<>(cartState.getCategory());
        savedlCount = new ArrayList<>(cartState.getLCount());
        dispose();
        RefreshManager.refresh();
    }

    // 저장하지 않고 취소/닫기 시 CartState를 이전 저장 상태로 복원한 뒤 다이얼로그를 닫는다
    private void cancelAndClose() {
        restoreSavedItemsToCart();
        dispose();
    }

    // 저장된 장바구니에서 i번째 품목명을 반환한다
    public static String getSavedFood(int i) {
        return savedFood.get(i);
    }

    // 저장된 장바구니에서 i번째 품목의 발주 수량을 반환한다
    public static int getSavedCount(int i) {
        return savedCount.get(i);
    }

    // 저장된 장바구니에서 i번째 품목의 단위 문자열을 반환한다
    public static String getSavedG(int i) {
        return savedG.get(i);
    }

    // 저장된 장바구니에서 i번째 품목의 카테고리를 반환한다
    public static String getSavedCategory(int i) {
        return savedCategory.get(i);
    }

    // 저장된 장바구니의 전체 품목 수를 반환한다
    public static int getSavedFoodCount() {
        return savedFood.size();
    }

    // 저장된 장바구니에서 i번째 품목의 최소 발주 수량을 반환한다
    public static int getSavedlCount(int i) {
    	return savedlCount.get(i);
    }

    // 발주 완료 후 팝업의 저장 장바구니 데이터를 모두 초기화한다
    public static void clearSaved() {
        savedFood.clear();
        savedCount.clear();
        savedG.clear();
        savedCategory.clear();
        savedlCount.clear();
    }

    // 취소/저장/비우기 버튼 클릭 이벤트를 처리하여 각 동작을 수행한다
    @Override
    public void actionPerformed(ActionEvent ae) {
        String s = ae.getActionCommand();
        if (s.equals(ts.t15())) {
            cancelAndClose();
        } else if (s.equals(ts.t16())) {
            saveArraysAndClose();
        } else if (s.equals(ts.t17())) {
            int idx = tbp.getSelectedIndex();
            if (idx == 0) {
                stockRegisterPanel.clearInputs();
            } else if (idx == 1) {
                StockCartState.clear();
                stockDeletePanel.refreshList();
            } else if (idx == 2) {
                recipeRegisterPanel.resetPanel();
            } else if (idx == 3) {
                recipeDeletePanel.refreshList();
            }
        }
    }
}
