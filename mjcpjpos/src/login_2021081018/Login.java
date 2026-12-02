package login_2021081018;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

class LoginWin extends JFrame implements ActionListener{
	JTextField StaffID; JPasswordField passwd; 
	JButton btn;  JLabel jl3 = new JLabel(""); int failedCnt = 0;
	LoginWin(){
		setTitle("LoginWin");
		Container ct;
		JPanel ui = new JPanel();
		JPanel ux = new JPanel();
		JLabel jl1 = new JLabel("사원번호");
		JLabel jl2 = new JLabel("비밀번호");
		StaffID = new JTextField(20);
		passwd = new JPasswordField(20);
		btn = new JButton("시스템 로그인");
		StaffID.addActionListener(this);
		passwd.addActionListener(this);
		btn.addActionListener(this);
		
		
		JLabel brand = new JLabel("SMART CAFE");
		brand.setHorizontalAlignment(SwingConstants.CENTER); // 중앙정렬
		JLabel sub = new JLabel("카페 운영 시스템 로그인");
		sub.setHorizontalAlignment(SwingConstants.CENTER);   // 중앙정렬
		JLabel dummy1 = new JLabel("");
		JLabel dummy2 = new JLabel("");
		JLabel dummy3 = new JLabel("");  // 각 더미들
		ui.setLayout(new GridLayout(5,1,20,8));
		ui.add(dummy1); ui.add(brand); ui.add(sub); ui.add(dummy2); ui.add(dummy3); // 가상 공간을 통해 가운데 배치
		ui.setBackground(new Color(59,39,28));
		brand.setForeground(Color.WHITE);
		sub.setForeground(Color.WHITE);
		sub.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80)); // UI가 차지하는 비율을 늘리기 위한 여백 조성
		
		ux.setLayout(new GridLayout(6,1,40,10));
		ux.add(jl1); ux.add(StaffID); ux.add(jl2); ux.add(passwd); ux.add(btn); ux.add(jl3); 
		add(ui, BorderLayout.WEST); add(ux, BorderLayout.CENTER);
		ux.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 80));  // 각 필드들이 우측 벽에 붙는 것을 방지하기 위한 여백 조성
		btn.setBackground(new Color(20, 118, 108));
		btn.setForeground(Color.WHITE);
	}
	public void actionPerformed(ActionEvent ae) {
		int t_id; String t_passwd="";  
		String strSQL;
		String s = ae.getActionCommand(); 
		if(s.equals("시스템 로그인")) {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			System.err.println("jdbc 드라이버 로드 성공");
		}catch(ClassNotFoundException e) {
			System.err.println("드라이버 로드 실패");
		}
		try {
			Connection con=DriverManager.getConnection // 한줄로 작성할 것
					("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root",
					"0615");
			System.out.println("db 연결 완료");
			Statement dbSt = con.createStatement();
			System.out.print("jdbc 드라이버 정상 연결");
			t_id=Integer.parseInt(StaffID.getText()); t_passwd=passwd.getText();
			strSQL = "select * from staff where staff_id ="+t_id+" and "
					+ "password ='"+t_passwd+"';";
			ResultSet result = dbSt.executeQuery(strSQL);
			if(result.next()) {
				//다음 창 띄우기
				failedCnt= 0;
			}else {
				failedCnt++;
				jl3.setText("사원번호 또는 비밀번호가 일치하지 않습니다. ("+failedCnt+"/3)");
				if(failedCnt == 3) {
					btn.setEnabled(false);
					jl3.setText("로그인 잠금 : 30초 후 다시 시도하세요.");
					try {
					    Thread.sleep(30 * 1000);
					} catch (InterruptedException e) {
					    Thread.currentThread().interrupt();
					}btn.setEnabled(true);
					failedCnt=0;
				}
			}
		}catch(SQLException e) {
			System.out.println("SQLException : "+e.getMessage());
		}catch(NumberFormatException e) {
			jl3.setText("사원번호는 숫자로 입력하세요");
		}
		}
	}
}
public class Login {
	public static void main(String[] args) {
		LoginWin lg = new LoginWin();
		lg.setTitle("Dd");
		lg.setSize(750,400);
		lg.setLocation(200,200);
		lg.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		lg.setVisible(true);
		
	}
}
