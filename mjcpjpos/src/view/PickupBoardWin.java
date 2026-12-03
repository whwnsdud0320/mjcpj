package view;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedList;

import shared.CallBoard;
import thread.CallDisplay;

// ============================================================
// [화면 4] 주문번호 호출 화면 — 원작성 : 박윤정
//
// [수정 12/3 조준영] 호출 번호가 바로바로 안 뜨던 문제 수정
//  원인 : ① 1초마다 DB에서 '완료' 주문을 읽어 오늘 예전에 끝난 주문부터 하나씩 보여 줌(밀려서 늦게 뜸)
//         ② 프로그램을 다시 켜면 주문번호가 1번부터 다시 나와, 이미 보여 준 번호는 건너뜀
//         ③ DB 비밀번호가 코드에 "0918"로 들어 있어 다른 컴퓨터에서는 DB 오류
//  해결 : 계획서 표 14대로 CallBoard(공유 자원) + CallDisplay(스레드)를 사용
//         POS에서 [제조 완료]를 누르는 순간 callOrder() → notifyAll() → 이 화면에 즉시 표시
//         (DB를 읽지 않으므로 비밀번호도 필요 없음)
//  화면 : 가운데 방금 호출한 번호를 크게, 아래에 최근 호출 번호 5개
//  배치 : JFrame(BorderLayout) — NORTH 안내 문구, CENTER 큰 번호, SOUTH 최근 번호(GridLayout)
// ============================================================
public class PickupBoardWin extends JFrame {

    // [수정 12/3 조준영] DB 접속 정보(url·user·pass)와 shownOrders 삭제 → 최근 호출 목록으로 대체
    private static final int RECENT_MAX = 5;
    private static final Color MAIN = new Color(15, 118, 110);

    private JLabel lblNumber, lblMessage;
    private JLabel[] lblRecent = new JLabel[RECENT_MAX];
    private LinkedList<Integer> recent = new LinkedList<>();
    private CallDisplay display;

    public PickupBoardWin(CallBoard board) {
        setTitle("스마트 카페 - 주문번호 호출 화면");
        setSize(700, 500);
        setLocation(1000, 50);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // [수정 12/3 조준영] 위 안내 문구 색·크기 변경
        JLabel lblTitle = new JLabel("음료가 준비되었습니다", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 32));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(MAIN);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        add(lblTitle, BorderLayout.NORTH);

        // [수정 12/3 조준영] 가운데 : 번호를 크게(140) + 안내 문구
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

        // [추가 12/3 조준영] 아래 : 최근 호출 번호 5개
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

        // [수정 12/3 조준영] DB를 1초마다 읽던 스레드 → CallDisplay 스레드로 교체
        // 호출 표시 스레드 시작 : 번호가 들어올 때까지 wait() → 들어오면 showNumber()
        display = new CallDisplay(board, this::showNumber);
        display.start();
    }

    // [추가 12/3 조준영] CallDisplay 스레드가 부른다 (fetchNextReadyOrder() 메소드는 삭제)
    // → 화면은 invokeLater로 바꾼다
    private void showNumber(int orderNo) {
        SwingUtilities.invokeLater(() -> {
            Toolkit.getDefaultToolkit().beep();
            // 방금 번호를 최근 목록 맨 앞으로 (같은 번호를 다시 부르면 앞으로 옮김)
            recent.remove(Integer.valueOf(orderNo));
            recent.addFirst(orderNo);
            while (recent.size() > RECENT_MAX) recent.removeLast();

            lblNumber.setText(String.valueOf(orderNo));
            lblMessage.setText(orderNo + "번 고객님, 음료가 준비되었습니다");
            for (int i = 0; i < RECENT_MAX; i++) {
                lblRecent[i].setText(i < recent.size() ? recent.get(i) + "번" : "");
            }
        });
    }
}
