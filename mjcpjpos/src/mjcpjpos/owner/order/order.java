package mjcpjpos.owner.order;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

class GirdeLayoutUp extends JPanel {
	GirdeLayoutUp() {
		setLayout(new GridLayout(2, 5));
        
		JLabel l1 = new JLabel();
		l1.setText("원자재 재고-발주");
		add(l1);
		
		add(new JLabel(""));
		add(new JLabel(""));
		add(new JLabel(""));
		add(new JLabel(""));
		
		JLabel l2 = new JLabel();
		l2.setText("안전재고 대비잔여 수준을 확인하고 입고를 처리");
		add(l2);
		
		add(new JLabel(""));
		add(new JLabel(""));
		
		JButton b2 = new JButton();
		b2.setText("전체분류");
		add(b2);
		
		JButton b1 = new JButton();
		b1.setText("새로고침");
		add(b1);
	}
}

class GirdeLayoutSouth extends JPanel {
	GirdeLayoutSouth() {
		setLayout(new GridLayout(1, 4));
		
		JButton b1 = new JButton();
		b1.setText("물품등록");
		add(b1);
		
		JButton b2 = new JButton();
		b2.setText("품목삭제");
		add(b2);
		
		JButton b3 = new JButton();
		b3.setText("레시피관리");
		add(b3);
		
		JButton b4 = new JButton();
		b4.setText("동시주문시험");
		add(b4);
	}
}

class FlowLayoutSouthUp extends JPanel {
	FlowLayoutSouthUp() {
		setLayout(new FlowLayout());
		
		JButton b1 = new JButton();
		b1.setText("품목");
		add(b1);
		
		JButton b2 = new JButton();
		b2.setText("입고수량");
		add(b2);
		
		JButton b3 = new JButton();
		b3.setText("발주승인");
		add(b3);
	}
}
class GrideLayoutCenter extends JPanel {
    GrideLayoutCenter() {
        setLayout(new BorderLayout());

        JPanel p1 = new JPanel();
        JPanel p2 = new JPanel();
        JPanel p3 = new JPanel();

        p1.setBackground(Color.DARK_GRAY);
        p2.setBackground(Color.YELLOW);
        p3.setBackground(Color.MAGENTA);

        add(p1, BorderLayout.WEST);
        add(p2, BorderLayout.EAST);
        add(p3, BorderLayout.CENTER);
    }
}
public class order extends JPanel {
    public order() {
    	
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        // 화면에 띄울 재고발주 텍스트 레이블 생성
        GirdeLayoutUp g1 = new GirdeLayoutUp(); // 위쪽 관리 품목1
        
        GrideLayoutCenter g3 = new GrideLayoutCenter();// 중앙 범위
        
		JPanel p1 = new JPanel();
		p1.setLayout(new GridLayout(2, 1));
        GirdeLayoutSouth g2 = new GirdeLayoutSouth(); // 하단 범위
        FlowLayoutSouthUp f1 = new FlowLayoutSouthUp();// 하단 위 범위
        p1.add(f1); p1.add(g2);
        
        
        g1.setBackground(Color.blue); // 범위 확인용
        p1.setBackground(Color.green); // 범위 확인용
        
        add(g1, BorderLayout.NORTH);
        add(g3, BorderLayout.CENTER);
        add(p1, BorderLayout.SOUTH);
    }
}
