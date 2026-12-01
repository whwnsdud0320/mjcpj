package mjcpjpos.owner.order;

public class RefreshManager {

    private static Refreshable currentView;

    // 갱신 대상 뷰를 현재 뷰로 등록한다
    public static void register(Refreshable view) {
        currentView = view;
    }

    // 등록된 뷰가 있으면 refresh()를 호출하여 화면을 갱신한다
    public static void refresh() {
        if (currentView != null) {
            currentView.refresh();
        }
    }
}
