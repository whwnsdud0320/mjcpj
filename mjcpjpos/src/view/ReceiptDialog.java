package view;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import model.Sell;
import model.SellDetail;

// ============================================================
// [추가 12/3 조준영 · 보너스] 영수증 창 — 화면 3(카운터 POS)에서 사용
//
//  - 결제가 끝나면 자동으로 뜨고, 주문 대기 목록에서 주문을 골라 [영수증 재출력]으로도 연다
//  - JTextArea에 고정폭 글씨로 영수증을 보여 주고, [파일로 저장]을 누르면
//    프로젝트 폴더의 receipts 폴더에 텍스트 파일로 저장한다 (파일 입출력)
//  배치 : JDialog(BorderLayout) — CENTER 영수증 JTextArea, SOUTH 버튼(FlowLayout)
// ============================================================
public class ReceiptDialog extends JDialog {

    private static final String LINE = "--------------------------------\n";
    private JTextArea txtReceipt;
    private int orderNo;

    // received·change가 -1이면 (재출력) 받은 돈·거스름돈 줄은 적지 않는다
    public ReceiptDialog(JFrame parent, Sell sell, List<SellDetail> details,
                         String staffName, int received, int change) {
        super(parent, "영수증 - 주문 " + sell.getOrderNo() + "번", true);
        this.orderNo = sell.getOrderNo();
        setSize(380, 560);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        txtReceipt = new JTextArea(buildText(sell, details, staffName, received, change));
        txtReceipt.setEditable(false);
        txtReceipt.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtReceipt.setMargin(new Insets(10, 12, 10, 12));
        add(new JScrollPane(txtReceipt), BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton bSave = new JButton("파일로 저장");
        JButton bClose = new JButton("닫기");
        bSave.addActionListener(e -> saveToFile());
        bClose.addActionListener(e -> dispose());
        south.add(bSave);
        south.add(bClose);
        add(south, BorderLayout.SOUTH);
    }

    // 영수증 글자 만들기
    private static String buildText(Sell s, List<SellDetail> details, String staffName,
                                    int received, int change) {
        StringBuilder sb = new StringBuilder();
        sb.append("        스마트 카페 영수증\n");
        sb.append(LINE);
        sb.append("주문번호 : ").append(s.getOrderNo()).append("번 (").append(s.getOrderType()).append(")\n");
        sb.append("결제일시 : ").append(s.getSellTime()).append("\n");
        sb.append("결제직원 : ").append(staffName == null ? "키오스크" : staffName).append("\n");
        if (!"승인".equals(s.getPayStatus())) {
            sb.append("결제상태 : ").append(s.getPayStatus()).append("\n");
        }
        sb.append(LINE);
        for (SellDetail d : details) {
            sb.append(d.getMenuName()).append(" x").append(d.getQuantity()).append("\n");
            // [수정 12/3 조준영] 옵션 글자가 있으면 그것을 보여 준다
            String opt = d.getOptionText().isEmpty()
                    ? d.getTemp() + "/" + d.getCupSize() + "/샷+" + d.getShotCount()
                    : ("NONE".equals(d.getTemp()) ? "" : d.getTemp() + ", ") + d.getOptionText();
            sb.append("  ").append(opt).append("\n");
            sb.append(String.format("%30s%n", won(d.getSubTotal())));
        }
        sb.append(LINE);
        sb.append(String.format("%-10s %18s%n", "합계", won(s.getTotalPrice())));
        sb.append(String.format("%-10s %18s%n", "카드", won(s.getCardAmount())));
        sb.append(String.format("%-10s %18s%n", "현금", won(s.getCashAmount())));
        if (s.getPointAmount() > 0) {
            sb.append(String.format("%-10s %18s%n", "스탬프", won(s.getPointAmount())));
        }
        if (received >= 0) {
            sb.append(String.format("%-9s %18s%n", "받은 현금", won(received)));
            sb.append(String.format("%-9s %18s%n", "거스름돈", won(change)));
        }
        sb.append(LINE);
        sb.append("   주문번호가 호출되면 픽업해 주세요\n");
        sb.append("        이용해 주셔서 감사합니다\n");
        return sb.toString();
    }

    // receipts/영수증_주문번호_날짜시각.txt 로 저장 (UTF-8)
    private void saveToFile() {
        File dir = new File("receipts");
        if (!dir.exists()) dir.mkdirs();
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File file = new File(dir, "영수증_" + orderNo + "번_" + stamp + ".txt");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(txtReceipt.getText());
            JOptionPane.showMessageDialog(this, "영수증을 저장했습니다.\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "영수증을 저장하지 못했습니다.\n" + ex.getMessage(),
                    "저장 오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String won(int amount) {
        return String.format("%,d원", amount);
    }
}
