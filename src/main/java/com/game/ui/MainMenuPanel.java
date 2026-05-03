package com.game.ui;

import com.game.model.Difficulty;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuPanel extends JPanel implements ActionListener {
    private final MainFrame mainFrame;
    
    private Difficulty selectedDifficulty;
    
    private JButton pvpButton;
    private JButton pveButton;
    private JRadioButton easyRadio;
    private JRadioButton normalRadio;
    private JRadioButton hardRadio;
    private JRadioButton extremeRadio;
    private ButtonGroup difficultyGroup;
    
    public MainMenuPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.selectedDifficulty = Difficulty.NORMAL;
        
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 240, 245));
        
        createComponents();
    }
    
    private void createComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 20, 10, 20);
        
        JLabel titleLabel = new JLabel("古典兵器拼刀", SwingConstants.CENTER);
        titleLabel.setFont(new Font("宋体", Font.BOLD, 36));
        titleLabel.setForeground(new Color(60, 60, 120));
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 20, 50, 20);
        add(titleLabel, gbc);
        
        JPanel modePanel = new JPanel();
        modePanel.setLayout(new GridBagLayout());
        modePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150)),
            "游戏模式",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("宋体", Font.BOLD, 16),
            new Color(60, 60, 60)
        ));
        modePanel.setBackground(new Color(250, 250, 250));
        
        GridBagConstraints modeGbc = new GridBagConstraints();
        modeGbc.fill = GridBagConstraints.HORIZONTAL;
        modeGbc.insets = new Insets(10, 15, 10, 15);
        
        pvpButton = new JButton("人人对战");
        pvpButton.setFont(new Font("宋体", Font.BOLD, 18));
        pvpButton.setBackground(new Color(180, 220, 180));
        pvpButton.setForeground(Color.BLACK);
        pvpButton.setFocusPainted(false);
        pvpButton.setOpaque(true);
        pvpButton.addActionListener(this);
        
        pveButton = new JButton("人机对战");
        pveButton.setFont(new Font("宋体", Font.BOLD, 18));
        pveButton.setBackground(new Color(180, 180, 220));
        pveButton.setForeground(Color.BLACK);
        pveButton.setFocusPainted(false);
        pveButton.setOpaque(true);
        pveButton.addActionListener(this);
        
        modeGbc.gridx = 0;
        modeGbc.gridy = 0;
        modePanel.add(pvpButton, modeGbc);
        
        modeGbc.gridx = 1;
        modeGbc.gridy = 0;
        modePanel.add(pveButton, modeGbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 20, 10, 20);
        add(modePanel, gbc);
        
        JPanel difficultyPanel = new JPanel();
        difficultyPanel.setLayout(new GridBagLayout());
        difficultyPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150)),
            "难度选择 (仅人机对战)",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("宋体", Font.BOLD, 16),
            new Color(60, 60, 60)
        ));
        difficultyPanel.setBackground(new Color(250, 250, 250));
        
        GridBagConstraints diffGbc = new GridBagConstraints();
        diffGbc.fill = GridBagConstraints.HORIZONTAL;
        diffGbc.insets = new Insets(5, 10, 5, 10);
        
        easyRadio = new JRadioButton("简单", true);
        easyRadio.setFont(new Font("宋体", Font.PLAIN, 14));
        easyRadio.setBackground(new Color(250, 250, 250));
        easyRadio.setForeground(Color.BLACK);
        easyRadio.addActionListener(this);
        
        normalRadio = new JRadioButton("普通", true);
        normalRadio.setFont(new Font("宋体", Font.PLAIN, 14));
        normalRadio.setBackground(new Color(250, 250, 250));
        normalRadio.setForeground(Color.BLACK);
        normalRadio.addActionListener(this);
        
        hardRadio = new JRadioButton("困难");
        hardRadio.setFont(new Font("宋体", Font.PLAIN, 14));
        hardRadio.setBackground(new Color(250, 250, 250));
        hardRadio.setForeground(Color.BLACK);
        hardRadio.addActionListener(this);
        
        extremeRadio = new JRadioButton("极难");
        extremeRadio.setFont(new Font("宋体", Font.PLAIN, 14));
        extremeRadio.setBackground(new Color(250, 250, 250));
        extremeRadio.setForeground(Color.BLACK);
        extremeRadio.addActionListener(this);
        
        difficultyGroup = new ButtonGroup();
        difficultyGroup.add(easyRadio);
        difficultyGroup.add(normalRadio);
        difficultyGroup.add(hardRadio);
        difficultyGroup.add(extremeRadio);
        
        diffGbc.gridx = 0;
        diffGbc.gridy = 0;
        difficultyPanel.add(easyRadio, diffGbc);
        
        diffGbc.gridx = 1;
        diffGbc.gridy = 0;
        difficultyPanel.add(normalRadio, diffGbc);
        
        diffGbc.gridx = 2;
        diffGbc.gridy = 0;
        difficultyPanel.add(hardRadio, diffGbc);
        
        diffGbc.gridx = 3;
        diffGbc.gridy = 0;
        difficultyPanel.add(extremeRadio, diffGbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 20, 30, 20);
        add(difficultyPanel, gbc);
        
        JLabel instructionsLabel = new JLabel(
            "<html><center>" +
            "<b>操作说明:</b><br>" +
            "WASD - 移动<br>" +
            "J/K/L/U/I - 攻击 (不同攻击方式)<br>" +
            "空格 - 弹反<br>" +
            "ESC - 暂停/返回菜单" +
            "</center></html>",
            SwingConstants.CENTER
        );
        instructionsLabel.setFont(new Font("宋体", Font.PLAIN, 12));
        instructionsLabel.setForeground(new Color(80, 80, 80));
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 20, 20);
        add(instructionsLabel, gbc);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        
        if (source == pvpButton) {
            mainFrame.startGame(true);
        } else if (source == pveButton) {
            mainFrame.startGame(false);
        } else if (source == easyRadio) {
            selectedDifficulty = Difficulty.EASY;
        } else if (source == normalRadio) {
            selectedDifficulty = Difficulty.NORMAL;
        } else if (source == hardRadio) {
            selectedDifficulty = Difficulty.HARD;
        } else if (source == extremeRadio) {
            selectedDifficulty = Difficulty.EXTREME;
        }
    }
    
    public Difficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }
}
