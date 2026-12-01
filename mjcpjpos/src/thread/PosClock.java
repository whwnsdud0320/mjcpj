package thread;

import java.util.Calendar;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

// POS 시계 스레드 (3주차 Runnable 구현, sleep, interrupt)
//  - 1초마다 현재 날짜·시각을 상태 줄 라벨에 표시한다
//  - 로그아웃 때 interrupt()를 받으면 sleep()에서 InterruptedException이 나고 종료한다
public class PosClock implements Runnable {
    private JLabel lblClock;

    public PosClock(JLabel lblClock) {
        this.lblClock = lblClock;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            Calendar now = Calendar.getInstance();
            String text = String.format("%d년 %02d월 %02d일  %02d시 %02d분 %02d초",
                    now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH),
                    now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), now.get(Calendar.SECOND));
            SwingUtilities.invokeLater(() -> lblClock.setText(text));
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
        }
        System.out.println("POS 시계 스레드 종료");
    }
}
