package view.stock;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import shared.StockManager;
import view.stock.centerUI.AllRecipe;
import view.stock.centerUI.AllStock;
import view.stock.centerUI.LowStockGraphPanel;
import view.stock.centerUI.OrderStock;
import view.stock.centerUI.RemoveStock;


		//TODO 레시피 등록, 제거 기능 만들기
		//TODO 새로고침 버튼 만들기
class GirdeLayoutUp extends JPanel {
    // 상단 타이틀 라벨과 새로고침 버튼을 GridLayout으로 배치하는 패널을 초기화한다
    GirdeLayoutUp() {
        TextSettings ts = new TextSettings();
        setLayout(new GridLayout(2, 5));

        JLabel l1 = new JLabel();
        l1.setText(ts.t1());
        add(l1);

        add(new JLabel(""));
        add(new JLabel(""));
        add(new JLabel(""));
        add(new JLabel(""));

        JLabel l2 = new JLabel();
        l2.setText(ts.t2());
        add(l2);

        add(new JLabel(""));
        add(new JLabel(""));

        JButton b1 = new JButton();
        b1.setText(ts.t4());
        b1.addActionListener(e -> RefreshManager.refresh());
        add(b1);
    }
}

class GirdeLayoutUp2 extends JPanel {
    ColorSettings cs = new ColorSettings();
    TextSettings ts = new TextSettings();

    // 전체 재고 수, 부족 재고, 정상 재고 수를 카드 형태로 표시하는 패널을 초기화한다
    GirdeLayoutUp2() {
        setLayout(new GridLayout(1, 3, 10, 0));
        setBackground(cs.getBeige());

        JPanel p1 = new JPanel();
        JPanel p2 = new JPanel();
        JPanel p3 = new JPanel();

        p1.setBackground(cs.getWhite());
        p2.setBackground(cs.getWhite());
        p3.setBackground(cs.getWhite());

        p1.setLayout(new BoxLayout(p1, BoxLayout.Y_AXIS));
        p2.setLayout(new BoxLayout(p2, BoxLayout.Y_AXIS));
        p3.setLayout(new BoxLayout(p3, BoxLayout.Y_AXIS));

        JLabel p1l1 = new JLabel();
        JLabel p1l2 = new JLabel();
        JLabel p2l1 = new JLabel();
        JLabel p2l2 = new JLabel();
        JLabel p3l1 = new JLabel();
        JLabel p3l2 = new JLabel();

        p1l1.setAlignmentX(Component.CENTER_ALIGNMENT);
        p1l2.setAlignmentX(Component.CENTER_ALIGNMENT);
        p2l1.setAlignmentX(Component.CENTER_ALIGNMENT);
        p2l2.setAlignmentX(Component.CENTER_ALIGNMENT);
        p3l1.setAlignmentX(Component.CENTER_ALIGNMENT);
        p3l2.setAlignmentX(Component.CENTER_ALIGNMENT);

        p1l1.setText(ts.t5());
        p1l2.setText(String.valueOf(ts.stockCount()));

        p2l1.setText(ts.t6());
        p2l1.setForeground(cs.getRed());
        p2l2.setText(ts.n2());
        p2l2.setForeground(cs.getRed());
        p3l1.setText(ts.t7());
        p3l1.setForeground(cs.getBlue());
        p3l2.setText(ts.n3());
        p3l2.setForeground(cs.getBlue());

        p1.add(p1l1);
        p1.add(Box.createVerticalStrut(5));
        p1.add(p1l2);
        p2.add(p2l1);
        p2.add(Box.createVerticalStrut(5));
        p2.add(p2l2);
        p3.add(p3l1);
        p3.add(Box.createVerticalStrut(5));
        p3.add(p3l2);

        add(p1);
        add(p2);
        add(p3);
    }
}

class GirdeLayoutSouth extends JPanel implements ActionListener {
    ColorSettings cs = new ColorSettings();
    TextSettings ts = new TextSettings();

    // 하단 기능 버튼(레시피 등록/수정 등)을 GridLayout으로 배치하는 패널을 초기화한다
    GirdeLayoutSouth() {
        setLayout(new GridLayout(1, 4));
        setBackground(cs.getBeige());

        JButton b1 = new JButton();
        b1.setText(ts.t8());
        b1.addActionListener(this);
        add(b1);

        JButton b2 = new JButton();
        b2.setText(ts.t9());
        b2.addActionListener(this);
        add(b2);

        JButton b3 = new JButton();
        b3.setText(ts.t10());
        b3.addActionListener(this);
        add(b3);

        JButton b4 = new JButton();
        b4.setText(ts.t11());
        b4.addActionListener(this);
        add(b4);
    }

