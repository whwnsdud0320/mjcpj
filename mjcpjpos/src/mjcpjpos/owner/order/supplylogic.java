package mjcpjpos.owner.order;

import db.SupplyDB;

public class supplylogic {
	TextSettings ts = new TextSettings();
	// 최소 재고 랑 같거나 작은 수량 모두 카운트
	public int supplyWaring () {
		int count = 0, min, max;
		for (int i = 1; i <= ts.supplyCount(); i++) {
			max = (ts.stockQty(i));
			min = (ts.minQty(i));
			
			if (max <= min) {
				count ++;
			}
		}
		return count;
	}
	// 저장할 SUPPLY_ID 입력 num
	public String[] getTableRow (int num) {
		// SUPPLY_ID, SUPPLY_NAME, UNIT, STOCK_QTY, MIN_QTY, STATUS 순서대로 저장
		String[] s = new String[6];
		// DB에 입있는 SUPPLY_ID 와 대조 후 ID 열 가져오기
		if (num == ts.supplyId(num)) {
			for (int i =0; i <s.length; i++) {
				// 0 번째에 Supply_ID 저장
				s[i] = String.valueOf(ts.supplyId(num));
				i++;
				s[i] = ts.supplyName(num);
				i++;
				s[i] = String.valueOf(ts.stockQty(num));
				i++;
				s[i] = String.valueOf(ts.minQty(num));
				i++;
				s[i] = ts.unit(num);
				i++;
				s[i] = ts.status(num);
				i++;
			}
		}
		return s;
	}
}
