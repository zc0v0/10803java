package com.game.ui;

import com.game.game.GameEngine;
import com.game.model.WeaponType;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class WeaponSelectPanel extends JPanel implements ActionListener {
    private final MainFrame mainFrame;
    private final GameEngine gameEngine;
    
    private WeaponType selectedP1Weapon;
    private WeaponType selectedP2Weapon;
    
    private List<JButton> p1WeaponButtons;
    private List<JButton> p2WeaponButtons;
    
    private JLabel p1SelectionLabel;
    private JLabel p2SelectionLabel;
    private JButton startButton;
    private JButton backButton;
    
    public WeaponSelectPanel(MainFrame mainFrame, GameEngine gameEngine) {
        this.mainFrame = mainFrame;
        this.gameEngine = gameEngine;
        
        this.selectedP1Weapon = null;
        this.selectedP2Weapon = null;
        
        this.p1WeaponButtons = new ArrayList<>();
        this.p2WeaponButtons = new ArrayList<>();
        
        setLayout(new GridBagLayout());
        setBackground(new Color(40, 40, 50));
        
        createComponents();
    }
    
    private void createComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 20, 10, 20);
        
        JLabel titleLabel = new JLabel("选择兵器", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(20, 20, 30, 20);
        add(titleLabel, gbc);
        
        JLabel p1Label = new JLabel("玩家1 - 选择兵器", SwingConstants.CENTER);
        p1Label.setFont(new Font("宋体", Font.BOLD, 18));
        p1Label.setForeground(new Color(100, 200, 255));
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 20, 5, 20);
        add(p1Label, gbc);
        
        JLabel p2Label = new JLabel(gameEngine.isPvp() ? "玩家2 - 选择兵器" : "AI - 随机兵器", SwingConstants.CENTER);
        p2Label.setFont(new Font("宋体", Font.BOLD, 18));
        p2Label.setForeground(new Color(255, 150, 150));
        
        gbc.gridx = 2;
        gbc.gridy = 1;
        add(p2Label, gbc);
        
        JPanel p1WeaponsPanel = createWeaponPanel(true);
        JScrollPane p1ScrollPane = new JScrollPane(p1WeaponsPanel);
        p1ScrollPane.setPreferredSize(new Dimension(300, 350));
        p1ScrollPane.setBackground(new Color(60, 60, 70));
        p1ScrollPane.getViewport().setBackground(new Color(60, 60, 70));
        p1ScrollPane.setBorder(BorderFactory.createLineBorder(new Color(100, 200, 255), 2));
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 20, 10, 10);
        add(p1ScrollPane, gbc);
        
        JPanel p2WeaponsPanel = createWeaponPanel(false);
        JScrollPane p2ScrollPane = new JScrollPane(p2WeaponsPanel);
        p2ScrollPane.setPreferredSize(new Dimension(300, 350));
        p2ScrollPane.setBackground(new Color(60, 60, 70));
        p2ScrollPane.getViewport().setBackground(new Color(60, 60, 70));
        p2ScrollPane.setBorder(BorderFactory.createLineBorder(new Color(255, 150, 150), 2));
        
        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 10, 10, 20);
        add(p2ScrollPane, gbc);
        
        if (!gameEngine.isPvp()) {
            p2ScrollPane.setEnabled(false);
            p2WeaponsPanel.setEnabled(false);
        }
        
        p1SelectionLabel = new JLabel("未选择", SwingConstants.CENTER);
        p1SelectionLabel.setFont(new Font("宋体", Font.BOLD, 16));
        p1SelectionLabel.setForeground(new Color(200, 200, 200));
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 20, 5, 20);
        add(p1SelectionLabel, gbc);
        
        p2SelectionLabel = new JLabel(gameEngine.isPvp() ? "未选择" : "随机选择", SwingConstants.CENTER);
        p2SelectionLabel.setFont(new Font("宋体", Font.BOLD, 16));
        p2SelectionLabel.setForeground(new Color(200, 200, 200));
        
        gbc.gridx = 2;
        gbc.gridy = 3;
        add(p2SelectionLabel, gbc);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(40, 40, 50));
        buttonPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints btnGbc = new GridBagConstraints();
        btnGbc.insets = new Insets(10, 20, 10, 20);
        
        backButton = new JButton("返回菜单");
        backButton.setFont(new Font("宋体", Font.BOLD, 16));
        backButton.setBackground(new Color(150, 100, 100));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(this);
        
        startButton = new JButton("开始战斗");
        startButton.setFont(new Font("宋体", Font.BOLD, 18));
        startButton.setBackground(new Color(100, 150, 100));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setEnabled(false);
        startButton.addActionListener(this);
        
        btnGbc.gridx = 0;
        btnGbc.gridy = 0;
        buttonPanel.add(backButton, btnGbc);
        
        btnGbc.gridx = 1;
        btnGbc.gridy = 0;
        buttonPanel.add(startButton, btnGbc);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 20, 20, 20);
        add(buttonPanel, gbc);
    }
    
    private JPanel createWeaponPanel(boolean isPlayer1) {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(60, 60, 70));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.gridx = 0;
        
        WeaponType[] weapons = WeaponType.values();
        
        for (int i = 0; i < weapons.length; i++) {
            WeaponType weapon = weapons[i];
            JButton button = createWeaponButton(weapon, isPlayer1);
            
            if (isPlayer1) {
                p1WeaponButtons.add(button);
            } else {
                p2WeaponButtons.add(button);
            }
            
            gbc.gridy = i;
            panel.add(button, gbc);
        }
        
        JPanel filler = new JPanel();
        filler.setBackground(new Color(60, 60, 70));
        gbc.gridy = weapons.length;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(filler, gbc);
        
        return panel;
    }
    
    private JButton createWeaponButton(WeaponType weapon, boolean isPlayer1) {
        JButton button = new JButton();
        button.setFont(new Font("宋体", Font.BOLD, 14));
        button.setBackground(new Color(80, 80, 90));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setOpaque(true);
        button.setBorderPainted(true);
        
        String html = "<html><body style='padding: 10px;'>" +
                      "<b><font color='white'>" + weapon.getName() + "</font></b><br>" +
                      "<font size='-1' color='lightgray'>" +
                      "长度: " + (int)weapon.getLength() + " | " +
                      "耐久: " + (int)weapon.getDurability() + "<br>" +
                      "平衡伤害: " + (int)weapon.getBalanceDamage() + " | " +
                      "兵刃伤害: " + (int)weapon.getWeaponDamage() +
                      "</font></body></html>";
        
        button.setText(html);
        button.setActionCommand(weapon.name() + "_" + (isPlayer1 ? "P1" : "P2"));
        button.addActionListener(this);
        
        return button;
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        
        if (source == backButton) {
            mainFrame.returnToMenu();
        } else if (source == startButton) {
            WeaponType p2Weapon = selectedP2Weapon;
            
            if (!gameEngine.isPvp() || p2Weapon == null) {
                WeaponType[] weapons = WeaponType.values();
                p2Weapon = weapons[(int)(Math.random() * weapons.length)];
            }
            
            mainFrame.startGameWithWeapons(selectedP1Weapon, p2Weapon);
        } else if (source instanceof JButton) {
            String command = ((JButton) source).getActionCommand();
            if (command != null) {
                String[] parts = command.split("_");
                if (parts.length == 2) {
                    WeaponType weapon = WeaponType.valueOf(parts[0]);
                    boolean isPlayer1 = "P1".equals(parts[1]);
                    
                    if (isPlayer1) {
                        selectWeapon(weapon, true);
                    } else if (gameEngine.isPvp()) {
                        selectWeapon(weapon, false);
                    }
                }
            }
        }
    }
    
    private void selectWeapon(WeaponType weapon, boolean isPlayer1) {
        List<JButton> buttons = isPlayer1 ? p1WeaponButtons : p2WeaponButtons;
        JLabel label = isPlayer1 ? p1SelectionLabel : p2SelectionLabel;
        
        for (JButton button : buttons) {
            button.setBackground(new Color(80, 80, 90));
        }
        
        for (JButton button : buttons) {
            String command = button.getActionCommand();
            if (command != null && command.startsWith(weapon.name())) {
                button.setBackground(isPlayer1 ? new Color(50, 100, 150) : new Color(150, 80, 80));
            }
        }
        
        if (isPlayer1) {
            selectedP1Weapon = weapon;
        } else {
            selectedP2Weapon = weapon;
        }
        
        label.setText(weapon.getName());
        label.setForeground(isPlayer1 ? new Color(100, 200, 255) : new Color(255, 150, 150));
        
        updateStartButton();
    }
    
    private void updateStartButton() {
        boolean canStart = selectedP1Weapon != null;
        
        if (gameEngine.isPvp()) {
            canStart = selectedP1Weapon != null && selectedP2Weapon != null;
        }
        
        startButton.setEnabled(canStart);
        
        if (canStart) {
            startButton.setBackground(new Color(50, 150, 50));
        } else {
            startButton.setBackground(new Color(100, 150, 100));
        }
    }
}
