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

import view.stock.TextSettings;

public class StockDeletePanel extends JPanel implements ActionListener {
    private static final String REMOVE_STOCK_CMD = "REMOVE_SELECTED_STOCK";

    private final TextSettings ts;
    private final StockCartState cartState;
    private final List<JRadioButton> radioList = new ArrayList<>();

    // 텍스트 설정과 장바구니 상태를 주입받아 패널을 초기화하고 목록을 표시한다
    public StockDeletePanel(TextSettings ts, StockCartState cartState) {
        this.ts = ts;
        this.cartState = cartState;
        refreshList();
    }

    // 장바구니 목록을 다시 읽어 패널의 라디오버튼 목록을 새로 그린다
    public void refreshList() {
        removeAll();
        setLayout(new BorderLayout());
        radioList.clear();

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton removeBtn = new JButton(ts.t23());
        removeBtn.setActionCommand(REMOVE_STOCK_CMD);
        removeBtn.addActionListener(this);
        topPanel.add(removeBtn);
        add(topPanel, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        List<String> food = StockCartState.getFood();
        List<Integer> count = StockCartState.getCount();
        List<String> g = StockCartState.getG();

        if (food.isEmpty()) {
            listPanel.add(new JLabel("장바구니에 등록된 발주 물품이 없습니다."));
        } else {
            for (int i = 0; i < food.size(); i++) {
                JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
                rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

                JRadioButton rbFood = new JRadioButton(food.get(i));
                radioList.add(rbFood);

                JLabel qtyLabel = new JLabel(String.valueOf(count.get(i)));
                JLabel unitLabel = new JLabel(g.get(i));

                rowPanel.add(rbFood);
                rowPanel.add(qtyLabel);
                rowPanel.add(unitLabel);

                listPanel.add(rowPanel);
            }
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    // 삭제 버튼 클릭 시 선택된 항목을 장바구니에서 제거하고 목록을 갱신한다
    @Override
    public void actionPerformed(ActionEvent ae) {
        if (REMOVE_STOCK_CMD.equals(ae.getActionCommand())) {
            boolean anySelected = false;
            for (int i = radioList.size() - 1; i >= 0; i--) {
                if (radioList.get(i).isSelected()) {
                    cartState.removeAt(i);
                    anySelected = true;
                }
            }
            if (!anySelected) {
                JOptionPane.showMessageDialog(this, "제거할 물품을 하나 이상 선택해 주세요.");
                return;
            }
            refreshList();
        }
    }
}
