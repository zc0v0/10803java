package com.game.ui;

import com.game.game.GameEngine;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;

public class MainFrame extends JFrame {
    private static final String TITLE = "古典兵器拼刀";
    private static final int WIDTH = 1024;
    private static final int HEIGHT = 768;
    
    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    
    private final GameEngine gameEngine;
    private final InputHandler inputHandler;
    
    private MainMenuPanel menuPanel;
    private GamePanel gamePanel;
    
    public MainFrame() {
        setTitle(TITLE);
        setSize(WIDTH, HEIGHT);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        gameEngine = new GameEngine();
        inputHandler = new InputHandler(gameEngine);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        createPanels();
        
        add(mainPanel);
        
        setFocusable(true);
        requestFocusInWindow();
    }
    
    private void createPanels() {
        menuPanel = new MainMenuPanel(this);
        gamePanel = new GamePanel(this, gameEngine);
        
        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(gamePanel, "GAME");
        
        showPanel("MENU");
    }
    
    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
        
        if ("GAME".equals(panelName)) {
            gamePanel.requestFocusInWindow();
            gamePanel.addKeyListener(inputHandler);
        } else {
            gamePanel.removeKeyListener(inputHandler);
        }
    }
    
    public GameEngine getGameEngine() {
        return gameEngine;
    }
    
    public InputHandler getInputHandler() {
        return inputHandler;
    }
    
    public void startGame(boolean isPvp) {
        gameEngine.startNewGame(isPvp, menuPanel.getSelectedDifficulty());
        createWeaponSelectPanel();
        showPanel("WEAPON_SELECT");
    }
    
    private void createWeaponSelectPanel() {
        WeaponSelectPanel weaponSelectPanel = new WeaponSelectPanel(this, gameEngine);
        mainPanel.add(weaponSelectPanel, "WEAPON_SELECT");
    }
    
    public void startGameWithWeapons(com.game.model.WeaponType p1Weapon, 
                                        com.game.model.WeaponType p2Weapon) {
        gameEngine.selectWeapons(p1Weapon, p2Weapon);
        showPanel("GAME");
        gamePanel.startGameLoop();
    }
    
    public void returnToMenu() {
        gamePanel.stopGameLoop();
        gameEngine.setState(com.game.game.GameState.MENU);
        showPanel("MENU");
    }
    
    public void restartGame() {
        gamePanel.stopGameLoop();
        gameEngine.setState(com.game.game.GameState.MENU);
        createWeaponSelectPanel();
        showPanel("WEAPON_SELECT");
    }
}
