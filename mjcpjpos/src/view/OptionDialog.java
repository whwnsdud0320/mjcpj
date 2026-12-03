package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import db.MenuDB;
import model.Category;
import model.Menu;

// ============================================================
// 옵션 선택 창 — 키오스크(화면 2)와 카운터 POS(화면 3)가 함께 사용 (원작성 : 이은상)
//
// [수정 12/3 조준영] 실제 카페처럼 옵션을 늘리고, 카테고리·메뉴마다 맞는 옵션만 보여 준다
//  - 기존에 쓰던 생성자 OptionDialog(JFrame, Menu)와 isConfirmed(), getQuantity()는 그대로 → 키오스크 코드는 고칠 필요 없음
//  - 새로 생긴 값 : getTemp(), getCupSize(), getShotCount(), getUnitPrice(), getOptionText()
//
//  카테고리별 옵션
//   커피          : 온도, 사이즈 3종, 샷 추가(0~3), 시럽, 얼음 양·종류, 텀블러
//   논커피/라떼   : 온도, 사이즈, 샷 추가, 시럽, 우유 변경, 휘핑, 펄, 얼음, 텀블러
//   티/에이드     : 온도, 사이즈, 당도, 펄, 얼음, 텀블러 (샷·우유 없음)
//   디저트/베이커리 : 데우기, 스프레드 추가, 포크·나이프, 개별 포장 (음료 옵션 없음)
//   시즌/MD 음료  : 온도, 사이즈, 휘핑, 펄, 당도, 얼음, 텀블러
//   시즌/MD 상품  : 쇼핑백, 선물 포장, (원두 상품이면) 분쇄 방식
//  메뉴별 예외 : 에이드·스무디·주스·콜드브루·아이스티 = ICE만, 에스프레소·뱅쇼 = HOT만,
//               에스프레소류·아포가토 = 사이즈 없음
//
//  배치 : JDialog(BorderLayout) — NORTH 메뉴 이름, CENTER 옵션 목록(BoxLayout, 스크롤),
//         SOUTH 수량·가격(FlowLayout) + 버튼(GridLayout)
// ============================================================
public class OptionDialog extends JDialog {

    // ---- 기존 값 (키오스크가 사용) ----
    private boolean confirmed = false;
    private int quantity = 1;

    // ---- [추가 12/3 조준영] 옵션 종류 (메뉴 성격) ----
    private static final int COFFEE = 0, LATTE = 1, TEA = 2, BAKERY = 3, SEASON = 4, MD = 5;

    // ---- [추가 12/3 조준영] 옵션 가격 (원) ----
    private static final int[] SIZE_PRICE = { 0, 500, 1000 };
    private static final int SHOT_PRICE = 500, SYRUP_PRICE = 500, MILK_PRICE = 500, WHIP_PRICE = 500;
    private static final int PEARL_PRICE = 700, SPREAD_PRICE = 500, BAG_PRICE = 100, GIFT_PRICE = 1000;
    private static final int TUMBLER_DISCOUNT = 300;
    private static final int MAX_SHOT = 3;

    private Menu menu;
    private int kind;
    private boolean drink;

    // ---- [추가 12/3 조준영] 옵션 컴포넌트 (그 메뉴에 없는 옵션은 null) ----
    private JRadioButton rbIce, rbHot;
    private String fixedTemp;                     // ICE만 / HOT만 / NONE 인 경우
    private JRadioButton[] rbSize;
    private int shot = 0;
    private JLabel lblShot;
    private JComboBox<String> cbSyrup, cbMilk, cbWhip, cbPearl, cbSweet, cbIceType, cbSpread, cbGrind;
    private JRadioButton rbIceLess, rbIceNormal, rbIceMore;
    private JPanel icePanel;
    private JCheckBox chkTumbler, chkWarm, chkCutlery, chkWrapEach, chkBag, chkGift;

    private JLabel lblQty, lblPrice;

