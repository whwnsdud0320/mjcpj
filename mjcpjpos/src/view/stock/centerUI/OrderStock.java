package view.stock.centerUI;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import shared.StockManager;
import view.stock.PopUp;
import view.stock.RefreshManager;
import view.stock.Refreshable;
import view.stock.Stocklogic;
import view.stock.POPUP.StockCartState;

public class OrderStock extends JPanel implements ActionListener, Refreshable {
	Stocklogic stockl = new Stocklogic();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel totalCountLabel;
    private StockManager sm;

    // PopUp에서 저장된 발주 항목을 테이블로 구성하고 발주 승인 버튼을 배치하여 초기화한다
    public OrderStock() {

        setLayout(new BorderLayout());

        // 1. 컬럼명 정의 (0: 발주ID, 1: 재고명, 2: 발주수량, 3: 단위, 4: 발주상태)
        String[] columns = {"재고명", "발주수량", "단위", "카테고리"};

        // 2. 모델 생성 및 셀 직접 수정 막기
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // 추가할 행 개수 설정
        int supplycount = PopUp.getSavedFoodCount();
        System.out.println("supplycount: " + supplycount);
    	System.out.println("row 추가 중");
        for (int cnt = 0; cnt < supplycount; cnt++) {
            tableModel.addRow(new String[]{
                PopUp.getSavedFood(cnt),
                String.valueOf(PopUp.getSavedCount(cnt)),
                PopUp.getSavedG(cnt),
                PopUp.getSavedCategory(cnt)
            });
        }
    	System.out.println("row 추가 완료");
        // 4. JTable 설정 및 배치
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel p1 = new JPanel();

        JButton b1 = new JButton();
        b1.setText("발주승인");

        b1.addActionListener(this);

        totalCountLabel = new JLabel("총 발주 개수: " + supplycount);

        p1.add(b1);
        p1.add(totalCountLabel);

        add(p1, BorderLayout.SOUTH);

    }

    public OrderStock(StockManager sm) {
        this();
        this.sm = sm;
    }

    // 발주승인 버튼 클릭 시 DB에 발주 데이터를 저장하고 테이블·라벨·보조 뷰를 갱신한다
    @Override
    public void actionPerformed(ActionEvent ae) {
    	String s = ae.getActionCommand();
    	if(s.equalsIgnoreCase("발주승인")) {
    		if (PopUp.getSavedFoodCount() == 0 || StockCartState.getFood().isEmpty()) {
    		    JOptionPane.showMessageDialog(this, "발주할 품목이 없습니다.");
    		    return;
    		}
    		boolean success;
    		if (sm != null) {
    		    success = sm.processOrder(
    		        StockCartState.getFood(),
    		        StockCartState.getCategory(),
    		        StockCartState.getG(),
    		        StockCartState.getCount(),
    		        StockCartState.getLCount()
    		    );
    		    if (success) {
    		        StockCartState.clear();
    		        view.stock.PopUp.clearSaved();
    		    }
    		} else {
    		    success = stockl.InsrtStockDB();
    		}
    		if (!success) {
    		    JOptionPane.showMessageDialog(this, "발주 DB 저장에 실패했습니다. 입력값 및 DB 연결 상태를 확인해 주세요.", "발주 오류", JOptionPane.ERROR_MESSAGE);
    		    return;
    		}
    		tableModel.setRowCount(0);
    		totalCountLabel.setText("총 발주 개수: 0");
    		RefreshManager.refresh();
    		JOptionPane.showMessageDialog(this, "발주 품목이 성공적으로 발주 완료되었습니다.!");
    	}
    }

    // 발주 목록 테이블의 DefaultTableModel을 반환한다
    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    // 발주 목록을 표시하는 JTable 인스턴스를 반환한다
    public JTable getTable() {
        return table;
    }

    // PopUp에 저장된 최신 발주 항목으로 테이블 데이터와 총 개수 라벨을 갱신한다
    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        int supplycount = PopUp.getSavedFoodCount();
        for (int cnt = 0; cnt < supplycount; cnt++) {
            tableModel.addRow(new String[]{
                PopUp.getSavedFood(cnt),
                String.valueOf(PopUp.getSavedCount(cnt)),
                PopUp.getSavedG(cnt),
                PopUp.getSavedCategory(cnt)
            });
        }
        totalCountLabel.setText("총 발주 개수: " + supplycount);
    }
}
