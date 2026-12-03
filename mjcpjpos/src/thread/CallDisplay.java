package thread;

import java.util.function.IntConsumer;   // [추가 12/3 조준영]
import shared.CallBoard;

// 호출 번호 표시 스레드 (6주차 생산자-소비자의 "소비자") — 원작성 : 박윤정
//  - POS [제조 완료](생산자)가 CallBoard.callOrder() 후 notifyAll() 하면
//  - getCallOrder()의 wait()에서 깨어나 번호를 꺼내 호출 화면에 알린다
//
// [수정 12/3 조준영] 꺼낸 번호를 콘솔에만 찍던 것을 → 호출 화면(PickupBoardWin)에 넘기도록 listener 추가
public class CallDisplay extends Thread {
    private CallBoard board;
    private IntConsumer listener;   // [추가 12/3 조준영] 번호를 받을 화면 (없으면 콘솔에만 출력)

    public CallDisplay(CallBoard board) { this(board, null); }

    // [추가 12/3 조준영]
    public CallDisplay(CallBoard board, IntConsumer listener) {
        this.board = board;
        this.listener = listener;
        setDaemon(true);   // 프로그램이 끝나면 함께 끝난다
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            int no = board.getCallOrder();   // 호출할 번호가 없으면 여기서 wait()
            if (no == -1) break;             // [추가 12/3 조준영] 기다리는 중에 interrupt() → 종료
            System.out.println("호출 번호 표시: " + no);
            if (listener != null) listener.accept(no);   // [추가 12/3 조준영] 호출 화면에 번호 전달
        }
    }
}