    // [수정 12/3 조준영] 기존 생성자 (키오스크) : 카테고리 이름은 DB에서 찾고, 매장/포장은 모름 → 텀블러 선택 가능
    public OptionDialog(JFrame parent, Menu menu) {
        this(parent, menu, findCategoryName(menu), null);
    }

    // [추가 12/3 조준영] POS용 : 카테고리 이름과 포장 여부를 직접 넘긴다 (takeout == false면 텀블러 비활성)
    public OptionDialog(JFrame parent, Menu menu, String categoryName, Boolean takeout) {
        super(parent, "옵션 선택 - " + menu.getMenuName(), true);
        this.menu = menu;
        this.kind = kindOf(menu, categoryName);
        this.drink = (kind != BAKERY && kind != MD);

        setSize(480, 640);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(0, 6));

        // ---- [수정 12/3 조준영] 배치를 BorderLayout으로 변경 ----
        // ---- 위 : 메뉴 이름 ----
        JLabel title = new JLabel(menu.getMenuName() + "  " + won(menu.getPrice()), SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));
        add(title, BorderLayout.NORTH);

        // ---- [추가 12/3 조준영] 가운데 : 카테고리별 옵션 목록 ----
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        ActionListener recalc = e -> updatePrice();
        String name = menu.getMenuName();

        if (drink) {
            buildTemp(list, name, recalc);
            if (!containsAny(name, "에스프레소", "아포가토")) buildSize(list, recalc);
            if (kind == COFFEE || kind == LATTE) buildShot(list);
            if (kind == COFFEE || kind == LATTE) {
                cbSyrup = combo(list, "시럽 추가", recalc, "없음", "바닐라 +500", "헤이즐넛 +500", "카라멜 +500");
            }
            if (kind == LATTE || (kind == SEASON && name.contains("라떼"))) {
                cbMilk = combo(list, "우유 변경", recalc, "일반 우유", "저지방 우유", "오트 밀크 +500", "두유 +500");
            }
            if (kind == LATTE || kind == SEASON) {
                cbWhip = combo(list, "휘핑크림", recalc, "기본", "휘핑 추가 +500", "휘핑 빼기");
            }
            if (kind == TEA || kind == SEASON) {
                cbSweet = combo(list, "당도", recalc, "100% (기본)", "70%", "50%", "30%");
            }
            if (kind == LATTE || kind == TEA || kind == SEASON) {
                cbPearl = combo(list, "토핑 추가", recalc, "없음", "타피오카 펄 +700", "화이트 펄 +700",
                        "코코넛 젤리 +700", "알로에 +700");
            }
            if (!"HOT".equals(fixedTemp) && !"NONE".equals(fixedTemp)) buildIce(list, recalc);

            chkTumbler = check(list, "다회용", "개인 텀블러 사용 (-300원)", recalc);
            if (Boolean.FALSE.equals(takeout)) {
                chkTumbler.setEnabled(false);
                chkTumbler.setText("개인 텀블러 사용 (-300원) — 포장 주문만");
            }
        } else if (kind == BAKERY) {
            fixedTemp = "NONE";
            if (containsAny(name, "크루아상", "베이글", "스콘", "소금빵", "타르트", "브라우니", "허니브레드")) {
                chkWarm = check(list, "데우기", "따뜻하게 데워 주세요", recalc);
            }
            if (containsAny(name, "베이글", "스콘", "크루아상", "소금빵")) {
                cbSpread = combo(list, "스프레드 추가", recalc, "없음", "크림치즈 +500", "버터 +500", "딸기잼 +500");
            }
            chkCutlery = check(list, "커트러리", "포크·나이프 필요", recalc);
            chkWrapEach = check(list, "포장", "개별 포장해 주세요", recalc);
        } else { // MD 상품
            fixedTemp = "NONE";
            if (name.contains("원두") || name.contains("드립백")) {
                if (name.contains("원두") && !name.contains("키링")) {
                    cbGrind = combo(list, "분쇄 방식", recalc, "홀빈 (분쇄 안 함)", "핸드드립용", "에스프레소용",
                            "프렌치프레스용", "모카포트용");
                }
            }
            chkBag = check(list, "쇼핑백", "쇼핑백 추가 (+100원)", recalc);
            chkGift = check(list, "선물", "선물 포장 (+1,000원)", recalc);
        }

        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);

        // ---- [수정 12/3 조준영] 아래 : 수량(기존) + 가격 표시 + [취소] 버튼 추가 ----
        JPanel south = new JPanel(new GridLayout(2, 1, 0, 6));
        south.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));
        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton btnMinus = new JButton("-");
        JButton btnPlus = new JButton("+");
        lblQty = new JLabel(" 1 ");
        lblQty.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnPlus.addActionListener(e -> { quantity++; updatePrice(); });
        btnMinus.addActionListener(e -> { if (quantity > 1) quantity--; updatePrice(); });
        lblPrice = new JLabel();
        lblPrice.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblPrice.setForeground(new Color(15, 118, 110));
        qtyPanel.add(new JLabel("수량"));
        qtyPanel.add(btnMinus);
        qtyPanel.add(lblQty);
        qtyPanel.add(btnPlus);
        qtyPanel.add(Box.createHorizontalStrut(16));
        qtyPanel.add(lblPrice);
        south.add(qtyPanel);

        JPanel btns = new JPanel(new GridLayout(1, 2, 8, 0));
        JButton btnCancel = new JButton("취소");
        JButton btnOk = new JButton("선택 완료");
        btnCancel.addActionListener(e -> dispose());
        btnOk.addActionListener(e -> { confirmed = true; dispose(); });
        btns.add(btnCancel);
        btns.add(btnOk);
        south.add(btns);
        add(south, BorderLayout.SOUTH);

        updateIceEnabled();
        updatePrice();
    }

    // ============================================================
    // [추가 12/3 조준영] 옵션 줄 만들기
    // ============================================================

    // 온도 : 메뉴에 따라 ICE만 / HOT만 / 둘 다
    private void buildTemp(JPanel list, String name, ActionListener recalc) {
        if (name.contains("아포가토")) { fixedTemp = "NONE"; return; }
        if (containsAny(name, "에이드", "스무디", "주스", "콜드브루", "아이스티")) fixedTemp = "ICE";
        else if (containsAny(name, "에스프레소", "뱅쇼")) fixedTemp = "HOT";

        JPanel p = row(list, "온도");
        if (fixedTemp != null) {
            p.add(new JLabel(fixedTemp.equals("ICE") ? "ICE 전용 메뉴입니다" : "HOT 전용 메뉴입니다"));
            return;
        }
        rbIce = new JRadioButton("ICE", true);
        rbHot = new JRadioButton("HOT");
        group(rbIce, rbHot);
        rbIce.addActionListener(e -> { updateIceEnabled(); updatePrice(); });
        rbHot.addActionListener(e -> { updateIceEnabled(); updatePrice(); });
        p.add(rbIce);
        p.add(rbHot);
    }

    private void buildSize(JPanel list, ActionListener recalc) {
        JPanel p = row(list, "사이즈");
        rbSize = new JRadioButton[] {
            new JRadioButton("레귤러", true), new JRadioButton("라지 +500"), new JRadioButton("벤티 +1,000") };
        group(rbSize);
        for (JRadioButton rb : rbSize) { rb.addActionListener(recalc); p.add(rb); }
    }

    private void buildShot(JPanel list) {
        JPanel p = row(list, "샷 추가 (1샷 +500원, 최대 " + MAX_SHOT + "샷)");
        JButton minus = new JButton("-");
        JButton plus = new JButton("+");
        lblShot = new JLabel(" 0샷 ");
        minus.addActionListener(e -> { if (shot > 0) shot--; lblShot.setText(" " + shot + "샷 "); updatePrice(); });
        plus.addActionListener(e -> { if (shot < MAX_SHOT) shot++; lblShot.setText(" " + shot + "샷 "); updatePrice(); });
        p.add(minus);
        p.add(lblShot);
        p.add(plus);
    }

    // 얼음 양·종류 (ICE일 때만 고를 수 있음)
    private void buildIce(JPanel list, ActionListener recalc) {
        icePanel = row(list, "얼음 (ICE만)");
        rbIceLess = new JRadioButton("적게");
        rbIceNormal = new JRadioButton("보통", true);
        rbIceMore = new JRadioButton("많이");
        group(rbIceLess, rbIceNormal, rbIceMore);
        cbIceType = new JComboBox<>(new String[] { "일반 얼음", "간 얼음(크러시드)" });
        for (AbstractButton b : new AbstractButton[] { rbIceLess, rbIceNormal, rbIceMore }) {
            b.addActionListener(recalc);
            icePanel.add(b);
        }
        cbIceType.addActionListener(recalc);
        icePanel.add(cbIceType);
    }

    private void updateIceEnabled() {
        if (icePanel == null) return;
        boolean ice = "ICE".equals(fixedTemp) || (rbIce != null && rbIce.isSelected());
        for (Component c : icePanel.getComponents()) c.setEnabled(ice);
    }

    // 제목이 붙은 한 줄 (FlowLayout)
    private static JPanel row(JPanel list, String title) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        list.add(p);
        list.add(Box.createVerticalStrut(4));
        return p;
    }

    private static JComboBox<String> combo(JPanel list, String title, ActionListener l, String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.addActionListener(l);
        row(list, title).add(cb);
        return cb;
    }

    private static JCheckBox check(JPanel list, String title, String text, ActionListener l) {
        JCheckBox chk = new JCheckBox(text);
        chk.addActionListener(l);
        row(list, title).add(chk);
        return chk;
    }

    private static void group(AbstractButton... buttons) {
        ButtonGroup g = new ButtonGroup();
        for (AbstractButton b : buttons) g.add(b);
    }

    // ============================================================
    // [추가 12/3 조준영] 가격 계산
    // ============================================================
    private void updatePrice() {
        lblQty.setText(" " + quantity + " ");
        lblPrice.setText("1개 " + won(getUnitPrice()) + " / 합계 " + won(getUnitPrice() * quantity));
    }

    private static boolean picked(JComboBox<String> cb) { return cb != null && cb.getSelectedIndex() > 0; }
    private static boolean checked(JCheckBox c) { return c != null && c.isEnabled() && c.isSelected(); }
    private boolean iceSelected() {
        return icePanel != null && ("ICE".equals(fixedTemp) || (rbIce != null && rbIce.isSelected()));
    }
    private int sizeIndex() {
        if (rbSize == null) return 0;
        for (int i = 0; i < rbSize.length; i++) if (rbSize[i].isSelected()) return i;
        return 0;
    }

    // ============================================================
    // 다른 화면이 쓰는 값 (getter) — isConfirmed·getQuantity는 기존, 나머지는 [추가 12/3 조준영]
    // ============================================================
    public boolean isConfirmed() { return confirmed; }
    public int getQuantity() { return quantity; }

    // [추가 12/3 조준영] 옵션까지 더한 1개 가격
    public int getUnitPrice() {
        int p = menu.getPrice() + SIZE_PRICE[sizeIndex()] + shot * SHOT_PRICE;
        if (picked(cbSyrup)) p += SYRUP_PRICE;
        if (cbMilk != null && cbMilk.getSelectedIndex() >= 2) p += MILK_PRICE;   // 오트·두유만 추가 요금
        if (cbWhip != null && cbWhip.getSelectedIndex() == 1) p += WHIP_PRICE;
        if (picked(cbPearl)) p += PEARL_PRICE;
        if (picked(cbSpread)) p += SPREAD_PRICE;
        if (checked(chkBag)) p += BAG_PRICE;
        if (checked(chkGift)) p += GIFT_PRICE;
        if (checked(chkTumbler)) p -= TUMBLER_DISCOUNT;
        return p;
    }

    // 'ICE' / 'HOT' / 'NONE' (SELL_DETAIL.TEMP)
    public String getTemp() {
        if (fixedTemp != null) return fixedTemp;
        return (rbHot != null && rbHot.isSelected()) ? "HOT" : "ICE";
    }

    // 'REGULAR' / 'LARGE' / 'VENTI' (SELL_DETAIL.CUP_SIZE)
    public String getCupSize() {
        return new String[] { "REGULAR", "LARGE", "VENTI" }[sizeIndex()];
    }

    public int getShotCount() { return shot; }

    // 영수증·주문 상세에 보여 줄 옵션 글자 (기본값은 적지 않음)
    public String getOptionText() {
        List<String> o = new ArrayList<>();
        if (rbSize != null) o.add(new String[] { "레귤러", "라지", "벤티" }[sizeIndex()]);
        if (shot > 0) o.add("샷+" + shot);
        if (picked(cbSyrup)) o.add(clean(cbSyrup) + " 시럽");
        if (picked(cbMilk)) o.add(clean(cbMilk));
        if (picked(cbWhip)) o.add(clean(cbWhip));
        if (cbSweet != null && cbSweet.getSelectedIndex() > 0) o.add("당도 " + clean(cbSweet));
        if (picked(cbPearl)) o.add(clean(cbPearl));
        if (iceSelected()) {
            if (rbIceLess.isSelected()) o.add("얼음 적게");
            if (rbIceMore.isSelected()) o.add("얼음 많이");
            if (cbIceType.getSelectedIndex() > 0) o.add("간 얼음");
        }
        if (checked(chkTumbler)) o.add("개인 텀블러");
        if (checked(chkWarm)) o.add("데우기");
        if (picked(cbSpread)) o.add(clean(cbSpread));
        if (checked(chkCutlery)) o.add("포크·나이프");
        if (checked(chkWrapEach)) o.add("개별 포장");
        if (cbGrind != null) o.add(clean(cbGrind));
        if (checked(chkBag)) o.add("쇼핑백");
        if (checked(chkGift)) o.add("선물 포장");
        return String.join(", ", o);
    }

    // "바닐라 +500" → "바닐라"
    private static String clean(JComboBox<String> cb) {
        String s = (String) cb.getSelectedItem();
        int i = s.indexOf(" +");
        return i >= 0 ? s.substring(0, i) : s;
    }

    // ============================================================
    // [추가 12/3 조준영] 메뉴 성격 판단
    // ============================================================
    private static int kindOf(Menu m, String cat) {
        String name = m.getMenuName();
        if ("MD".equalsIgnoreCase(m.getSeasonType())
                || containsAny(name, "텀블러", "머그", "원두", "드립백", "원액", "에코백", "키링")) return MD;
        if (cat != null) {
            if (containsAny(cat, "디저트", "베이커리")) return BAKERY;
            if (containsAny(cat, "논커피", "라떼")) return LATTE;   // '논커피'에도 '커피'가 있으므로 먼저 확인
            if (cat.contains("커피")) return COFFEE;
            if (containsAny(cat, "티", "에이드")) return TEA;
            if (containsAny(cat, "시즌")) return SEASON;
        }
        // 카테고리를 모를 때는 메뉴 이름으로
        if (containsAny(name, "크루아상", "케이크", "베이글", "스콘", "쿠키", "마카롱", "빵", "타르트", "브라우니", "티라미수"))
            return BAKERY;
        if (containsAny(name, "라떼", "모카", "밀크티", "카푸치노", "마키아토")) return LATTE;
        if (containsAny(name, "에이드", "티", "차")) return TEA;
        return COFFEE;
    }

    private static String findCategoryName(Menu m) {
        try {
            for (Category c : new MenuDB().getCategoryList()) {
                if (c.getCategoryId() == m.getCategoryId()) return c.getCategoryName();
            }
        } catch (Exception ignore) { }
        return null;
    }

    private static boolean containsAny(String s, String... words) {
        if (s == null) return false;
        for (String w : words) if (s.contains(w)) return true;
        return false;
    }

    private static String won(int amount) {
        return String.format("%,d원", amount);
    }
}
