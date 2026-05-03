package com.game.game;

import com.game.model.AttackType;
import com.game.model.Difficulty;
import com.game.model.Player;
import java.util.Random;

public class AISystem {
    private Player player;
    private Player opponent;
    private Difficulty difficulty;
    private Random random;
    
    private double stateTimer;
    private AIState currentState;
    private double moveDirection;
    
    private double predictionTime;
    private AttackType predictedAttack;
    private double predictedAttackProgress;
    
    public AISystem() {
        this.random = new Random();
        this.currentState = AIState.IDLE;
        this.stateTimer = 0;
        this.moveDirection = 0;
    }
    
    public void setPlayer(Player player) {
        this.player = player;
    }
    
    public void setOpponent(Player opponent) {
        this.opponent = opponent;
    }
    
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
    
    public void update(double deltaTime) {
        if (player == null || opponent == null || player.isStunned()) {
            return;
        }
        
        double distance = Math.sqrt(
            Math.pow(player.getX() - opponent.getX(), 2) +
            Math.pow(player.getY() - opponent.getY(), 2)
        );
        
        predictOpponentAttack(deltaTime);
        
        updateAIState(deltaTime, distance);
        
        executeState(deltaTime, distance);
    }
    
    private void predictOpponentAttack(double deltaTime) {
        if (opponent.isAttacking() && opponent.getCurrentAttackType() != null) {
            predictedAttack = opponent.getCurrentAttackType();
            predictedAttackProgress = opponent.getAttackProgress();
            predictionTime = 0;
        } else {
            predictionTime += deltaTime;
            if (predictionTime > 500) {
                predictedAttack = null;
                predictedAttackProgress = 0;
            }
        }
    }
    
    private void updateAIState(double deltaTime, double distance) {
        stateTimer -= deltaTime;
        
        if (stateTimer <= 0) {
            decideNextState(distance);
        }
        
        if (predictedAttack != null && shouldParry(distance)) {
            currentState = AIState.PARRY;
            stateTimer = getParryReactionTime();
        }
    }
    
    private void decideNextState(double distance) {
        double reactionMultiplier = difficulty.getAiReactionMultiplier();
        double baseThinkTime = 1000 / reactionMultiplier;
        
        if (player.isInCloseCombat()) {
            currentState = AIState.CLOSE_COMBAT;
            stateTimer = baseThinkTime * 0.5;
        } else if (distance > getOptimalRange() * 1.5) {
            currentState = AIState.APPROACH;
            stateTimer = baseThinkTime * 0.8;
        } else if (distance < getOptimalRange() * 0.7) {
            currentState = AIState.RETREAT;
            stateTimer = baseThinkTime * 0.6;
        } else {
            double attackChance = 0.4 + (1.0 - reactionMultiplier) * 0.3;
            
            if (random.nextDouble() < attackChance) {
                currentState = AIState.ATTACK;
                stateTimer = baseThinkTime;
            } else {
                currentState = AIState.MOVE;
                stateTimer = baseThinkTime * 0.7;
            }
        }
    }
    
    private double getOptimalRange() {
        if (player.getWeapon() != null && !player.isWeaponBroken()) {
            return player.getWeapon().getHitboxLength() * 1.2;
        }
        return 100;
    }
    
    private boolean shouldParry(double distance) {
        if (player.isParrying() || player.isAttacking() || player.isWeaponBroken()) {
            return false;
        }
        
        if (predictedAttack == null) {
            return false;
        }
        
        if (distance > getOptimalRange() * 2) {
            return false;
        }
        
        double parryWindowStart = 0.3;
        double parryWindowEnd = 0.6;
        
        if (difficulty == Difficulty.EASY) {
            parryWindowStart = 0.4;
            parryWindowEnd = 0.5;
        } else if (difficulty == Difficulty.HARD) {
            parryWindowStart = 0.35;
            parryWindowEnd = 0.65;
        } else if (difficulty == Difficulty.EXTREME) {
            parryWindowStart = 0.3;
            parryWindowEnd = 0.7;
        }
        
        double attackProgress = opponent.getAttackProgress();
        if (attackProgress >= parryWindowStart && attackProgress <= parryWindowEnd) {
            double parrySuccessChance = 0.5 * difficulty.getAiReactionMultiplier();
            
            if (difficulty == Difficulty.EXTREME) {
                parrySuccessChance = 0.8;
            } else if (difficulty == Difficulty.HARD) {
                parrySuccessChance = 0.6;
            } else if (difficulty == Difficulty.NORMAL) {
                parrySuccessChance = 0.4;
            } else {
                parrySuccessChance = 0.2;
            }
            
            return random.nextDouble() < parrySuccessChance;
        }
        
        return false;
    }
    
