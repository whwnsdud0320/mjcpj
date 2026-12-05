package thread;

import java.util.Calendar;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

// POS 시계 스레드 (3주차 Runnable 구현, sleep, interrupt)
//  - 1초마다 현재 날짜·시각을 상태 줄 라벨에 표시한다
//  - 로그아웃 때 interrupt()를 받으면 sleep()에서 InterruptedException이 나고 종료한다
public class PosClock implements Runnable {
    private JLabel lblClock;
    private Runnable onTick;   // [추가 12/3 조준영 · 보너스] 1초마다 함께 실행할 일 (주문 경과 시간 갱신)

    public PosClock(JLabel lblClock) {
        this.lblClock = lblClock;
    }

    // [추가 12/3 조준영 · 보너스] 시계와 함께 1초마다 onTick도 실행 (예: 주문 대기 시간 색상 갱신)
    public PosClock(JLabel lblClock, Runnable onTick) {
        this.lblClock = lblClock;
        this.onTick = onTick;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            Calendar now = Calendar.getInstance();
            String text = String.format("%d년 %02d월 %02d일  %02d시 %02d분 %02d초",
                    now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH),
                    now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), now.get(Calendar.SECOND));
            SwingUtilities.invokeLater(() -> {
                lblClock.setText(text);
                if (onTick != null) onTick.run();   // [추가 12/3 조준영 · 보너스]
            });
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
        }
        System.out.println("POS 시계 스레드 종료");
    }
}
