package view;
import db.DBConnection;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import java.awt.event.*;
import javax.swing.table.*;
import java.util.*;

public class SalesChartWin extends JPanel implements ActionListener{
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
	
	public SalesChartWin(){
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
		
		try (Connection con = DBConnection.getConnection();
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
			
			try (Connection con = DBConnection.getConnection();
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

			try (Connection con = DBConnection.getConnection();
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
