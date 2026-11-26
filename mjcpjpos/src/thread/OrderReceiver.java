package thread;

import shared.OrderBuffer;
import shared.OrderInfo;
import view.StaffPosWin;

// POS 주문 수신 스레드 (6주차 생산자-소비자의 "소비자")
//  - 키오스크·카운터 결제(생산자)가 OrderBuffer.putOrder() 후 notifyAll() 하면
//  - getOrder()의 wait()에서 깨어나 주문을 꺼내 POS 화면에 알린다
//  - 로그아웃 때 interrupt()를 받으면 반복을 끝낸다
public class OrderReceiver extends Thread {
    private OrderBuffer buffer;
    private StaffPosWin pos;

    public OrderReceiver(OrderBuffer buffer, StaffPosWin pos) {
        this.buffer = buffer;
        this.pos = pos;
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            OrderInfo order = buffer.getOrder();   // 대기열이 비어 있으면 여기서 wait()
            if (order == null) break;              // 기다리는 중에 interrupt() → 종료
            pos.receiveOrder(order);
        }
        System.out.println("주문 수신 스레드 종료");
    }
}