    private double getParryReactionTime() {
        return switch (difficulty) {
            case EASY -> 400;
            case NORMAL -> 250;
            case HARD -> 150;
            case EXTREME -> 80;
        };
    }
    
    private void executeState(double deltaTime, double distance) {
        double moveSpeed = 3;
        
        switch (currentState) {
            case IDLE:
                break;
                
            case APPROACH:
                moveTowardsOpponent(moveSpeed);
                break;
                
            case RETREAT:
                moveAwayFromOpponent(moveSpeed);
                break;
                
            case MOVE:
                if (moveDirection == 0) {
                    moveDirection = random.nextDouble() > 0.5 ? 1 : -1;
                }
                moveSideways(moveSpeed * moveDirection);
                break;
                
            case ATTACK:
                executeAttack(distance);
                break;
                
            case PARRY:
                player.startParry();
                break;
                
            case CLOSE_COMBAT:
                if (distance < 100) {
                    executeCloseCombat();
                } else {
                    moveTowardsOpponent(moveSpeed * 1.5);
                }
                break;
        }
    }
    
    private void moveTowardsOpponent(double speed) {
        double dx = opponent.getX() - player.getX();
        double dy = opponent.getY() - player.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 0) {
            player.setX(player.getX() + (dx / distance) * speed);
            player.setY(player.getY() + (dy / distance) * speed);
        }
    }
    
    private void moveAwayFromOpponent(double speed) {
        double dx = player.getX() - opponent.getX();
        double dy = player.getY() - opponent.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 0) {
            player.setX(player.getX() + (dx / distance) * speed);
            player.setY(player.getY() + (dy / distance) * speed);
        }
    }
    
    private void moveSideways(double speed) {
        double dx = opponent.getX() - player.getX();
        double dy = opponent.getY() - player.getY();
        double angle = Math.atan2(dy, dx);
        
        player.setX(player.getX() + Math.cos(angle + Math.PI / 2) * speed);
        player.setY(player.getY() + Math.sin(angle + Math.PI / 2) * speed);
    }
    
    private void executeAttack(double distance) {
        if (player.isAttacking() || player.isStunned()) {
            return;
        }
        
        AttackType attackType = selectBestAttackType(distance);
        
        if (attackType != null) {
            player.startAttack(attackType);
        }
    }
    
    private AttackType selectBestAttackType(double distance) {
        if (player.isWeaponBroken()) {
            return AttackType.HORIZONTAL;
        }
        
        double optimalRange = getOptimalRange();
        
        if (distance > optimalRange * 1.2) {
            return AttackType.THRUST;
        } else if (distance < optimalRange * 0.8) {
            return AttackType.BACKHAND;
        }
        
        double randomValue = random.nextDouble();
        double cumulative = 0;
        
        if (difficulty == Difficulty.EXTREME || difficulty == Difficulty.HARD) {
            if (predictedAttack != null) {
                return getCounterAttack(predictedAttack);
            }
        }
        
        AttackType[] attacks = {
            AttackType.OVERHEAD,
            AttackType.HORIZONTAL,
            AttackType.SLASH,
            AttackType.THRUST,
            AttackType.BACKHAND
        };
        
        double[] weights = {0.25, 0.25, 0.2, 0.15, 0.15};
        
        for (int i = 0; i < attacks.length; i++) {
            cumulative += weights[i];
            if (randomValue < cumulative) {
                return attacks[i];
            }
        }
        
        return AttackType.HORIZONTAL;
    }
    
    private AttackType getCounterAttack(AttackType incomingAttack) {
        return switch (incomingAttack) {
            case OVERHEAD -> AttackType.SLASH;
            case HORIZONTAL -> AttackType.OVERHEAD;
            case SLASH -> AttackType.HORIZONTAL;
            case THRUST -> AttackType.HORIZONTAL;
            case BACKHAND -> AttackType.SLASH;
        };
    }
    
    private void executeCloseCombat() {
        if (player.isAttacking() || player.isStunned()) {
            return;
        }
        
        double attackChance = 0.7 * difficulty.getAiReactionMultiplier();
        
        if (random.nextDouble() < attackChance) {
            player.startAttack(AttackType.HORIZONTAL);
        }
    }
    
    public enum AIState {
        IDLE,
        APPROACH,
        RETREAT,
        MOVE,
        ATTACK,
        PARRY,
        CLOSE_COMBAT
    }
}
