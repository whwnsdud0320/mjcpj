package thread;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

// 로그인 3회 실패 시 30초 잠금 스레드 — 개발자: 김성진
//  - 로그인 버튼을 막고, 1초마다 남은 시간을 라벨에 표시한다 (sleep)
//  - 30초가 지나면 버튼을 다시 켠다
//  - 화면 스레드와 따로 돌기 때문에 잠금 중에도 프로그램이 멈추지 않는다
public class LoginLockTimer extends Thread {
    private static final int LOCK_SECONDS = 30;
    private JButton btnLogin;
    private JLabel lblStatus;

    public LoginLockTimer(JButton btnLogin, JLabel lblStatus) {
        this.btnLogin = btnLogin;
        this.lblStatus = lblStatus;
    }

    @Override
    public void run() {
        SwingUtilities.invokeLater(() -> btnLogin.setEnabled(false));
        try {
            for (int sec = LOCK_SECONDS; sec > 0; sec--) {
                final int remain = sec;
                SwingUtilities.invokeLater(() ->
                        lblStatus.setText("로그인 잠금 : " + remain + "초 후 다시 시도하세요."));
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        SwingUtilities.invokeLater(() -> {
            btnLogin.setEnabled(true);
            lblStatus.setText("직원·관리자 계정으로 로그인하세요.");
        });
    }
}