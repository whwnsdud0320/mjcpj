package mjcpjpos.owner.order;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.TextField;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

class GirdeLayoutUp extends JPanel {
	GirdeLayoutUp() {
    	TextSettings ts = new TextSettings();
		setLayout(new GridLayout(2, 5));
		
        
		JLabel l1 = new JLabel();
		l1.setText(ts.t1());
		add(l1);
		
		add(new JLabel(""));
		add(new JLabel(""));
		add(new JLabel(""));
		add(new JLabel(""));
		
		JLabel l2 = new JLabel();
		l2.setText(ts.t2());
		add(l2);
		
		add(new JLabel(""));
		add(new JLabel(""));
		
		JComboBox<String> b2 = new JComboBox<String> (ts.t3());
		add(b2);
		
		JButton b1 = new JButton();
		b1.setText(ts.t4());
		add(b1);
	}
}

class GirdeLayoutUp2 extends JPanel {
	ColorSettings cs = new ColorSettings();
	TextSettings ts = new TextSettings();
	
	GirdeLayoutUp2() {
		//메인 패널은 가로로 3칸
		setLayout(new GridLayout(1, 3, 10, 0)); // (행, 열, 가로간격, 세로간격)
		setBackground(cs.getBeige());
		
		//글씨들을 담을 컨테이너
		JPanel p1 = new JPanel();
		JPanel p2 = new JPanel();
		JPanel p3 = new JPanel();
		
		p1.setBackground(cs.getWhite());
		p2.setBackground(cs.getWhite());
		p3.setBackground(cs.getWhite());

		// 해당 레이아웃이 적용될 패널 설정
		p1.setLayout(new BoxLayout(p1, BoxLayout.Y_AXIS));
		p2.setLayout(new BoxLayout(p2, BoxLayout.Y_AXIS));
		p3.setLayout(new BoxLayout(p3, BoxLayout.Y_AXIS));
		
		p1.setBackground(cs.getWhite());
		p2.setBackground(cs.getWhite());
		p3.setBackground(cs.getWhite());

		JLabel p1l1 = new JLabel();
		JLabel p1l2 = new JLabel();
		JLabel p2l1 = new JLabel();
		JLabel p2l2 = new JLabel();
		JLabel p3l1 = new JLabel();
		JLabel p3l2 = new JLabel();

		// 왼쪽 정렬 설정
		p1l1.setAlignmentX(Component.CENTER_ALIGNMENT);
		p1l2.setAlignmentX(Component.CENTER_ALIGNMENT);
		p2l1.setAlignmentX(Component.CENTER_ALIGNMENT);
		p2l2.setAlignmentX(Component.CENTER_ALIGNMENT);
		p3l1.setAlignmentX(Component.CENTER_ALIGNMENT);
		p3l2.setAlignmentX(Component.CENTER_ALIGNMENT);

		p1l1.setText(ts.t5());
		p1l2.setText(ts.n1());
		p2l1.setText(ts.t6());
		p2l2.setText(ts.n2());
		p3l1.setText(ts.t7());
		p3l2.setText(ts.n3());


		p1.add(p1l1);
		p1.add(Box.createVerticalStrut(5)); // 글자 사이의 간격 5px
		p1.add(p1l2);
		p2.add(p2l1);
		p2.add(Box.createVerticalStrut(5)); // 글자 사이의 간격 5px
		p2.add(p2l2);
		p3.add(p3l1);
		p3.add(Box.createVerticalStrut(5)); // 글자 사이의 간격 5px
		p3.add(p3l2);
		
		add(p1);
		add(p2);
		add(p3);

		
	}
	
}

class GirdeLayoutSouth extends JPanel implements ActionListener {
	ColorSettings cs = new ColorSettings();
	TextSettings ts = new TextSettings();
	GirdeLayoutSouth() {
		setLayout(new GridLayout(1, 4));
		setBackground(cs.getBeige());
		
		
		JButton b1 = new JButton();
		b1.setText(ts.t8());
		b1.addActionListener(this);
		add(b1);
		
		JButton b2 = new JButton();
		b2.setText(ts.t9());
		b2.addActionListener(this);
		add(b2);
		
		JButton b3 = new JButton();
		b3.setText(ts.t10());
		b3.addActionListener(this);
		add(b3);
		
		JButton b4 = new JButton();
		b4.setText(ts.t11());
		b4.addActionListener(this);
		add(b4);
	}
	
	public void actionPerformed (ActionEvent ae) {
		String s = ae.getActionCommand();
		
		if (s.equals(ts.t8())) {
			PopUp md = new PopUp(null, ts.t8(), true, ts.t8());
			md.setVisible(true);
			
		} else if (s.equals(ts.t9())) {
			
		} else if (s.equals(ts.t10())) {
			
		} else if (s.equals(ts.t11())) {
			
		}
		
	}
}

class FlowLayoutSouthUp extends JPanel {
	FlowLayoutSouthUp() {
    	ColorSettings cs = new ColorSettings();
    	TextSettings ts = new TextSettings();
		setLayout(new FlowLayout());
		setBackground(cs.getBeige());
		
		JButton b1 = new JButton();
		b1.setText(ts.t12());
		add(b1);
		
		JButton b2 = new JButton();
		b2.setText(ts.t13());
		add(b2);
		
		JButton b3 = new JButton();
		b3.setText(ts.t14());
		add(b3);
	}
}
class GrideLayoutCenter extends JPanel {
    GrideLayoutCenter() {
    	ColorSettings cs = new ColorSettings();
        GirdeLayoutUp2 g1 = new GirdeLayoutUp2(); //위쪽 관리 품목 그리드 레이아웃 센터안의 그리드레이아웃 위쪽
        
        setLayout(new BorderLayout());

        JPanel p1 = new JPanel();
        JPanel p2 = new JPanel();
        JPanel p3 = new JPanel();

        p1.setBackground(cs.getBeige());
        p2.setBackground(cs.getBeige());
        p3.setBackground(cs.getWhite());

        add(g1, BorderLayout.NORTH);
        add(p1, BorderLayout.WEST);
        add(p2, BorderLayout.EAST);
        add(p3, BorderLayout.CENTER);
    }
}

public class order extends JPanel {
    public order() {
    	ColorSettings cs = new ColorSettings();
        setBackground(cs.getBeige());
        setLayout(new BorderLayout());
        
        // 화면에 띄울 재고발주 텍스트 레이블 생성
        GirdeLayoutUp g1 = new GirdeLayoutUp(); // 위쪽 관리 품목1
        
        GrideLayoutCenter g3 = new GrideLayoutCenter();// 중앙 범위
        
        
		JPanel p1 = new JPanel();
		p1.setLayout(new GridLayout(2, 1));
        GirdeLayoutSouth g2 = new GirdeLayoutSouth(); // 하단 범위
        FlowLayoutSouthUp f1 = new FlowLayoutSouthUp();// 하단 위 범위
        p1.add(f1); p1.add(g2);
        
        
        g1.setBackground(cs.getBeige()); // 범위 확인용
        
        add(g1, BorderLayout.NORTH);
        add(g3, BorderLayout.CENTER);
        add(p1, BorderLayout.SOUTH);
    }
}
