package view;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import shared.*;
import view.stock.RefreshManager;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminWin extends JFrame {
    public AdminWin(OrderBuffer ob, OrderNumber on, StockManager sm, StampManager stm, CallBoard cb) {
        setTitle("스마트 카페 - 점주 관리자 모드");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //메뉴바 생성
        JMenuBar menuBar = new JMenuBar();
        JMenu menuSystem = new JMenu("시스템");

        JMenuItem itemLogout = new JMenuItem("로그아웃");
        JMenuItem itemExit = new JMenuItem("창 닫기");

        //로그아웃 선택
        itemLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginWin(ob, on, sm, stm, cb).setVisible(true);
            }
        });

        //창 닫기 선택
        itemExit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        menuSystem.add(itemLogout);
        menuSystem.addSeparator();
        menuSystem.add(itemExit);
        menuBar.add(menuSystem);
        setJMenuBar(menuBar);

        //탭 패널 구성
        JTabbedPane tabbedPane = new JTabbedPane();

        MenuManageWin menuManagePanel = new MenuManageWin();
        StockManageWin stockManagePanel = new StockManageWin(sm);
        StaffManageWin staffManagePanel = new StaffManageWin();
        SalesChartWin salesChartPanel = new SalesChartWin();

        tabbedPane.addTab("메뉴·카테고리", menuManagePanel);
        tabbedPane.addTab("재고·발주", stockManagePanel);
        tabbedPane.addTab("직원·근태", staffManagePanel);
        tabbedPane.addTab("매출 분석", salesChartPanel);

        //탭 변경 감지 리스너
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int selectedIndex = tabbedPane.getSelectedIndex();
                
                if (selectedIndex == 0) {
                } else if (selectedIndex == 1) {
                    RefreshManager.refresh();
                } else if (selectedIndex == 2) {
                } else if (selectedIndex == 3) {
                }
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }
}
