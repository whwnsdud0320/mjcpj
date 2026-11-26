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
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

class PopUp extends JDialog implements ActionListener {
	JPanel p2 = new JPanel();
	JPanel p3 = new JPanel();
	List<JTextField> recipeFields = new ArrayList<>();
	ArrayList<JRadioButton> radioList = new ArrayList<>();

	// 물품 재고 설정 배열 3개 정의 0번쨰 기준으로 같음
	List<String> food = new ArrayList<>();
	List<Integer> count = new ArrayList<>();
	List<String> g = new ArrayList<>();
	
	TextSettings ts = new TextSettings();
	ColorSettings cs = new ColorSettings();
	JTextField f1 = new JTextField(15);
	JTextField f2 = new JTextField(15);
	JTextField f3 = new JTextField(15);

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

		add(tbp, BorderLayout.CENTER); // 중복 add(tbp) 제거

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

		// 레시피등록 패널 (상단 중앙 정렬)
		JLabel l4 = new JLabel(ts.t22());
		JTextField f4 = new JTextField();
		l4.setAlignmentX(Component.CENTER_ALIGNMENT); // 가로 중앙 정렬
		f4.setMaximumSize(new Dimension(300, 28));
		f4.setAlignmentX(Component.CENTER_ALIGNMENT);
		p3.add(l4);
		p3.add(f4);
		p3.add(Box.createVerticalStrut(5)); // 라벨과 버튼 사이 여백

		JButton b4 = new JButton(ts.t18());
		b4.setAlignmentX(Component.CENTER_ALIGNMENT); // 가로 중앙 정렬
		b4.addActionListener(this);
		p3.add(b4);

		p3.add(Box.createVerticalStrut(10)); // 버튼과 입력 필드 목록 사이 여백
		
		// 물품 장바구니 제거 패널
		JLabel l5 = new JLabel();
		JLabel l6 = new JLabel();
		JLabel l7 = new JLabel();
		
		updateJpanelP2();
	}
	
	private void updateJpanelP2 () {
		p2.removeAll();      // 기존에 그려진 컴포넌트 초기화 (목록이 비었을 때도 이전 항목이 남지 않도록 항상 실행)
		radioList.clear();   // 기존 라디오 버튼 리스트 초기화 (food/count/g 와 인덱스가 항상 같도록 매번 새로 생성)

		// 목록이 비어 있으면 for문이 돌지 않고 제거 버튼만 남음 (비었을 때 별도 처리가 필요하면 여기서 처리)
		for (int i = 0; i < food.size(); i++) {
			// 1. 음식 이름을 중복 선택 가능한 라디오 버튼으로 생성
			// (ButtonGroup에 넣지 않으면 중복 체크가 가능합니다)
			JRadioButton rbFood = new JRadioButton(food.get(i));
			radioList.add(rbFood); // 나중에 체크 여부 확인을 위해 리스트에 저장
			p2.add(rbFood);

			// 2. 수량 라벨
			JLabel l11 = new JLabel(String.valueOf(count.get(i)));
			p2.add(l11);

			// 3. 단위/가격(g) 라벨
			JLabel l12 = new JLabel(g.get(i));
			p2.add(l12);
		}

		// 제거 버튼은 목록 맨 뒤에 항상 한 번만 추가
		JButton b1 = new JButton();
		b1.setText(ts.t23());
		b1.addActionListener(this);
		p2.add(b1);

		p2.revalidate(); // 패널의 레이아웃(위치, 크기)을 다시 계산
		p2.repaint();    // 변경된 내용을 화면에 다시 그림
	}
	// 초기화 클릭시 화면 자체를 다시 구성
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
	public void actionPerformed(ActionEvent ae) { // ID중복체크 창의 AE
		String s = ae.getActionCommand();
//		 취소 버튼 이벤트 트리거
		if (s.equals(ts.t15())) {
			dispose();
//			 저장 버튼 이벤트 트리거
//		#Todo 1. 발주 저장 시 배열에 해당 발주 품목을 배열에 저장 
		} else if (s.equals(ts.t16())) {
			
			food.add(f1.getText());
			count.add(Integer.parseInt(f2.getText()));
			g.add(f3.getText());
			
			updateJpanelP2();
			System.out.println("food" + food);
			System.out.println("count" + count);
			System.out.println("g" + g);
			
//			 비우기 버튼 이벤트 트리거
		} else if (s.equals(ts.t17())) {
			f1.setText("");
			f2.setText("");
			f3.setText("");
			
			// 2. 레시피등록 패널 초기화
			p3.removeAll();          // p3 안의 모든 컴포넌트(추가된 줄 포함) 제거
			recipeFields.clear();    // 텍스트 필드 리스트 비우기 (다음 추가 시 다시 1번부터 시작)
			initRecipeHeader();      // 상단 제목과 추가 버튼 다시 배치
			p3.revalidate();         // 레이아웃 재계산
			p3.repaint();            // 화면 다시 그리기
		} else if (s.equals(ts.t18())) {
			int rowIndex = recipeFields.size() + 1;

			// JLabel과 JTextField 생성
			JLabel numLabel = new JLabel(rowIndex + ". ");
			JTextField newField = new JTextField(20);
			// BoxLayout에서 텍스트 필드가 세로로 길게 늘어나는 현상 방지
			newField.setMaximumSize(new Dimension(300, 28));
			recipeFields.add(newField);

			// 수평 Box로 "1. "과 텍스트 필드를 한 줄로 배치
			Box rowBox = Box.createHorizontalBox();
			rowBox.setAlignmentX(Component.CENTER_ALIGNMENT);
			rowBox.add(numLabel);
			rowBox.add(newField);

			// p3에 추가 및 화면 갱신
			p3.add(rowBox);
			p3.add(Box.createVerticalStrut(5)); // 줄 간격 여백
			p3.revalidate();
			p3.repaint();
		}
//		물품 제거 리스트 제거 버튼
		else if (s.equals(ts.t23())) {
			// 체크된 항목 제거: 반드시 뒤(큰 인덱스)에서 앞으로 순회
			// → 앞에서부터 지우면 뒤 요소들이 한 칸씩 당겨져서 인덱스가 어긋남
			for (int i = radioList.size() - 1; i >= 0; i--) {
				if (radioList.get(i).isSelected()) {
					food.remove(i);   // List<String>   : remove(int index)
					count.remove(i);  // List<Integer>  : i가 int 이므로 '인덱스' 삭제 (값 삭제 아님)
					g.remove(i);
				}
			}
			// 0 1 2 3 4 에서 하나를 지우면 ArrayList가 뒤 요소를 앞으로 당겨 0 1 2 3 이 됨

			updateJpanelP2(); // 남은 데이터로 목록(라디오 버튼)을 다시 그림

			System.out.println("food" + food);
			System.out.println("count" + count);
			System.out.println("g" + g);
		}
	}
//	#Todo 2. 삭제 탭에서 제거시 배열에서 해당 배열 제거
//	#Todo 3. 발주승인 버튼 클릭시 배열에 저장된 데이터 DB로 저장
//	#Todo 4. Db 레시피 테이블에서 레시피 제거 기능 추가
}