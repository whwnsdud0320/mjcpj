package Admin_2021081018;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import java.awt.event.*;
import javax.swing.table.*;
import java.util.*;

class adminTap extends JFrame{
	adminTap(){
		JTabbedPane pane = new JTabbedPane();
		pane.addTab("직원 및 근태", new attendance());
		pane.addTab("매출 분석", new sales());
		add(pane);
	}
}
class attendance extends JPanel implements ActionListener{
	Vector<String> leftColumn = new Vector();
	Vector<String> rightColumn = new Vector();
	Vector<Vector<String>> leftRowData = new Vector();
	Vector<Vector<String>> rightRowData = new Vector();
	DefaultTableModel leftModel; JTable leftTable;
	DefaultTableModel rightModel; JTable rightTable;
	String formatHMS(int h, int m, int s) {return String.format("%02d:%02d:%02d",h,m,s);}
	JLabel rightBottom;
	String[] access = {"직원","아르바이트"};
	JButton jbtn1=new JButton("등록"); JButton jbtn2=new JButton("수정"); JButton jbtn3=new JButton("퇴사 처리");
	JButton jbtn4=new JButton("삭제"); JButton jbtn5=new JButton("근태 수정");
	JComboBox inAccess = new JComboBox(access);
	JTextField inName, inTel, inPasswd, inWage;
	String selectedStaffId = null;
	attendance(){
		setLayout(new BorderLayout());
		
		JPanel leftPanel = new JPanel(new BorderLayout());
		
		leftColumn.add("사번");leftColumn.add("이름");leftColumn.add("권한");
		leftColumn.add("시급");leftColumn.add("상태");
		leftModel = new DefaultTableModel(leftRowData,leftColumn){
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		leftTable = new JTable(leftModel);
		JScrollPane leftTableSP = new JScrollPane(leftTable);
		JLabel leftBottom = new JLabel("근무 시간 = (퇴근 시×3600 + 분×60 + 초 − 출근 시×3600 − 분×60 − 초) ÷ 60 → 퇴근할 때 자동 저장");
		leftPanel.add(leftTableSP,BorderLayout.CENTER);
		leftPanel.add(leftBottom,BorderLayout.SOUTH);
				
		JPanel rightPanel = new JPanel(new BorderLayout());
		rightColumn.add("근무일");rightColumn.add("출근 시분초");rightColumn.add("퇴근 시분초");
		rightColumn.add("근무(분)");rightColumn.add("일급");
		rightModel = new DefaultTableModel(rightRowData,rightColumn);
		rightTable = new JTable(rightModel);
		JScrollPane rightTableSP = new JScrollPane(rightTable);
		rightBottom = new JLabel("월 급여 합계 0원");
		rightPanel.add(rightTableSP,BorderLayout.CENTER);
		rightPanel.add(rightBottom,BorderLayout.SOUTH);
		
		JPanel staffPanel = new JPanel(new GridLayout(2,5,6,6));
		staffPanel.setBorder(BorderFactory.createEmptyBorder(4,8,8,8));
		inName = new JTextField(); inTel = new JTextField();
		inPasswd = new JTextField(); inWage = new JTextField();
		inName.setText("이름"); inTel.setText("연락처");
		inPasswd.setText("비밀번호"); inWage.setText("시급");
		staffPanel.add(inName);
		staffPanel.add(inTel);
		staffPanel.add(inPasswd);
		staffPanel.add(inAccess);
		staffPanel.add(inWage);

		staffPanel.add(jbtn1);
		staffPanel.add(jbtn2);
		staffPanel.add(jbtn3);
		staffPanel.add(jbtn4);
		staffPanel.add(jbtn5);

		add(staffPanel, BorderLayout.SOUTH);
		jbtn1.addActionListener(this);
		jbtn2.addActionListener(this);
		jbtn3.addActionListener(this);
		jbtn4.addActionListener(this);
		jbtn5.addActionListener(this);

		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,leftPanel,rightPanel);
		split.setResizeWeight(0.5);
		split.setDividerLocation(340);
		add(split, BorderLayout.CENTER);
		
		leftTable.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int selectedRow = leftTable.getSelectedRow();
				if(selectedRow != -1) {
					String staff_id = leftModel.getValueAt(selectedRow,0).toString();
					String name = leftModel.getValueAt(selectedRow, 1).toString();
					int hourly_wage = parseIntSafe(leftModel.getValueAt(selectedRow, 3).toString());
					selectedStaffId = staff_id;
					loadAttendance(staff_id,name,hourly_wage);
				}
			}
		});
		loadstaff();
	}
	void loadstaff() {
		leftRowData.clear();
		Connection con = null;
		Statement dbSt = null;
		ResultSet rs = null;
		try {
			con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root",
					"0615");
			System.out.println("db 연결 완료");
			dbSt = con.createStatement();
			System.out.println("jdbc 드라이버 정상 연결");

			String sql = "SELECT DISTINCT s.STAFF_ID, s.NAME, s.ROLE, s.HOURLY_WAGE, s.STATUS "
					   + "FROM STAFF s "
					   + "INNER JOIN ATTENDANCE a ON s.STAFF_ID = a.STAFF_ID "
					   + "ORDER BY s.STAFF_ID";
			rs = dbSt.executeQuery(sql);

			while (rs.next()) {
				Vector<String> row = new Vector<>();
				row.add(rs.getString("staff_id"));
				row.add(rs.getString("name"));
				row.add(rs.getString("role"));
				row.add(String.format("%,d", rs.getInt("hourly_wage")));
				row.add(rs.getInt("status") == 1?"재직":"퇴사");
				leftRowData.add(row);
			}

			leftModel.fireTableDataChanged();
		} catch (SQLException e) {
			System.out.println("SQLException : " + e.getMessage());
			JOptionPane.showMessageDialog(this, "직원 정보 조회 실패: " + e.getMessage());
		} finally {
			closeQuietly(rs, dbSt, con);
		}
	}
	
	void loadAttendance(String staff_id,String name,int hourly_wage) {
		rightRowData.clear();
		long totalPay = 0;
		Connection con = null;
		Statement dbSt = null;
		ResultSet rs = null;

		try {
			con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root",
					"0615");
			System.out.println("db 연결 완료");
			dbSt = con.createStatement();
			System.out.println("jdbc 드라이버 정상 연결");

			String sql = "SELECT work_date, in_hour, in_min, in_sec, out_hour, out_min, out_sec, work_minutes "
					   + "FROM ATTENDANCE WHERE staff_id = '" + staff_id.replace("'", "''") + "'";
			rs = dbSt.executeQuery(sql);

			while (rs.next()) {
				String workDate = rs.getString("work_date");
				String inTime = formatHMS(rs.getInt("in_hour"), rs.getInt("in_min"), rs.getInt("in_sec"));
				String outTime = formatHMS(rs.getInt("out_hour"), rs.getInt("out_min"), rs.getInt("out_sec"));
				int minutes = rs.getInt("work_minutes");

				long dailyPay = Math.round((minutes / 60.0) * hourly_wage);
				totalPay += dailyPay;

				Vector<String> row = new Vector<>();
				row.add(workDate);
				row.add(inTime);
				row.add(outTime);
				row.add(String.valueOf(minutes));
				row.add(String.format("%,d원", dailyPay));
				rightRowData.add(row);
			}
			rightModel.fireTableDataChanged();
			rightBottom.setText(String.format("월 급여 합계 %,d원", totalPay));
		} catch (SQLException e) {
			System.out.println("SQLException : " + e.getMessage());
			JOptionPane.showMessageDialog(this, "근태 정보 조회 실패: " + e.getMessage());
		} finally {
			closeQuietly(rs, dbSt, con);
		}
	}
	int parseIntSafe(String text) {
		try {
			return Integer.parseInt(text.replaceAll("[^0-9-]", ""));
		} catch (Exception e) {
			return 0;
		}
	}
	private void closeQuietly(ResultSet rs, Statement st, Connection con) {
		try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
		try { if (st != null) st.close(); } catch (SQLException ignored) {}
		try { if (con != null) con.close(); } catch (SQLException ignored) {}
	}
	public void actionPerformed(ActionEvent ae) {
		Object src = ae.getSource();
		if (src == jbtn1) {
			insertStaff();
		} else if (src == jbtn2) {
			updateStaff();
		} else if (src == jbtn3) {
			resignStaff();
		} else if (src == jbtn4) {
			deleteStaff();
		} else if (src == jbtn5) {
			editAttendance();
		}
	}
	void insertStaff() {
		String name = inName.getText();
		String tel = inTel.getText();
		String passwd = inPasswd.getText();
		String role = inAccess.getSelectedItem().toString();
		int wage = parseIntSafe(inWage.getText());
		if (tel.equals("연락처")) tel = "";
		if (passwd.equals("비밀번호")) passwd = "";
		String sql = "INSERT INTO STAFF (NAME, PHONE, PASSWORD, ROLE, HOURLY_WAGE, STATUS) VALUES (?, ?, ?, ?, ?, 1)";
		try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root", "0615");
				 PreparedStatement pstmt = con.prepareStatement(sql)) {
				pstmt.setString(1, name);
				pstmt.setString(2, tel);
				pstmt.setString(3, passwd);
				pstmt.setString(4, role);
				pstmt.setInt(5, wage);
				pstmt.executeUpdate();
				JOptionPane.showMessageDialog(this, "직원 등록 완료");
				loadstaff();
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(this, "직원 등록 실패: " + e.getMessage());
			}
	}
	void updateStaff() {
		String name = inName.getText();
		String role = inAccess.getSelectedItem().toString();
		int wage = parseIntSafe(inWage.getText());
		String sql = "UPDATE STAFF SET NAME = ?, ROLE = ?, HOURLY_WAGE = ? WHERE STAFF_ID = ?";
		try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root", "0615");
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, name);
			pstmt.setString(2, role);
			pstmt.setInt(3, wage);
			pstmt.setInt(4, Integer.parseInt(selectedStaffId));
			pstmt.executeUpdate();
			JOptionPane.showMessageDialog(this, "직원 수정 완료");
			loadstaff();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "직원 수정 실패: " + e.getMessage());
		}
	}
	void resignStaff() {
		String sql = "UPDATE STAFF SET STATUS = 0 WHERE STAFF_ID = ?";
		try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root", "0615");
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, Integer.parseInt(selectedStaffId));
			pstmt.executeUpdate();
			JOptionPane.showMessageDialog(this, "퇴사 처리 완료");
			loadstaff();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "퇴사 처리 실패: " + e.getMessage());
		}
	}
		void deleteStaff() {
			int confirm = JOptionPane.showConfirmDialog(this, "선택한 직원을 삭제하시겠습니까?", "삭제 확인", JOptionPane.YES_NO_OPTION);
			if (confirm != JOptionPane.YES_OPTION) return;

			String sql = "DELETE FROM STAFF WHERE STAFF_ID = ?";
			try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root", "0615");
				 PreparedStatement pstmt = con.prepareStatement(sql)) {
				pstmt.setInt(1, Integer.parseInt(selectedStaffId));
				pstmt.executeUpdate();
				selectedStaffId = null;
				rightRowData.clear();
				rightModel.fireTableDataChanged();
				rightBottom.setText("월 급여 합계 0원");
				JOptionPane.showMessageDialog(this, "직원 삭제 완료");
				loadstaff();
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(this, "직원 삭제 실패: " + e.getMessage());
			}
		}
		void editAttendance() {
			int attRow = rightTable.getSelectedRow();
			if (selectedStaffId == null || attRow == -1) {
				JOptionPane.showMessageDialog(this, "우측 근태 테이블에서 수정할 행을 선택해주세요.");
				return;
			}
			String workDate = rightModel.getValueAt(attRow, 0).toString();
			String currentMin = rightModel.getValueAt(attRow, 3).toString();
			String input = JOptionPane.showInputDialog(this, workDate + " 근무 시간(분) 입력:", currentMin);
			if (input == null) return;

			int newMin = Math.max(0, parseIntSafe(input));
			String selectSql = "SELECT IN_HOUR, IN_MIN, IN_SEC FROM ATTENDANCE WHERE STAFF_ID = ? AND WORK_DATE = ?";
			String updateSql = "UPDATE ATTENDANCE SET WORK_MINUTES = ?, OUT_HOUR = ?, OUT_MIN = ?, OUT_SEC = ? "
					+ "WHERE STAFF_ID = ? AND WORK_DATE = ?";

			try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root", "0615");
				 PreparedStatement selectPstmt = con.prepareStatement(selectSql)) {

				selectPstmt.setString(1, selectedStaffId);
				selectPstmt.setString(2, workDate);

				int inHour = 0, inMin = 0, inSec = 0;
				try (ResultSet rs = selectPstmt.executeQuery()) {
					if (rs.next()) {
						inHour = rs.getInt("IN_HOUR");
						inMin = rs.getInt("IN_MIN");
						inSec = rs.getInt("IN_SEC");
					}
				}

				int totalOutSec = (inHour * 3600 + inMin * 60 + inSec + newMin * 60) % 86400;
				if (totalOutSec < 0) totalOutSec += 86400;
				int newOutHour = totalOutSec / 3600;
				int newOutMin = (totalOutSec % 3600) / 60;
				int newOutSec = totalOutSec % 60;

				try (PreparedStatement updatePstmt = con.prepareStatement(updateSql)) {
					updatePstmt.setInt(1, newMin);
					updatePstmt.setInt(2, newOutHour);
					updatePstmt.setInt(3, newOutMin);
					updatePstmt.setInt(4, newOutSec);
					updatePstmt.setString(5, selectedStaffId);
					updatePstmt.setString(6, workDate);
					updatePstmt.executeUpdate();
				}

				int row = leftTable.getSelectedRow();
				int wage = (row != -1) ? parseIntSafe(leftModel.getValueAt(row, 3).toString()) : 0;
				String name = (row != -1) ? leftModel.getValueAt(row, 1).toString() : "";
				loadAttendance(selectedStaffId, name, wage);
				JOptionPane.showMessageDialog(this, "근태 수정 완료");
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(this, "근태 수정 실패: " + e.getMessage());
			}
		}
}
class sales extends JPanel implements ActionListener{
	JComboBox selYear = new JComboBox(new String[]{"2025","2026"});
	JComboBox selMonth = new JComboBox(new String[] {"1","2","3","4","5","6","7","8","9","10","11","12"});
	JComboBox selDate = new JComboBox(new String[] {"1","2","3","4","5","6","7","8","9","10","11","12",
			"13","14","15","16","17","18","19","20","21","22","23","24","25","26","27","28","29","30","31"});
	JComboBox selDayMonth =new JComboBox((new String[] {"일별","월별"}));
	JButton btn = new JButton("조회");
	JProgressBar morningBar = new JProgressBar(0,100);
	JProgressBar lunchBar = new JProgressBar(0,100);
	JProgressBar afterBar = new JProgressBar(0,100);
	JProgressBar eveningBar = new JProgressBar(0,100);
	JLabel morninglb = new JLabel("07~11시");
	JLabel lunchlb = new JLabel("11~14시");
	JLabel afterlb = new JLabel("14~18시");
	JLabel eveninglb = new JLabel("18~22시");
	Vector<String> tableCol = new Vector<>();
	Vector<Vector<String>> tableRow = new Vector<>();
	DefaultTableModel salesModel;
	JTable salesTable;
	
