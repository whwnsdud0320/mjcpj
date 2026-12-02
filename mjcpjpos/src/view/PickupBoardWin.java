package view;

import javax.swing.*;
import shared.CallBoard;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class PickupBoardWin extends JFrame {
    private JLabel lblNumber;
    private Set<Integer> shownOrders = new HashSet<>();

    private String url = "jdbc:mysql://localhost:3306/mjcpos?serverTimezone=Asia/Seoul&useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8";
    private String user = "root";
    private String pass = "0918";

    public PickupBoardWin(CallBoard board) {
        setTitle("스마트 카페 - 주문번호 호출 화면");
        setSize(700, 500);
        setLocation(1000, 50);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel pnlHeader = new JPanel();
        JLabel lblTitle = new JLabel("음료가 준비되었습니다", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 36));
        lblTitle.setForeground(new Color(15, 118, 110));
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        lblNumber = new JLabel("호출 대기 중", SwingConstants.CENTER);
        lblNumber.setFont(new Font("SansSerif", Font.BOLD, 40));
        add(lblNumber, BorderLayout.CENTER);

        new Thread(() -> {
            while (true) {
                int orderNo = fetchNextReadyOrder();
                if (orderNo != -1) {
                    SwingUtilities.invokeLater(() ->
                        lblNumber.setText(orderNo + "번 고객님, 음료가 준비되었습니다")
                    );
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();
    }

    private int fetchNextReadyOrder() {
        String sql = "SELECT ORDER_NO FROM SELL " +
                     "WHERE DATE(SELL_TIME) = CURDATE() AND ORDER_STATUS = '완료' " +
                     "ORDER BY SELL_ID ASC";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, user, pass);
            PreparedStatement pstmt = con.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int orderNo = rs.getInt("ORDER_NO");
                if (!shownOrders.contains(orderNo)) {
                    shownOrders.add(orderNo);
                    rs.close();
                    pstmt.close();
                    con.close();
                    return orderNo;
                }
            }

            rs.close();
            pstmt.close();
            con.close();
        } catch (Exception e) {
            SwingUtilities.invokeLater(() ->
                lblNumber.setText("DB 조회 오류: " + e.getMessage())
            );
        }
        return 0;
    }
}
