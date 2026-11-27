package mjcpjpos.owner.order;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class PopUp extends JDialog implements ActionListener {
	private static final String AUTO_REGISTER_CMD = "AUTO_REGISTER_LOW_STOCK";
	private static final String MANUAL_REGISTER_CMD = "MANUAL_REGISTER_SUPPLY";

	JPanel p2 = new JPanel();
	JPanel p3 = new JPanel();
	List<JTextField> recipeFields = new ArrayList<>();
	ArrayList<JRadioButton> radioList = new ArrayList<>();

	// 물품 재고 설정 배열 3개 정의 0번쨰 기준으로 같음 (p2 장바구니/삭제 목록 및 저장 대상)
	List<String> food = new ArrayList<>();
	List<Integer> count = new ArrayList<>();
	List<String> g = new ArrayList<>();

	// 저장 버튼 클릭 시 확정된 배열 스냅샷 보관용
	private static List<String> savedFood = new ArrayList<>();
	private static List<Integer> savedCount = new ArrayList<>();
	private static List<String> savedG = new ArrayList<>();

	TextSettings ts = new TextSettings();
	ColorSettings cs = new ColorSettings();
	supplylogic supplyl = new supplylogic();

	JTextField f1 = new JTextField(15);
	JTextField f2 = new JTextField(15);
	JTextField f3 = new JTextField(15);

	// 물품등록 탭 수동 등록 버튼 및 자동 발주용 입력/버튼
	JButton registerBtn = new JButton("등록");
	JTextField extraPercentField = new JTextField(5);
	JButton autoRegisterBtn = new JButton("자동 등록");

	// ID 중복 체크를 위한 다이어로그 창 클래스
	PopUp(JFrame parent, String title, boolean mode, String msg) {
		super(parent, title, mode); // JDialog(parent, title, mode); 생성자 호출

		setSize(900, 450);
		setLayout(new BorderLayout());
		setBackground(cs.getBeige());

		JTabbedPane tbp = new JTabbedPane();

		JPanel p1 = new JPanel(new FlowLayout());
		p3.setLayout(new BoxLayout(p3, BoxLayout.Y_AXIS));
		JPanel p4 = new JPanel();
		JPanel p5 = new JPanel();

		tbp.addTab(ts.t8(), p1);
		tbp.addTab(ts.t9(), p2);
		tbp.addTab(ts.t10(), p3);
		tbp.addTab(ts.t11(), p4);

		add(tbp, BorderLayout.CENTER);

		JButton b1 = new JButton();
		JButton b2 = new JButton();
		JButton b3 = new JButton();

		b1.addActionListener(this);
		b2.addActionListener(this);
		b3.addActionListener(this);

		p5.add(b1);
		p5.add(b2);
		p5.add(b3);

		b1.setText(ts.t15());
		b2.setText(ts.t16());
		b3.setText(ts.t17());
		add(p5, BorderLayout.SOUTH);

		// 물품등록 패널
		JLabel l1 = new JLabel(ts.t19());
		JLabel l2 = new JLabel(ts.t20());
		JLabel l3 = new JLabel(ts.t21());

		f1.setText("");
		f2.setText("");
		f3.setText("");

		p1.add(l1);
		p1.add(f1);
		p1.add(l2);
		p1.add(f2);
		p1.add(l3);
		p1.add(f3);

		// 수동 등록 버튼 (입력값 추가 후 입력필드 초기화)
		registerBtn.setActionCommand(MANUAL_REGISTER_CMD);
		registerBtn.addActionListener(this);
		p1.add(registerBtn);

		// 자동 등록 영역 (최저치에서 몇 % 더 발주할지 입력 + 자동 등록 버튼)
		extraPercentField.setText("0");
		autoRegisterBtn.setActionCommand(AUTO_REGISTER_CMD);
		autoRegisterBtn.addActionListener(this);

		p1.add(new JLabel("최저치 추가(%):"));
		p1.add(extraPercentField);
		p1.add(new JLabel("%"));
		p1.add(autoRegisterBtn);

		// 레시피등록 패널 (상단 중앙 정렬)
		JLabel l4 = new JLabel(ts.t22());
		JTextField f4 = new JTextField();
		l4.setAlignmentX(Component.CENTER_ALIGNMENT);
		f4.setMaximumSize(new Dimension(300, 28));
		f4.setAlignmentX(Component.CENTER_ALIGNMENT);
		p3.add(l4);
		p3.add(f4);
		p3.add(Box.createVerticalStrut(5));

		JButton b4 = new JButton(ts.t18());
		b4.setAlignmentX(Component.CENTER_ALIGNMENT);
		b4.addActionListener(this);
		p3.add(b4);

		p3.add(Box.createVerticalStrut(10));

		// 물품 장바구니 제거 패널 초기화
		updateJpanelP2();
	}

	private void registerManualSupply() {
		String itemName = f1.getText();
		if (itemName == null || itemName.trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "물품명을 입력하세요.");
			return;
		}
		if (isDuplicateFood(itemName)) {
			JOptionPane.showMessageDialog(this, "'" + itemName + "'은(는) 이미 등록된 물품입니다.");
			return;
		}

		int qty;
		try {
			qty = Integer.parseInt(f2.getText().trim());
			if (qty <= 0) {
				JOptionPane.showMessageDialog(this, "수량은 1 이상의 숫자를 입력하세요.");
				return;
			}
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "수량에는 숫자를 입력하세요.");
			return;
		}

		String unit = f3.getText() != null ? f3.getText().trim() : "";

		food.add(itemName);
		count.add(qty);
		g.add(unit);

		updateJpanelP2();

		// 등록 완료 후 입력 필드 초기화
		f1.setText("");
		f2.setText("");
		f3.setText("");

		System.out.println("food" + food);
		System.out.println("count" + count);
		System.out.println("g" + g);
	}

	private void saveArraysAndClose() {
		savedFood = new ArrayList<>(food);
		savedCount = new ArrayList<>(count);
		savedG = new ArrayList<>(g);

		System.out.println("저장된 food: " + savedFood);
		System.out.println("저장된 count: " + savedCount);
		System.out.println("저장된 g: " + savedG);

		dispose();
	}

	public static String getSavedFood(int i) {
//		System.out.println("getSavedFood: " + savedFood);
		return savedFood.get(i);
	}

	public static int getSavedCount(int i) {
//		System.out.println("getSavedCount: " + savedCount);
		return savedCount.get(i);
	}

	public static String getSavedG(int i) {
//		System.out.println("getSavedG: " + savedG);
		return savedG.get(i);
	}
	public static int getSavedFoodCount () {
//		System.out.println("getSavedFoodCount: " + savedFood.size());
			return savedFood.size();
	}
	/**
	 * STATUS가 "부족"인 물품을 조회하여 (DB 저장 없이) food, count, g 리스트에 추가하고 p2를 갱신
	 * 컬럼 순서: [0] ID, [1] 재고명, [2] 보유수량, [3] 최저수량, [4] 단위, [5] 상태
	 */
	private void autoRegisterLowStock() {
		double extraPercent;
		try {
			extraPercent = Double.parseDouble(extraPercentField.getText().trim());
			if (extraPercent < 0) {
				JOptionPane.showMessageDialog(this, "추가 비율(%)은 0 이상으로 입력하세요.");
				return;
			}
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "추가 비율(%)에 숫자를 입력하세요. (예: 20)");
			return;
		}

		double multiplier = 1.0 + (extraPercent / 100.0);
		int addedCount = 0;
		int skippedCount = 0;

		for (int i = 1; i <= ts.supplyCount(); i++) {
			Object[] row = supplyl.getTableRow(i);
			if (row == null || row.length < 6) {
				continue;
			}

			String itemName = row[1] != null ? row[1].toString() : "";
			double stockQty = parseDoubleSafe(row[2]);
			double minQty = parseDoubleSafe(row[3]);
			String unit = row[4] != null ? row[4].toString() : "";
			String status = row[5] != null ? row[5].toString() : "";

			if ("부족".equals(status) && !itemName.isEmpty()) {
				if (isDuplicateFood(itemName)) {
					skippedCount++;
					continue;
				}

				int orderQty = (int) Math.ceil(minQty * multiplier);
				if (orderQty <= 0 && stockQty < minQty) {
					orderQty = 1;
				}

				food.add(itemName);
				count.add(orderQty);
				g.add(unit);
				addedCount++;
			}
		}

		updateJpanelP2();

		if (addedCount > 0) {
			JOptionPane.showMessageDialog(this, "부족 물품 " + addedCount + "개가 물품삭제 탭 목록에 추가되었습니다.");
		} else {
			JOptionPane.showMessageDialog(this, "부족한 물품이 없거나 발주 목록에 들어가있습니다.");
		}
	}

	private double parseDoubleSafe(Object val) {
		if (val == null) return 0.0;
		if (val instanceof Number) return ((Number) val).doubleValue();
		try {
			return Double.parseDouble(val.toString().replaceAll("[^0-9.-]", ""));
		} catch (NumberFormatException e) {
			return 0.0;
		}
	}

	private void updateJpanelP2() {
		p2.removeAll();
		p2.setLayout(new BorderLayout());
		radioList.clear();

		// 1. 상단 고정 영역: 물품제거 버튼
		JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton removeBtn = new JButton();
		removeBtn.setText(ts.t23());
		removeBtn.addActionListener(this);
		topPanel.add(removeBtn);
		p2.add(topPanel, BorderLayout.NORTH);

		// 2. 중앙 세로 정렬 영역: 라디오 버튼 + 수량 + 단위
		JPanel listPanel = new JPanel();
		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));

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

		JScrollPane scrollPane = new JScrollPane(listPanel);
		scrollPane.setBorder(null);
		p2.add(scrollPane, BorderLayout.CENTER);

		p2.revalidate();
		p2.repaint();
	}

	private void initRecipeHeader() {
		JLabel l4 = new JLabel(ts.t22());
		JTextField f4 = new JTextField(15);
		l4.setAlignmentX(Component.CENTER_ALIGNMENT);
		f4.setMaximumSize(new Dimension(300, 28));
		f4.setAlignmentX(Component.CENTER_ALIGNMENT);
		p3.add(l4);
		p3.add(f4);

		p3.add(Box.createVerticalStrut(5));

		JButton b4 = new JButton(ts.t18());
		b4.setAlignmentX(Component.CENTER_ALIGNMENT);
		b4.addActionListener(this);
		p3.add(b4);

		p3.add(Box.createVerticalStrut(10));
	}

	@Override
	public void actionPerformed(ActionEvent ae) {
		String s = ae.getActionCommand();

		if (MANUAL_REGISTER_CMD.equals(s)) {
			registerManualSupply();
		} else if (AUTO_REGISTER_CMD.equals(s)) {
			autoRegisterLowStock();
		} else if (s.equals(ts.t15())) {
			dispose();
		} else if (s.equals(ts.t16())) {
			saveArraysAndClose();
		} else if (s.equals(ts.t17())) {
			f1.setText("");
			f2.setText("");
			f3.setText("");

			p3.removeAll();
			recipeFields.clear();
			initRecipeHeader();
			p3.revalidate();
			p3.repaint();
		} else if (s.equals(ts.t18())) {
			int rowIndex = recipeFields.size() + 1;

			JLabel numLabel = new JLabel(rowIndex + ". ");
			JTextField newField = new JTextField(20);
			newField.setMaximumSize(new Dimension(300, 28));
			recipeFields.add(newField);

			Box rowBox = Box.createHorizontalBox();
			rowBox.setAlignmentX(Component.CENTER_ALIGNMENT);
			rowBox.add(numLabel);
			rowBox.add(newField);

			p3.add(rowBox);
			p3.add(Box.createVerticalStrut(5));
			p3.revalidate();
			p3.repaint();
		} else if (s.equals(ts.t23())) {
			for (int i = radioList.size() - 1; i >= 0; i--) {
				if (radioList.get(i).isSelected()) {
					food.remove(i);
					count.remove(i);
					g.remove(i);
				}
			}

			updateJpanelP2();

			System.out.println("food" + food);
			System.out.println("count" + count);
			System.out.println("g" + g);
		}
	}

	// 중복등록 검사 함수
	private boolean isDuplicateFood(String itemName) {
		if (itemName == null) {
			return false;
		}
		for (String existing : food) {
			if (itemName.equals(existing)) {
				return true;
			}
		}
		return false;
	}
}