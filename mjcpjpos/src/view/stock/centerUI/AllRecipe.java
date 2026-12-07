package view.stock.centerUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import db.RecipeDB;
import view.stock.PopUp;
import view.stock.RecipeLogic;
import view.stock.Refreshable;
import view.stock.TextSettings;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.swing.table.DefaultTableModel;

public class AllRecipe extends JPanel implements Refreshable {
	RecipeLogic recipel = new RecipeLogic();
	RecipeDB recipedb = new RecipeDB();
	TextSettings ts = new TextSettings();

    private  DefaultTableModel tableModel1, tableModel2;
    private  JTable table1, table2;

    // DB에서 레시피 목록을 불러와 상단/하단 테이블을 초기화하고 행 클릭 리스너를 등록한다
    public AllRecipe() {
        // 패널 레이아웃 설정 (위/아래 또는 좌/우로 2개 배치)
        setLayout(new GridLayout(2, 1, 10, 10));
        
        //컬럼명 정의 (0: 발주ID, 1: 재고명, 2: 발주수량, 3: 단위, 4: 발주상태)
        String[] columns1 = {"ID", "메뉴명"};
        String[] columns2 = {"ID", "물품명", "수량", "단위"};

        // 모델 생성 및 셀 직접 수정 막기
        tableModel1 = new DefaultTableModel(columns1, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableModel2 = new DefaultTableModel(columns2, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    	System.out.println("row 추가 중");
    	
    	// 상단 JTable 추가 하기
    	ArrayList<String[]> recipeList = recipedb.getUpRecipeTableRow();
    	for (int i = 0; i < recipeList.size(); i++) {
    	    String[] row = recipeList.get(i);
    	    tableModel1.addRow(new Object[] { row[0], row[2] });
    	}
    	
    	System.out.println("row 추가 완료");
    	
        // getDownRecipeTableRow. JTable 설정 및 배치
        table1 = new JTable(tableModel1);
        table1.setRowHeight(26);
        table1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(table1));
        
        table2 = new JTable(tableModel2);
        table2.setRowHeight(26);
        table2.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(table2));
        
        
        // row 클릭 이벤트 리스너
        table1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table1.rowAtPoint(e.getPoint());
                if (row != -1) {
                    loadSelectedRecipeRow(row);
                }
            }
        });

        if (table1.getRowCount() > 0) {
            table1.setRowSelectionInterval(0, 0);
            loadSelectedRecipeRow(0);
        }
    }

    private void loadSelectedRecipeRow(int row) {
        Object id = table1.getValueAt(row, 0);
        if (id == null) {
            return;
        }
        tableModel2.setRowCount(0);
        int num = Integer.parseInt(String.valueOf(id));
        showSouthJTable(num);
    }

    // 선택된 레시피 ID(n)에 해당하는 재료 목록을 하단 테이블에 표시한다
	public void showSouthJTable(int n) {
    	// 하단 JTable 추가 하기
    	ArrayList<String[]> stockList = recipedb.getDownRecipeTableRow(n);
    	for (int i = 0; i < stockList.size(); i++) {
    	    String[] row = stockList.get(i);
    	    tableModel2.addRow(new Object[] { row[0], row[1], row[2], row[3] });
    	}
	}

    // DB에서 최신 레시피 목록을 다시 불러와 상단/하단 테이블을 초기화하고 갱신한다
    @Override
    public void refresh() {
        tableModel1.setRowCount(0);
        tableModel2.setRowCount(0);
        ArrayList<String[]> recipeList = recipedb.getUpRecipeTableRow();
        for (String[] row : recipeList) {
            tableModel1.addRow(new Object[]{ row[0], row[2] });
        }
        if (table1.getRowCount() > 0) {
            table1.setRowSelectionInterval(0, 0);
            loadSelectedRecipeRow(0);
        }
    }
    
    
}

	// Menu_Id 가 같으면 같은 레시피
	
	// 표로 보여줄 목록 MENU_NAME (MENU_ID 로 추적) 1개만 표시, ITEM_NAME (STOCK_ID 로 추적), 여러개 표시 가능 USE_AMOUNT (STOCK_ID 로 단위 추적) ITEM_NAME과 같아야함
	
