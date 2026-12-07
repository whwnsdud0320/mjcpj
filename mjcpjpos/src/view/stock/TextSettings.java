package view.stock;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import db.CategoryDB;
import db.MenuDB;
import db.RecipeDB;
import db.StockDB;

public class TextSettings {
	StockDB stock = new StockDB();
	RecipeDB recipe = new RecipeDB();
	MenuDB menu = new MenuDB();
	
	// 재고-발주 화면 상단 타이틀 텍스트를 반환한다
	public String t1 () { String s = "원자재 재고-발주"; return s;}
	// 재고-발주 화면 상단 안내 문구를 반환한다
	public String t2 () { String s = "안전재고 대비 잔여 수준을 확인하고 입고를 처리 합니다."; return s;}
	// DB에서 조회한 전체 재고 품목명 배열을 반환한다 (결번 안전)
	public String[] t3 () {
		List<String[]> rows = stock.getAllStockRows();
		String[] s = new String[rows.size()];
		for (int i = 0; i < rows.size(); i++) {
			s[i] = rows.get(i)[1];
		}
		return s;
	}
	// 재고-발주 화면 새로고침 버튼 텍스트를 반환한다
	public String t4 () { String s = "새로고침"; return s;}

	// 재고 현황 요약 영역의 관리품목 레이블 텍스트를 반환한다
	public String t5 () { String s = "관리품목"; return s;}
	// 재고 현황 요약 영역의 수량 정상 레이블 텍스트를 반환한다
	public String t6 () { String s = "재고 수량 정상"; return s;}
	// 재고 현황 요약 영역의 수량 미달 레이블 텍스트를 반환한다
	public String t7 () { String s = "재고 수량 미달"; return s;}

	// 재고 수량이 정상인 품목 수를 문자열로 반환한다
	public String n2 () {
		return String.valueOf(stock.stockCount() - stock.stockWarning());
	}
	// 재고 수량이 안전재고 미달인 품목 수를 문자열로 반환한다
	public String n3 () {
		return String.valueOf(stock.stockWarning());
	}

	// 발주 물품 장바구니 등록 탭 이름 텍스트를 반환한다
	public String t8 () { String s = "발주할 물품 장바구니 등록"; return s;}
	// 장바구니 등록 물품 삭제 탭 이름 텍스트를 반환한다
	public String t9 () { String s = "장바구니 등록 물품 삭제"; return s;}
	// 레시피 등록 탭 이름 텍스트를 반환한다
	public String t10 () { String s = "레시피등록"; return s;}
	// 레시피 삭제 탭 이름 텍스트를 반환한다
	public String t11 () { String s = "레시피삭제"; return s;}

	// 중앙 화면 전환 버튼 중 물품 목록 버튼 텍스트를 반환한다
	public String t12 () { String s = "물품 목록"; return s;}
	// 중앙 화면 전환 버튼 중 물품 삭제 버튼 텍스트를 반환한다
	public String t26 () { String s = "물품 삭제"; return s;}
	// 중앙 화면 전환 버튼 중 레시피 목록 버튼 텍스트를 반환한다
	public String t13 () { String s = "레시피 목록"; return s;}
	// 중앙 화면 전환 버튼 중 발주 물품 목록 확인 버튼 텍스트를 반환한다
	public String t14 () { String s = "발주 물품 목록 확인"; return s;}

	// 팝업 하단 취소 버튼 텍스트를 반환한다
	public String t15 () { String s ="취소"; return s;}
	// 팝업 하단 저장 버튼 텍스트를 반환한다
	public String t16 () { String s = "저장"; return s;}
	// 팝업 하단 비우기 버튼 텍스트를 반환한다
	public String t17 () { String s = "비우기"; return s;}
	// 물품 추가 버튼 텍스트를 반환한다
	public String t18 () { String s = "추가"; return s;}

	// 물품 입력 폼의 물품명 레이블 텍스트를 반환한다
	public String t19 () { String s = "물품명: "; return s;}
	// 물품 입력 폼의 개수 레이블 텍스트를 반환한다
	public String t20 () { String s = "개수: "; return s;}
	// 물품 입력 폼의 단위 레이블 텍스트를 반환한다
	public String t21 () { String s = "단위"; return s;}
	// 레시피 등록 폼의 메뉴명 입력 플레이스홀더 텍스트를 반환한다
	public String t22 () { String s = "메뉴명 입력"; return s;}
	// 물품 제거 버튼 텍스트를 반환한다
	public String t23 () { String s = "물품 제거"; return s;}
	// 카테고리 선택 레이블 텍스트를 반환한다
	public String t24 () { String s ="카테고리"; return s;}
	// 물품 개수 최소치 레이블 텍스트를 반환한다
	public String t25 () { String s ="물품 개수 최소치"; return s;}

