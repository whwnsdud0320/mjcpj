package view.stock;

public class RefreshManager {

    private static Refreshable currentView;
    private static Refreshable sideView;
    private static Refreshable summaryView;

    // 갱신 대상 뷰를 현재 뷰로 등록한다
    public static void register(Refreshable view) {
        currentView = view;
    }

    // 상시 표시되는 보조 뷰(예: 오른쪽 부족 재고 그래프)를 등록한다
    public static void registerSide(Refreshable view) {
        sideView = view;
    }

    // 상단 재고 요약 카드 뷰를 등록한다
    public static void registerSummary(Refreshable view) {
        summaryView = view;
    }

    // 등록된 뷰가 있으면 refresh()를 호출하여 화면을 갱신한다
    public static void refresh() {
        if (currentView != null) {
            currentView.refresh();
        }
        refreshSideAndSummary();
    }

    // 보조 뷰(부족 재고 그래프)와 상단 요약 카드만 갱신한다
    public static void refreshSideAndSummary() {
        if (sideView != null) {
            sideView.refresh();
        }
        if (summaryView != null) {
            summaryView.refresh();
        }
    }
}