	sales(){
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
		
		JPanel northPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		selYear.setSelectedItem("2026");
		selMonth.setSelectedItem("12");
		selDate.setSelectedItem("2");
		btn.addActionListener(this);
		
		northPanel.add(selYear);
		northPanel.add(new JLabel("년"));
		northPanel.add(selMonth);
		northPanel.add(new JLabel("월"));
		northPanel.add(selDate);
		northPanel.add(new JLabel("일"));
		northPanel.add(selDayMonth);
		northPanel.add(btn);
		add(northPanel, BorderLayout.NORTH);
		
		JPanel centerPanel = new JPanel(new GridLayout(4,2,10,8));
		initBar(morningBar);
		initBar(lunchBar);
		initBar(afterBar);
		initBar(eveningBar);
		
		centerPanel.add(morninglb); centerPanel.add(morningBar); centerPanel.add(lunchlb);
		centerPanel.add(lunchBar); centerPanel.add(afterlb); centerPanel.add(afterBar);
		centerPanel.add(eveninglb); centerPanel.add(eveningBar);
		add(centerPanel,BorderLayout.CENTER);
		
		tableCol.add("구분");
		tableCol.add("결제 건수");
		tableCol.add("매출액");
		tableCol.add("카드");
		tableCol.add("현금");
		tableCol.add("포인트");
		salesModel = new DefaultTableModel(tableRow, tableCol) {
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		salesTable = new JTable(salesModel);
		JScrollPane tableSP = new JScrollPane(salesTable);
		tableSP.setPreferredSize(new Dimension(0,140));
		add(tableSP, BorderLayout.SOUTH);
		
		loadSalesData(false);		
	}
	void initBar(JProgressBar bar) {
		bar.setStringPainted(true);
		bar.setValue(0);
		bar.setString("0%");
	}
	public void actionPerformed(ActionEvent ae) {
		if(ae.getSource()==btn) {
			loadSalesData(true);
		}
	}
	void loadSalesData(boolean showAlertOnInvalidDate) {
		int year = Integer.parseInt(selYear.getSelectedItem().toString());
		int month = Integer.parseInt(selMonth.getSelectedItem().toString());
		int day = Integer.parseInt(selDate.getSelectedItem().toString());
		String DM = selDayMonth.getSelectedItem().toString();
		
		try {
			java.time.LocalDate.of(year, month, day);
		} catch (java.time.DateTimeException ex) {
			if (showAlertOnInvalidDate) {
				JOptionPane.showMessageDialog(this, "존재하지 않는 날짜입니다. 날짜를 다시 선택해주세요.");
			}
			return;
		}
		String ym = String.format("%04d-%02d", year, month);
		String ymd = String.format("%04d-%02d-%02d", year, month, day);
		String yStr = String.format("%04d", year);
		
		long morningTotalPrice = 0;
		long lunchTotalPrice = 0;
		long afternoonTotalPrice = 0;
		long eveningTotalPrice = 0;
		String barSql = "일별".equals(DM)
				? "SELECT HOUR(SELL_TIME) AS sell_hour, COALESCE(SUM(TOTAL_PRICE), 0) AS total_price " +
				  "FROM SELL WHERE DATE(SELL_TIME) = ? AND PAY_STATUS = '승인' GROUP BY HOUR(SELL_TIME)"
				: "SELECT HOUR(SELL_TIME) AS sell_hour, COALESCE(SUM(TOTAL_PRICE), 0) AS total_price " +
				  "FROM SELL WHERE DATE_FORMAT(SELL_TIME, '%Y-%m') = ? AND PAY_STATUS = '승인' GROUP BY HOUR(SELL_TIME)";
		
		try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root",
				"0615");
				 PreparedStatement pstmt = con.prepareStatement(barSql)) {
				pstmt.setString(1, "일별".equals(DM) ? ymd : ym);
				try (ResultSet rs = pstmt.executeQuery()) {
					while (rs.next()) {
						int sellHour = rs.getInt("sell_hour");
						long totalPrice = rs.getLong("total_price");
						if (sellHour >= 7 && sellHour < 11) morningTotalPrice += totalPrice;
						else if (sellHour >= 11 && sellHour < 14) lunchTotalPrice += totalPrice;
						else if (sellHour >= 14 && sellHour < 18) afternoonTotalPrice += totalPrice;
						else if (sellHour >= 18 && sellHour <= 22) eveningTotalPrice += totalPrice;
					}
				}
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(this, "시간대별 매출 조회 실패: " + e.getMessage());
				return;
			}
		updateHourlyBars(morningTotalPrice, lunchTotalPrice, afternoonTotalPrice, eveningTotalPrice);
		tableRow.clear();
		long sumOrderCount = 0;
		long sumTotalPrice = 0;
		long sumCardAmount = 0;
		long sumCashAmount = 0;
		long sumPointAmount = 0;	
		