    // 버튼 클릭 이벤트를 처리하여 해당 팝업 또는 기능을 실행한다
    @Override
    public void actionPerformed(ActionEvent ae) {
        String s = ae.getActionCommand();

        if (s.equals(ts.t8())) {
            PopUp md = new PopUp(null, ts.t8(), true, ts.t8(), 0);
            md.setVisible(true);
        } else if (s.equals(ts.t9())) {
            PopUp md = new PopUp(null, ts.t9(), true, ts.t9(), 1);
            md.setVisible(true);
        } else if (s.equals(ts.t10())) {
            PopUp md = new PopUp(null, ts.t10(), true, ts.t10(), 2);
            md.setVisible(true);
        } else if (s.equals(ts.t11())) {
            PopUp md = new PopUp(null, ts.t11(), true, ts.t11(), 3);
            md.setVisible(true);
        }
    }
}

class FlowLayoutSouthUp extends JPanel implements ActionListener {
    private final ColorSettings cs = new ColorSettings();
    private final TextSettings ts = new TextSettings();
    private final GrideLayoutCenter centerLayout;

    // 중앙 레이아웃 참조를 받아 화면 전환 버튼들을 FlowLayout으로 배치하는 패널을 초기화한다
    FlowLayoutSouthUp(GrideLayoutCenter centerLayout) {
        this.centerLayout = centerLayout;

        setLayout(new FlowLayout());
        setBackground(cs.getBeige());

        JButton b1 = new JButton(ts.t12());
        b1.addActionListener(this);
        add(b1);

        JButton b2 = new JButton(ts.t26());
        b2.addActionListener(this);
        add(b2);

        JButton b3 = new JButton(ts.t14());
        b3.addActionListener(this);
        add(b3);

        JButton b4 = new JButton(ts.t13());
        b4.addActionListener(this);
        add(b4);
    }

    // 버튼 클릭에 따라 중앙 패널에 물품목록/레시피/발주/제거 화면을 전환하여 표시한다
    @Override
    public void actionPerformed(ActionEvent ae) {
        String s = ae.getActionCommand();
        AllStock as = centerLayout.getAllStock();
        OrderStock os = centerLayout.getOrderStock();

        if (s.equals(ts.t12())) {
            System.out.println("물품목록 DB에서 로딩 중");
            centerLayout.addAllStockBorderLayout();
            System.out.println("물품목록 로딩 완료");
        } else if (s.equals(ts.t13())) {
            System.out.println("레시피목록 DB에서 로딩 중");
            centerLayout.addAllRecipeBorderLayout();
            System.out.println("레시피목록 로딩 완료");
        } else if (s.equals(ts.t14())) {
            System.out.println("발주승인목록 로딩 중");
            centerLayout.addOrderStockBorderLayout();
            System.out.println("발주승인목록 로딩 완료");
        } else if (s.equals(ts.t26()) ) {
        	System.out.println("물품제거 리스트 로딩 중");
        	centerLayout.addRemoveStockBorderLayout();
        	System.out.println("물품제거 리스트 로딩 완료");
        }
    }
}

class GrideLayoutCenter extends JPanel {
    private final JPanel p3;
    private AllStock allstock;
    private OrderStock orderstock;
    private AllRecipe allrecipe;
    private RemoveStock removestock;
    private StockManager sm;

    // BorderLayout 기반으로 중앙 콘텐츠 영역과 상단 요약 패널을 배치하는 패널을 초기화한다
    GrideLayoutCenter() {
        ColorSettings cs = new ColorSettings();
        GirdeLayoutUp2 g1 = new GirdeLayoutUp2();

        setLayout(new BorderLayout());

        JPanel p1 = new JPanel();
        LowStockGraphPanel lowStockGraph = new LowStockGraphPanel();
        RefreshManager.registerSide(lowStockGraph);

        p3 = new JPanel();

        p1.setBackground(cs.getBeige());

        p3.setLayout(new BorderLayout());
        p3.setBackground(cs.getWhite());

        add(g1, BorderLayout.NORTH);
        add(p1, BorderLayout.WEST);
        add(lowStockGraph, BorderLayout.EAST);
        add(p3, BorderLayout.CENTER);

        addAllStockBorderLayout();
    }

