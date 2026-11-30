package mjcpjpos.owner.order;

import java.util.ArrayList;

import db.CategoryDB;
import db.MenuDB;
import db.RecipeDB;
import db.StockDB;

public class TextSettings {
	StockDB stock = new StockDB();
	RecipeDB recipe = new RecipeDB();
	MenuDB menu = new MenuDB();
	
	//GirdeLayoutUp 부분 텍스트 관리 위에서 오른쪽 순서
	public String t1 () { String s = "원자재 재고-발주"; return s;}
	public String t2 () { String s = "안전재고 대비 잔여 수준을 확인하고 입고를 처리 합니다."; return s;}
	public String[] t3 () { 
		String[] s = new  String[stock.stockCount()];
		for ( int i =1; i<= s.length - 1; i++) {
			s[i] = supplyName(i);
		}
		return s; 
	}	
	public String t4 () { String s = "새로고침"; return s;}
	
	//GirdeLayoutUp2 부분 텍스트 #Todo 1.db connect + logic
	public String t5 () { String s = "관리품목"; return s;}
	public String t6 () { String s = "재고 수량 정상"; return s;}
	public String t7 () { String s = "재고 수량 미달"; return s;}
	
	//GrideLayoutup2 부분 숫자 #Todo 1.db connect 
	// 재고 수량 정상 개수 표시
	public String n2 () {
		return String.valueOf(stock.stockCount() - stock.stockWarning());
	}
	// 재고 수량 미달 개수
	public String n3 () {
		return String.valueOf(stock.stockWarning());
	}
	
	//GirdeLayoutSouth 부분 텍스트 발주한 물품을 자동 or 수동으로 db 에 저장 
	public String t8 () { String s = "물품등록"; return s;}
	public String t9 () { String s = "물품삭제"; return s;}
	public String t10 () { String s = "레시피등록"; return s;}
	public String t11 () { String s = "레시피삭제"; return s;}
	
	//FlowLayoutSouthUp	GrideLayout Center 부분에 출력할 화면 버튼 발주승인은 물품 등록후 클릭시 승인되어 주문됨 
	public String t12 () { String s = "물품 목록"; return s;}
	public String t26 () { String s = "물품 삭제"; return s;}
	public String t13 () { String s = "레시피 목록"; return s;}
	public String t14 () { String s = "발주 물품 목록 확인"; return s;}
	
	public String t15 () { String s ="취소"; return s;}
	public String t16 () { String s = "저장"; return s;}
	public String t17 () { String s = "비우기"; return s;}
	public String t18 () { String s = "추가"; return s;}
	
	public String t19 () { String s = "물품명: "; return s;}
	public String t20 () { String s = "개수: "; return s;}
	public String t21 () { String s = "단위"; return s;}
	public String t22 () { String s = "메뉴명 입력"; return s;}
	public String t23 () { String s = "물품 제거"; return s;}
	public String t24 () { String s ="카테고리"; return s;}
	public String t25 () { String s ="물품 개수 최소치"; return s;}
	
	// SUPPLY TABLE Columns 값 가져오는 함수
	public int supplyId (int i) {
		String s = stock.selectColumns(i, "STOCK_ID");
		int n = Integer.parseInt(s);
		return n;
	}
	public String supplyName (int i) {
		String s = stock.selectColumns(i, "ITEM_NAME");
		return s;
	}
	public String unit (int i) {
		String s = stock.selectColumns(i, "UNIT");
		return s;
	}
	public int stockQty (int i) {
		String s = stock.selectColumns(i, "QUANTITY");
		int n = Integer.parseInt(s);
		return n;
	}
	public int minQty (int i) {
		String s = stock.selectColumns(i, "SAFE_STOCK");
		int n = Integer.parseInt(s);
		return n;
	}
	public String status (int i) {
		String s = null;
		if (stockQty(i) > minQty(i)) {
			s = "정상";
		} else {
			s = "부족";
		}
		return s;
	}
	public String updateTime (int i) {
		String s = stock.selectColumns(i, "LAST_UPDATE");
		return s;
	}
	public int stockCount () {
		int i = stock.stockCount();
		return i;
	}
	
	public String Category (int i) {
		String s = stock.selectColumns(i, "CATEGORY");
		return s;
	}
	// RECIPE 관련 함수
	public int recipeId (int i) {
		int n = recipe.selectColumns(i, "RECIPE_ID");
		return n;
	}
	public int menuId (int i) {
		int n = recipe.selectColumns(i, "MENU_ID");
		return n;
	}
	public int recipeCount () {
		return recipe.getRecipeTableSize();
	}
	// MENU 관련 함수
	public String menuIdtomenuName (int i) {
		String s1 = menu.selectColumns(i, "MENU_ID");
		String s2 = menu.selectColumns(Integer.parseInt(s1), "MENU_NAME");
		return s2;
	}
	// RECIPE 테이블에서 RECIPE_ID 는 다르지만 Menu_ID는 같으면 1개의 음식이므로 배열을 생성하여 반환하는 함수
	// int i = RECIPE_ID
    public String[] RecipeMenuNameList () {
    	int num = recipe.getRecipeTableSize();
    	int count = 0;
    	ArrayList<String> s = new ArrayList<>();
    	
    	for (int j =1; j <= num; j++) {
    		for (int k = 1; k <= num; k++) {
        		if((j != k) && (recipe.selectColumns(j, "MENU_ID") == recipe.selectColumns(k, "MENU_ID"))) {
        			count ++;
        			// STOCK_ID -> ITEM_NAME
        			s.add(MenuIdtoMenu_Name(k));
        	    	String[] s2 = s.toArray(new String[0]);
        	    	return s2;
        		}
    		}
    	}
    	return null;
    }
	
	// RECIPE 테이블에서 RECIPE_ID 는 다르지만 STOCK_ID 는 같은 걸 찾아 UNIT 반환 하는 함수
    public ArrayList<String> RecipeUnitList (int i) {
    	int num = recipe.getRecipeTableSize();
    	ArrayList<String> s = new ArrayList<>();
    	
    	for (int j =1; j <= num; j++) {
    		for (int k = 1; k <= num; k++) {
        		if((j != k) && (recipe.selectColumns(j, "STOCK_ID") == recipe.selectColumns(k, "STOCK_ID"))) {
        			s.add(StockIdtoUnit(k));
        		}
    		}
    	}
    	return s;
    }
    
    public String MenuIdtoMenu_Name (int i) {
		String s1 = menu.selectColumns(i, "MENU_ID");
		String s2 = menu.selectColumns(Integer.parseInt(s1), "MENU_NAME");
		return s2;
    }
	public String StockIdtoitenName (int i) {
		String s1 = stock.selectColumns(i, "STOCK_ID");
		String s2 = stock.selectColumns(Integer.parseInt(s1), "ITEM_NAME");
		return s2;
	}
	public String StockIdtoUnit (int i) {
		String s1 = menu.selectColumns(i, "STOCK_ID");
		String s2 = menu.selectColumns(Integer.parseInt(s1), "UNIT");
		return s2;
	}
	
}
