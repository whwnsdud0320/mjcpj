package thread;

import java.util.*;
import java.util.function.IntConsumer;
import javax.swing.*;
import shared.CallBoard;

// 호출 번호 표시 스레드 (생산자-소비자의 "소비자")
// - POS [제조 완료](생산자)가 CallBoard.callOrder() 후 notifyAll() 하면
// - getCallOrder()에서 번호를 꺼내 Swing 화면, 최근 호출 목록, 리스너에 알린다
public class CallDisplay extends Thread {
    private static final int MAX_RECENT_CALLS = 5;
    private static final long DISPLAY_DURATION_MS = 3000L;
    private static final long IDLE_POLL_MS = 500L;

    private final CallBoard board;
    private final JLabel lblNumber;
    private final DefaultListModel<String> recentListModel;
    private final IntConsumer listener;
    private final List<Integer> recentCalls = new ArrayList<>();

    public CallDisplay(CallBoard board) {
        this(board, null, null, null);
    }

    public CallDisplay(CallBoard board, IntConsumer listener) {
        this(board, null, null, listener);
    }

    public CallDisplay(CallBoard board, JLabel lblNumber, DefaultListModel<String> recentListModel) {
        this(board, lblNumber, recentListModel, null);
    }

    public CallDisplay(
            CallBoard board,
            JLabel lblNumber,
            DefaultListModel<String> recentListModel,
            IntConsumer listener) {
        this.board = board;
        this.lblNumber = lblNumber;
        this.recentListModel = recentListModel;
        this.listener = listener;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                int no = board.getCallOrder();

                if (no == -1) {
                    break;
                }

                if (no > 0) {
                    System.out.println("호출 번호 표시: " + no);

                    recentCalls.add(0, no);
                    if (recentCalls.size() > MAX_RECENT_CALLS) {
                        recentCalls.remove(recentCalls.size() - 1);
                    }

                    if (lblNumber != null || recentListModel != null) {
                        final List<Integer> snapshot = new ArrayList<>(recentCalls);
                        SwingUtilities.invokeLater(() -> {
                            if (lblNumber != null) {
                                lblNumber.setText(no + "번 고객님, 음료가 준비되었습니다");
                            }

                            if (recentListModel != null) {
                                recentListModel.clear();
                                for (int callNo : snapshot) {
                                    recentListModel.addElement(callNo + "번 고객님");
                                }
                            }
                        });
                    }

                    if (listener != null) {
                        listener.accept(no);
                    }

                    Thread.sleep(DISPLAY_DURATION_MS);
                } else {
                    Thread.sleep(IDLE_POLL_MS);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