    GrideLayoutCenter(StockManager sm) {
        this();
        this.sm = sm;
    }

    // 현재 등록된 AllStock 인스턴스를 반환한다
    public AllStock getAllStock() {
        return allstock;
    }

    // 중앙 패널에 AllStock(전체 재고 목록) 화면을 새로 생성하여 표시한다
    public void addAllStockBorderLayout() {
        p3.removeAll();
        allstock = new AllStock();
        RefreshManager.register(allstock);
        allstock.setVisible(true);
        p3.add(allstock, BorderLayout.CENTER);
        p3.revalidate();
        p3.repaint();
    }

    // 현재 등록된 OrderStock 인스턴스를 반환한다
    public OrderStock getOrderStock() {
        return orderstock;
    }

    // 중앙 패널에 OrderStock(발주 승인 목록) 화면을 새로 생성하여 표시한다
    public void addOrderStockBorderLayout() {
        p3.removeAll();
        orderstock = new OrderStock(sm);
        RefreshManager.register(orderstock);
        orderstock.setVisible(true);
        p3.add(orderstock, BorderLayout.CENTER);
        p3.revalidate();
        p3.repaint();
    }

    // 현재 등록된 AllRecipe 인스턴스를 반환한다
    public AllRecipe getAllRecipe() {
    	return allrecipe;
    }

    // 중앙 패널에 AllRecipe(레시피 목록) 화면을 새로 생성하여 표시한다
    public void addAllRecipeBorderLayout() {
        p3.removeAll();
        allrecipe = new AllRecipe();
        RefreshManager.register(allrecipe);
        allrecipe.setVisible(true);
        p3.add(allrecipe, BorderLayout.CENTER);
        p3.revalidate();
        p3.repaint();
    }

    // 현재 등록된 RemoveStock 인스턴스를 반환한다
    public RemoveStock getRemoveStock() {
    	return removestock;
    }

    // 중앙 패널에 RemoveStock(물품 제거 목록) 화면을 새로 생성하여 표시한다
    public void addRemoveStockBorderLayout() {
        p3.removeAll();
        removestock = new RemoveStock();
        RefreshManager.register(removestock);
        removestock.setVisible(true);
        p3.add(removestock, BorderLayout.CENTER);
        p3.revalidate();
        p3.repaint();
    }
    // 콘텐츠가 삽입되는 중앙 내부 패널(p3)을 반환한다
    public JPanel getP3() {
        return p3;
    }
}

public class order extends JPanel {
    // 주문 관리 메인 패널을 초기화하고 상단/중앙/하단 레이아웃을 조립한다
    public order() {
        ColorSettings cs = new ColorSettings();
        setBackground(cs.getBeige());
        setLayout(new BorderLayout());

        GirdeLayoutUp g1 = new GirdeLayoutUp();
        GrideLayoutCenter g3 = new GrideLayoutCenter();

        JPanel p1 = new JPanel();
        p1.setLayout(new GridLayout(2, 1));
        GirdeLayoutSouth g2 = new GirdeLayoutSouth();
        FlowLayoutSouthUp f1 = new FlowLayoutSouthUp(g3);
        p1.add(f1);
        p1.add(g2);

        g1.setBackground(cs.getBeige());

        add(g1, BorderLayout.NORTH);
        add(g3, BorderLayout.CENTER);
        add(p1, BorderLayout.SOUTH);
    }

    public order(StockManager sm) {
        ColorSettings cs = new ColorSettings();
        setBackground(cs.getBeige());
        setLayout(new BorderLayout());
        GirdeLayoutUp g1 = new GirdeLayoutUp();
        GrideLayoutCenter g3 = new GrideLayoutCenter(sm);
        JPanel p1 = new JPanel();
        p1.setLayout(new GridLayout(2, 1));
        GirdeLayoutSouth g2 = new GirdeLayoutSouth();
        FlowLayoutSouthUp f1 = new FlowLayoutSouthUp(g3);
        p1.add(f1);
        p1.add(g2);
        g1.setBackground(cs.getBeige());
        add(g1, BorderLayout.NORTH);
        add(g3, BorderLayout.CENTER);
        add(p1, BorderLayout.SOUTH);
    }
}
