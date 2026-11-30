package mjcpjpos.owner.order.centerUI;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.EventListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import mjcpjpos.owner.order.PopUp;
import mjcpjpos.owner.order.Stocklogic;

public class OrderStock extends JPanel implements ActionListener {
	Stocklogic stockl = new Stocklogic();
    private final DefaultTableModel tableModel;
    private final JTable table;
    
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
        String [] tempString = new String[4];
        int i =0;
    	System.out.println("row 추가 중");
        for(int cnt=0; cnt < supplycount; cnt++) {
            // PopUp.java 에서 물품 저장으로 저장된 문자열 row 열로 저장 형태로 변환
        	tempString[i] = PopUp.getSavedFood(cnt);
        	i++;
        	tempString[i] = String.valueOf(PopUp.getSavedCount(cnt));
        	i++;
        	tempString[i] = PopUp.getSavedG(cnt);
        	i++;
        	tempString[i] = PopUp.getSavedCategory(cnt);
        	i =0;
        	tableModel.addRow(tempString);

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
        
        JLabel l1 = new JLabel();
        l1.setText("총 발주 개수: " + supplycount);
        
        p1.add(b1);
        p1.add(l1);
        
        add(p1, BorderLayout.SOUTH);
        
    }
    
    @Override
    public void actionPerformed(ActionEvent ae) {
    	String s = ae.getActionCommand();
    	if(s.equalsIgnoreCase("발주승인")) {
    		stockl.InsrtStockDB();
    		tableModel.setRowCount(0);
    		
            JOptionPane.showMessageDialog(this, "발주 품목이 성공적으로 발주 완료되었습니다.!");
    	}
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JTable getTable() {
        return table;
    }
}