		if ("일별".equals(DM)) {
			int lastDay = java.time.YearMonth.of(year, month).lengthOfMonth();
			Map<Integer, long[]> dayStats = new HashMap<>();
			for (int sellDay = 1; sellDay <= lastDay; sellDay++) {
				dayStats.put(sellDay, new long[5]);
			}
			String dailySql = "SELECT DAY(SELL_TIME) AS sell_day, COUNT(*) AS order_count, " +
					"COALESCE(SUM(TOTAL_PRICE), 0) AS total_price, " +
					"COALESCE(SUM(CARD_AMOUNT), 0) AS card_amount, " +
					"COALESCE(SUM(CASH_AMOUNT), 0) AS cash_amount, " +
					"COALESCE(SUM(POINT_AMOUNT), 0) AS point_amount " +
					"FROM SELL WHERE DATE_FORMAT(SELL_TIME, '%Y-%m') = ? AND PAY_STATUS = '승인' " +
					"GROUP BY DAY(SELL_TIME)";
			
			try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root",
					"0615");
					 PreparedStatement pstmt = con.prepareStatement(dailySql)) {
					pstmt.setString(1, ym);
					try (ResultSet rs = pstmt.executeQuery()) {
						while (rs.next()) {
							int sellDay = rs.getInt("sell_day");
							if (dayStats.containsKey(sellDay)) {
								dayStats.put(sellDay, new long[]{
										rs.getLong("order_count"),
										rs.getLong("total_price"),
										rs.getLong("card_amount"),
										rs.getLong("cash_amount"),
										rs.getLong("point_amount")
								});
							}
						}
					}
				} catch (SQLException e) {
					JOptionPane.showMessageDialog(this, "일별 집계 조회 실패: " + e.getMessage());
					return;
				}
			for (int sellDay = 1; sellDay <= lastDay; sellDay++) {
				long[] v = dayStats.get(sellDay);
				sumOrderCount += v[0];
				sumTotalPrice += v[1];
				sumCardAmount += v[2];
				sumCashAmount += v[3];
				sumPointAmount += v[4];
				addSummaryRow(sellDay + "일", v[0], v[1], v[2], v[3], v[4]);
	}
			addSummaryRow("합계", sumOrderCount, sumTotalPrice, sumCardAmount, sumCashAmount, sumPointAmount);
			salesModel.fireTableDataChanged();}
		else {
			Map<Integer, long[]> monthStats = new HashMap<>();
			for (int sellMonth = 1; sellMonth <= 12; sellMonth++) {
				monthStats.put(sellMonth, new long[5]);
			}

			String monthlySql = "SELECT MONTH(SELL_TIME) AS sell_month, COUNT(*) AS order_count, " +
					"COALESCE(SUM(TOTAL_PRICE), 0) AS total_price, " +
					"COALESCE(SUM(CARD_AMOUNT), 0) AS card_amount, " +
					"COALESCE(SUM(CASH_AMOUNT), 0) AS cash_amount, " +
					"COALESCE(SUM(POINT_AMOUNT), 0) AS point_amount " +
					"FROM SELL WHERE YEAR(SELL_TIME) = ? AND PAY_STATUS = '승인' " +
					"GROUP BY MONTH(SELL_TIME)";

			try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_cafe?serverTimezone=UTC", "root",
					"0615");
				 PreparedStatement pstmt = con.prepareStatement(monthlySql)) {
				pstmt.setString(1, yStr);
				try (ResultSet rs = pstmt.executeQuery()) {
					while (rs.next()) {
						int sellMonth = rs.getInt("sell_month");
						if (monthStats.containsKey(sellMonth)) {
							monthStats.put(sellMonth, new long[]{
									rs.getLong("order_count"),
									rs.getLong("total_price"),
									rs.getLong("card_amount"),
									rs.getLong("cash_amount"),
									rs.getLong("point_amount")
							});
						}
					}
				}
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(this, "월별 집계 조회 실패: " + e.getMessage());
				return;
			}

			for (int sellMonth = 1; sellMonth <= 12; sellMonth++) {
				long[] v = monthStats.get(sellMonth);
				sumOrderCount += v[0];
				sumTotalPrice += v[1];
				sumCardAmount += v[2];
				sumCashAmount += v[3];
				sumPointAmount += v[4];
				addSummaryRow(sellMonth + "월", v[0], v[1], v[2], v[3], v[4]);
			}
		}

		addSummaryRow("합계", sumOrderCount, sumTotalPrice, sumCardAmount, sumCashAmount, sumPointAmount);
		salesModel.fireTableDataChanged();
	}
		
		void updateHourlyBars(long morningTotalPrice, long lunchTotalPrice,
				   long afternoonTotalPrice, long eveningTotalPrice) {
			long maxTotalPrice = Math.max(
					Math.max(morningTotalPrice, lunchTotalPrice),
					Math.max(afternoonTotalPrice, eveningTotalPrice)
					);

			morninglb.setText(String.format("오전 07~11시 %,d원", morningTotalPrice));
			lunchlb.setText(String.format("점심 11~14시 %,d원", lunchTotalPrice));
			afterlb.setText(String.format("오후 14~18시 %,d원", afternoonTotalPrice));
			eveninglb.setText(String.format("저녁 18~22시 %,d원", eveningTotalPrice));

			applyBarRatio(morningBar, morningTotalPrice, maxTotalPrice);
			applyBarRatio(lunchBar, lunchTotalPrice, maxTotalPrice);
			applyBarRatio(afterBar, afternoonTotalPrice, maxTotalPrice);
			applyBarRatio(eveningBar, eveningTotalPrice, maxTotalPrice);
		}
		private void applyBarRatio(JProgressBar bar, long value, long max) {
			int pct = (max > 0) ? (int) Math.round(value * 100.0 / max) : 0;
			bar.setValue(pct);
			bar.setString(pct + "%");
		}
		private void addSummaryRow(String label, long orderCount, long totalPrice,
				   long cardAmount, long cashAmount, long pointAmount) {
			Vector<String> row = new Vector<>();
			row.add(label);
			row.add(String.format("%,d건", orderCount));
			row.add(String.format("%,d원", totalPrice));
			row.add(String.format("%,d원", cardAmount));
			row.add(String.format("%,d원", cashAmount));
			row.add(String.format("%,d원", pointAmount));
			tableRow.add(row);
		}
			
			
}
public class Admin {
	public static void main(String[] args) {
		adminTap aTap = new adminTap();
		aTap.setSize(750,400);
		aTap.setLocation(200, 200);
		aTap.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		aTap.setVisible(true);
		
	}
}