	private int parseIntSafe(String s) {
		if (s == null || s.isBlank()) {
			return 0;
		}
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	// DB에서 i번째 재고의 STOCK_ID를 조회하여 정수로 반환한다
	public int supplyId (int i) {
		return parseIntSafe(stock.selectColumns(i, "STOCK_ID"));
	}
	// DB에서 i번째 재고의 품목명(ITEM_NAME)을 조회하여 반환한다
	public String supplyName (int i) {
		return stock.selectColumns(i, "ITEM_NAME");
	}
	// DB에서 i번째 재고의 단위(UNIT)를 조회하여 반환한다
	public String unit (int i) {
		return stock.selectColumns(i, "UNIT");
	}
	// DB에서 i번째 재고의 현재 수량(QUANTITY)을 조회하여 정수로 반환한다
	public int stockQty (int i) {
		return parseIntSafe(stock.selectColumns(i, "QUANTITY"));
	}
	// DB에서 i번째 재고의 안전재고(SAFE_STOCK)를 조회하여 정수로 반환한다
	public int minQty (int i) {
		return parseIntSafe(stock.selectColumns(i, "SAFE_STOCK"));
	}
	// i번째 재고의 현재 수량과 안전재고를 비교하여 정상 또는 부족 상태를 반환한다
	public String status (int i) {
		String s = null;
		if (stockQty(i) > minQty(i)) {
			s = "정상";
		} else {
			s = "부족";
		}
		return s;
	}
	// DB에서 i번째 재고의 최종 업데이트 시각(LAST_UPDATE)을 조회하여 반환한다
	public String updateTime (int i) {
		String s = stock.selectColumns(i, "LAST_UPDATE");
		return s;
	}
	// DB에서 전체 재고 품목 수를 조회하여 반환한다
	public int stockCount () {
		int i = stock.stockCount();
		return i;
	}

	// DB에서 i번째 재고의 카테고리(CATEGORY)를 조회하여 반환한다
	public String Category (int i) {
		String s = stock.selectColumns(i, "CATEGORY");
		return s;
	}
	// DB에서 i번째 레시피의 RECIPE_ID를 조회하여 반환한다
	public int recipeId (int i) {
		int n = recipe.selectColumns(i, "RECIPE_ID");
		return n;
	}
	// DB에서 i번째 레시피의 MENU_ID를 조회하여 반환한다
	public int menuId (int i) {
		int n = recipe.selectColumns(i, "MENU_ID");
		return n;
	}
	// DB에서 전체 레시피 수를 조회하여 반환한다
	public int recipeCount () {
		return recipe.getRecipeTableSize();
	}
	// MENU_ID로 메뉴 테이블을 조회하여 해당 메뉴명을 반환한다
	public String menuIdtomenuName (int i) {
		return menu.selectColumns(i, "MENU_NAME");
	}
	// RECIPE 테이블에 등록된 중복 없는 메뉴명 배열을 반환한다
    public String[] RecipeMenuNameList () {
    	List<String> names = recipe.getAllRecipeNames();
    	return names.toArray(new String[0]);
    }

	// RECIPE 테이블의 메뉴(또는 재고)에서 사용하는 단위(UNIT) 목록을 반환한다
    public ArrayList<String> RecipeUnitList (int i) {
    	Set<String> units = new LinkedHashSet<>();
    	for (String[] row : recipe.getDownRecipeTableRow(i)) {
    		if (row.length >= 4 && row[3] != null && !row[3].isBlank()) {
    			units.add(row[3]);
    		}
    	}
    	return new ArrayList<>(units);
    }

    // MENU_ID를 받아 메뉴 테이블에서 해당 메뉴명을 조회하여 반환한다
    public String MenuIdtoMenu_Name (int i) {
		return menu.selectColumns(i, "MENU_NAME");
    }
	// STOCK_ID를 받아 재고 테이블에서 해당 품목명(ITEM_NAME)을 조회하여 반환한다
	public String StockIdtoitenName (int i) {
		return stock.selectColumns(i, "ITEM_NAME");
	}
	// STOCK_ID를 받아 재고 테이블에서 해당 단위(UNIT)를 조회하여 반환한다
	public String StockIdtoUnit (int i) {
		return stock.selectColumns(i, "UNIT");
	}

	// 메인 POS 화면의 메뉴-카테고리 탭 버튼 텍스트를 반환한다
	public String t27 () { String s = "메뉴-카테고리"; return s; }
	// 메인 POS 화면의 재고-발주 탭 버튼 텍스트를 반환한다
	public String t28 () { String s = "재고-발주"; return s; }
	// 메인 POS 화면의 근태-매출통계 탭 버튼 텍스트를 반환한다
	public String t29 () { String s = "근태-매출통계"; return s; }
	// 메인 POS 화면의 로그아웃 버튼 텍스트를 반환한다
	public String t30 () { String s = "로그아웃"; return s; }

	// 재고 수정 화면의 수정 적용 버튼 텍스트를 반환한다
	public String t31 () { String s = "수정 적용"; return s; }
	// 재고 수정 화면의 선택한 물품 제거 버튼 텍스트를 반환한다
	public String t32 () { String s = "선택한 물품 제거"; return s; }

	// 재고 등록 화면의 등록 버튼 텍스트를 반환한다
	public String t33 () { String s = "등록"; return s; }
	// 재고 등록 화면의 자동 등록 버튼 텍스트를 반환한다
	public String t34 () { String s = "자동 등록"; return s; }

	// 레시피 삭제 화면의 레시피 삭제 버튼 텍스트를 반환한다
	public String t35 () { String s = "레시피 삭제"; return s; }

}
