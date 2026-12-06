package view;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import shared.CallBoard;
import thread.CallDisplay;

public class PickupBoardWin extends JFrame {
    private static final int RECENT_MAX = 5;
    private static final Color MAIN = new Color(15, 118, 110);

    private JLabel lblNumber;
    private JLabel lblMessage;
    private JLabel[] lblRecent = new JLabel[RECENT_MAX];
    private LinkedList<Integer> recent = new LinkedList<>();
    private CallDisplay display;

    public PickupBoardWin(CallBoard board) {
        setTitle("스마트 카페 - 주문번호 호출 화면");
        setSize(700, 500);
        setLocation(1000, 50);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 상단 타이틀 영역
        JLabel lblTitle = new JLabel("음료가 준비되었습니다", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 32));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(MAIN);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        add(lblTitle, BorderLayout.NORTH);

        // 중앙 현재 호출 번호 및 안내 문구 영역
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Color.WHITE);

        lblNumber = new JLabel("-", SwingConstants.CENTER);
        lblNumber.setFont(new Font("SansSerif", Font.BOLD, 140));
        lblNumber.setForeground(MAIN);

        lblMessage = new JLabel("호출 대기 중", SwingConstants.CENTER);
        lblMessage.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblMessage.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        center.add(lblNumber, BorderLayout.CENTER);
        center.add(lblMessage, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // 하단 최근 호출 5개 영역
        JPanel south = new JPanel(new GridLayout(1, RECENT_MAX + 1, 6, 0));
        south.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel lblRecentTitle = new JLabel("최근 호출", SwingConstants.CENTER);
        lblRecentTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        south.add(lblRecentTitle);

        for (int i = 0; i < RECENT_MAX; i++) {
            lblRecent[i] = new JLabel("", SwingConstants.CENTER);
            lblRecent[i].setFont(new Font("SansSerif", Font.BOLD, 22));
            lblRecent[i].setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
            south.add(lblRecent[i]);
        }
        add(south, BorderLayout.SOUTH);

        // 호출 표시 스레드 시작
        display = new CallDisplay(board, this::showNumber);
        display.start();
    }

    private void showNumber(int orderNo) {
        SwingUtilities.invokeLater(() -> {
            recent.remove(Integer.valueOf(orderNo));
            recent.addFirst(orderNo);
            while (recent.size() > RECENT_MAX) {
                recent.removeLast();
            }

            lblNumber.setText(String.valueOf(orderNo));
            lblMessage.setText(orderNo + "번 고객님, 음료가 준비되었습니다");

            for (int i = 0; i < RECENT_MAX; i++) {
                lblRecent[i].setText(i < recent.size() ? recent.get(i) + "번" : "");
            }
        });
    }
}
