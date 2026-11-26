package mjcpjpos.owner.order;

public class TextSettings {
	//GirdeLayoutUp 부분 텍스트 관리 위에서 오른쪽 순서
	public String t1 () { String s = "원자재 재고-발주"; return s;}
	public String t2 () { String s = "안전재고 대비 잔여 수준을 확인하고 입고를 처리 합니다."; return s;}
	public String[] t3 () { String m[]  = {"커피", "디저트", "디카페인"}; return m; }
	public String t4 () { String s = "새로고침"; return s;}
	
	//GirdeLayoutUp2 부분 텍스트 #Todo 1.db connect + logic
	public String t5 () { String s = "관리품목"; return s;}
	public String t6 () { String s = "재고 수량 정상"; return s;}
	public String t7 () { String s = "재고 수량 미달"; return s;}
	
	//GrideLayoutup2 부분 숫자 #Todo 1.db connect
	public String n1 () { String s = "4"; return s;}
	public String n2 () { String s = "3"; return s;}
	public String n3 () { String s ="1"; return s;}
	
	//GirdeLayoutSouth 부분 텍스트 발주한 물품을 자동 or 수동으로 db 에 저장 
	public String t8 () { String s = "물품등록"; return s;}
	public String t9 () { String s = "물품삭제"; return s;}
	public String t10 () { String s = "레시피등록"; return s;}
	public String t11 () { String s = "레시피삭제"; return s;}
	
	//FlowLayoutSouthUp	GrideLayout Center 부분에 출력할 화면 버튼 발주승인은 물품 등록후 클릭시 승인되어 주문됨 
	public String t12 () { String s = "등록된 물품"; return s;}
	public String t13 () { String s = "물품 입고수량"; return s;}
	public String t14 () { String s = "발주승인"; return s;}
	
	public String t15 () { String s ="취소"; return s;}
	public String t16 () { String s = "저장"; return s;}
	public String t17 () { String s = "비우기"; return s;}
	public String t18 () { String s = "추가"; return s;}
	
	public String t19 () { String s = "물품명: "; return s;}
	public String t20 () { String s = "개수: "; return s;}
	public String t21 () { String s = "단위"; return s;}
	public String t22 () { String s = "메뉴명 입력"; return s;}
	public String t23 () { String s = "물품 제거"; return s;}
	
}
