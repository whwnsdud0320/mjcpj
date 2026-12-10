package view;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;

public class MenuManageWin extends JPanel {
    private final Connection conn;
    private final JComboBox<String> categoryCombo = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"메뉴ID", "메뉴명", "가격", "품절여부"}, 0
    );
    private final JTable menuTable = new JTable(tableModel);
    private final JTextField menuNameField = new JTextField(15);
    private final JTextField priceField = new JTextField(10);
    private final JCheckBox soldOutCheck = new JCheckBox("품절");
    private final JLabel warningLabel = new JLabel(" ");
    private final JButton addButton = new JButton("등록");
    private final JButton updateButton = new JButton("수정");
    private final JButton deleteButton = new JButton("삭제");

    public MenuManageWin(Connection conn) {
        this.conn = conn;
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("카테고리:"));
        topPanel.add(categoryCombo);
        add(topPanel, BorderLayout.NORTH);

        add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(3, 1));
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("메뉴명:"));
        inputPanel.add(menuNameField);
        inputPanel.add(new JLabel("가격:"));
        inputPanel.add(priceField);
        inputPanel.add(soldOutCheck);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.add(addButton);
        actionPanel.add(updateButton);
        actionPanel.add(deleteButton);
        actionPanel.add(warningLabel);

        bottomPanel.add(inputPanel);
        bottomPanel.add(actionPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        menuTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && menuTable.getSelectedRow() != -1) {
                int row = menuTable.getSelectedRow();
                menuNameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                priceField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                soldOutCheck.setSelected(Boolean.parseBoolean(String.valueOf(tableModel.getValueAt(row, 3))));
            }
        });

        menuNameField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                try {
                    validateMenuName(menuNameField.getText());
                    warningLabel.setText(" ");
                } catch (InvalidStringException ex) {
                    warningLabel.setText(ex.getMessage());
                }
            }
        });

        addButton.addActionListener(e -> handleInsert());
        updateButton.addActionListener(e -> handleUpdate());
        deleteButton.addActionListener(e -> handleDelete());

        reloadData();
    }

    public void validateMenuName(String name) throws InvalidStringException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidStringException("메뉴명을 입력하세요.");
        }
        String trimmed = name.trim();
        if (trimmed.matches("\\d+")) {
            throw new InvalidStringException("숫자만 입력할 수 없습니다.");
        }
        if (!trimmed.matches("[가-힣a-zA-Z0-9\\s]+")) {
            throw new InvalidStringException("특수문자는 사용할 수 없습니다.");
        }
    }

    public void reloadData() {
        tableModel.setRowCount(0);
        String sql = "SELECT MENU_ID, MENU_NAME, PRICE, SOLD_OUT FROM MENU";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("MENU_ID"),
                        rs.getString("MENU_NAME"),
                        rs.getInt("PRICE"),
                        rs.getBoolean("SOLD_OUT")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "메뉴 조회 실패");
        }
    }

    private void handleInsert() {
        try {
            validateMenuName(menuNameField.getText());
            int price = Integer.parseInt(priceField.getText().trim());
            String sql = "INSERT INTO MENU (MENU_NAME, PRICE, SOLD_OUT) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, menuNameField.getText().trim());
                pstmt.setInt(2, price);
                pstmt.setBoolean(3, soldOutCheck.isSelected());
                pstmt.executeUpdate();
            }
            reloadData();
        } catch (InvalidStringException ex) {
            warningLabel.setText(ex.getMessage());
        } catch (NumberFormatException ex) {
            warningLabel.setText("가격은 숫자로 입력하세요.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "메뉴 등록 실패");
        }
    }

    private void handleUpdate() {
        int row = menuTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        try {
            validateMenuName(menuNameField.getText());
            int menuId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
            int price = Integer.parseInt(priceField.getText().trim());
            String sql = "UPDATE MENU SET MENU_NAME = ?, PRICE = ?, SOLD_OUT = ? WHERE MENU_ID = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, menuNameField.getText().trim());
                pstmt.setInt(2, price);
                pstmt.setBoolean(3, soldOutCheck.isSelected());
                pstmt.setInt(4, menuId);
                pstmt.executeUpdate();
            }
            reloadData();
        } catch (InvalidStringException ex) {
            warningLabel.setText(ex.getMessage());
        } catch (NumberFormatException ex) {
            warningLabel.setText("가격은 숫자로 입력하세요.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "메뉴 수정 실패");
        }
    }

    private void handleDelete() {
        int row = menuTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        int menuId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        String checkSql = "SELECT COUNT(*) FROM SELL_DETAIL WHERE MENU_ID = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, menuId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, "판매 이력이 있어 삭제할 수 없습니다. 품절 처리를 이용하세요.");
                    return;
                }
            }
            String delSql = "DELETE FROM MENU WHERE MENU_ID = ?";
            try (PreparedStatement delStmt = conn.prepareStatement(delSql)) {
                delStmt.setInt(1, menuId);
                delStmt.executeUpdate();
            }
            reloadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "메뉴 삭제 실패");
        }
    }
}
