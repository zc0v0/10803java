package com.game.ui;

import com.game.game.GameEngine;
import com.game.game.GameState;
import com.game.model.AttackType;
import com.game.model.Player;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Set;

public class InputHandler implements KeyListener {
    private final GameEngine gameEngine;
    
    private final Set<Integer> pressedKeys;
    private boolean parryPressed;
    
    public InputHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.pressedKeys = new HashSet<>();
        this.parryPressed = false;
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        pressedKeys.add(keyCode);
        
        GameState state = gameEngine.getState();
        
        if (state == GameState.PLAYING || state == GameState.CLOSE_COMBAT) {
            handlePlayingInput(keyCode);
        } else if (state == GameState.GAME_OVER) {
            handleGameOverInput(keyCode);
        }
        
        if (keyCode == KeyEvent.VK_ESCAPE) {
            handleEscape();
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        pressedKeys.remove(keyCode);
        
        if (keyCode == KeyEvent.VK_SPACE) {
            parryPressed = false;
            if (gameEngine.getState() == GameState.PLAYING) {
                Player player1 = gameEngine.getPlayer1();
                if (player1 != null) {
                    gameEngine.playerCancelParry(player1);
                }
            }
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
    }
    
    private void handlePlayingInput(int keyCode) {
        Player player1 = gameEngine.getPlayer1();
        Player player2 = gameEngine.getPlayer2();
        
        if (player1 == null) {
            return;
        }
        
        switch (keyCode) {
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                gameEngine.movePlayer(player1, 0, -4);
                break;
                
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                gameEngine.movePlayer(player1, 0, 4);
                break;
                
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                gameEngine.movePlayer(player1, -4, 0);
                break;
                
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                gameEngine.movePlayer(player1, 4, 0);
                break;
                
            case KeyEvent.VK_J:
                gameEngine.playerAttack(player1, AttackType.OVERHEAD);
                break;
                
            case KeyEvent.VK_K:
                gameEngine.playerAttack(player1, AttackType.HORIZONTAL);
                break;
                
            case KeyEvent.VK_L:
                gameEngine.playerAttack(player1, AttackType.THRUST);
                break;
                
            case KeyEvent.VK_U:
                gameEngine.playerAttack(player1, AttackType.SLASH);
                break;
                
            case KeyEvent.VK_I:
                gameEngine.playerAttack(player1, AttackType.BACKHAND);
                break;
                
            case KeyEvent.VK_SPACE:
                if (!parryPressed && gameEngine.getState() == GameState.PLAYING) {
                    parryPressed = true;
                    gameEngine.playerParry(player1);
                }
                break;
        }
        
        if (gameEngine.isPvp() && player2 != null) {
            switch (keyCode) {
                case KeyEvent.VK_T:
                    gameEngine.movePlayer(player2, 0, -4);
                    break;
                    
                case KeyEvent.VK_G:
                    gameEngine.movePlayer(player2, 0, 4);
                    break;
                    
                case KeyEvent.VK_F:
                    gameEngine.movePlayer(player2, -4, 0);
                    break;
                    
                case KeyEvent.VK_H:
                    gameEngine.movePlayer(player2, 4, 0);
                    break;
                    
                case KeyEvent.VK_NUMPAD1:
                case KeyEvent.VK_1:
                    gameEngine.playerAttack(player2, AttackType.OVERHEAD);
                    break;
                    
                case KeyEvent.VK_NUMPAD2:
                case KeyEvent.VK_2:
                    gameEngine.playerAttack(player2, AttackType.HORIZONTAL);
                    break;
                    
                case KeyEvent.VK_NUMPAD3:
                case KeyEvent.VK_3:
                    gameEngine.playerAttack(player2, AttackType.THRUST);
                    break;
                    
                case KeyEvent.VK_NUMPAD4:
                case KeyEvent.VK_4:
                    gameEngine.playerAttack(player2, AttackType.SLASH);
                    break;
                    
                case KeyEvent.VK_NUMPAD5:
                case KeyEvent.VK_5:
                    gameEngine.playerAttack(player2, AttackType.BACKHAND);
                    break;
                    
                case KeyEvent.VK_ENTER:
                    if (!parryPressed && gameEngine.getState() == GameState.PLAYING) {
                        gameEngine.playerParry(player2);
                    }
                    break;
            }
        }
    }
    
    private void handleGameOverInput(int keyCode) {
        if (keyCode == KeyEvent.VK_R) {
            gameEngine.setState(GameState.WEAPON_SELECT);
        }
    }
    
    private void handleEscape() {
        GameState state = gameEngine.getState();
        
        if (state == GameState.PLAYING || 
            state == GameState.CLOSE_COMBAT || 
            state == GameState.GAME_OVER) {
            gameEngine.setState(GameState.MENU);
        }
    }
    
    public void updateMovement() {
        Player player1 = gameEngine.getPlayer1();
        if (player1 == null) {
            return;
        }
        
        GameState state = gameEngine.getState();
        if (state != GameState.PLAYING && state != GameState.CLOSE_COMBAT) {
            return;
        }
        
        double moveSpeed = 3;
        
        if (pressedKeys.contains(KeyEvent.VK_W) || pressedKeys.contains(KeyEvent.VK_UP)) {
            gameEngine.movePlayer(player1, 0, -moveSpeed);
        }
        if (pressedKeys.contains(KeyEvent.VK_S) || pressedKeys.contains(KeyEvent.VK_DOWN)) {
            gameEngine.movePlayer(player1, 0, moveSpeed);
        }
        if (pressedKeys.contains(KeyEvent.VK_A) || pressedKeys.contains(KeyEvent.VK_LEFT)) {
            gameEngine.movePlayer(player1, -moveSpeed, 0);
        }
        if (pressedKeys.contains(KeyEvent.VK_D) || pressedKeys.contains(KeyEvent.VK_RIGHT)) {
            gameEngine.movePlayer(player1, moveSpeed, 0);
        }
        
        if (gameEngine.isPvp()) {
            Player player2 = gameEngine.getPlayer2();
            if (player2 != null) {
                if (pressedKeys.contains(KeyEvent.VK_T)) {
                    gameEngine.movePlayer(player2, 0, -moveSpeed);
                }
                if (pressedKeys.contains(KeyEvent.VK_G)) {
                    gameEngine.movePlayer(player2, 0, moveSpeed);
                }
                if (pressedKeys.contains(KeyEvent.VK_F)) {
                    gameEngine.movePlayer(player2, -moveSpeed, 0);
                }
                if (pressedKeys.contains(KeyEvent.VK_H)) {
                    gameEngine.movePlayer(player2, moveSpeed, 0);
                }
            }
        }
    }
}
