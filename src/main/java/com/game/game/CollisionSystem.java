package com.game.game;

import com.game.model.*;

public class CollisionSystem {
    private CollisionResult lastResult;
    
    public CollisionSystem() {
        this.lastResult = new CollisionResult();
    }
    
    public boolean checkWeaponCollision(AttackTrajectory trajectory, Player defender, Difficulty difficulty) {
        lastResult.reset();
        
        if (trajectory.getProgress() < 0.3 || trajectory.getProgress() > 0.85) {
            return false;
        }
        
        Player attacker = trajectory.getAttacker();
        AttackType attackType = trajectory.getAttackType();
        
        double trajStartX = trajectory.getStartX();
        double trajStartY = trajectory.getStartY();
        double trajEndX = trajectory.getEndX();
        double trajEndY = trajectory.getEndY();
        
        double trajCurrentX = trajStartX + (trajEndX - trajStartX) * trajectory.getProgress();
        double trajCurrentY = trajStartY + (trajEndY - trajStartY) * trajectory.getProgress();
        
        double defenderX = defender.getX();
        double defenderY = defender.getY();
        
        double distance = Math.sqrt(
            Math.pow(trajCurrentX - defenderX, 2) +
            Math.pow(trajCurrentY - defenderY, 2)
        );
        
        double hitRadius = 60;
        double weaponLength = 0;
        
        if (attacker.getWeapon() != null && !attacker.isWeaponBroken()) {
            weaponLength = attacker.getWeapon().getHitboxLength();
        } else {
            weaponLength = 40;
        }
        
        hitRadius += weaponLength * 0.3;
        
        if (defender.isInParryWindow()) {
            double parryWindowBonus = 1.0;
            if (difficulty != null && !defender.isAI()) {
                parryWindowBonus = difficulty.getPlayerParryWindowMultiplier();
            }
            
            double angleDiff = calculateAngleDifference(attacker, defender, attackType);
            double perfectParryThreshold = 15 * parryWindowBonus;
            double goodParryThreshold = 30 * parryWindowBonus;
            
            if (angleDiff < perfectParryThreshold) {
                lastResult.setParried(true);
                lastResult.setPerfectParry(true);
                
                double balanceDamage = attackType.getBalanceMultiplier() * 30;
                double weaponDamage = attackType.getWeaponDamageMultiplier() * 
                                      (attacker.getWeapon() != null ? 
                                       attacker.getWeapon().getType().getWeaponDamage() : 10);
                
                lastResult.setBalanceDamage(balanceDamage);
                lastResult.setWeaponDamage(weaponDamage);
                lastResult.setHit(true);
                
                return true;
            } else if (angleDiff < goodParryThreshold) {
                lastResult.setParried(true);
                lastResult.setPerfectParry(false);
                
                double balanceDamage = attackType.getBalanceMultiplier() * 15;
                double weaponDamage = attackType.getWeaponDamageMultiplier() * 
                                      (attacker.getWeapon() != null ? 
                                       attacker.getWeapon().getType().getWeaponDamage() : 10) * 0.5;
                
                lastResult.setBalanceDamage(balanceDamage);
                lastResult.setWeaponDamage(weaponDamage);
                lastResult.setHit(true);
                
                return true;
            }
        }
        
        if (defender.isAttacking() && defender.getAttackProgress() > 0.3 && 
            defender.getAttackProgress() < 0.7) {
            
            double defenderTrajStartX = defender.getX();
            double defenderTrajStartY = defender.getY();
            AttackType defenderAttackType = defender.getCurrentAttackType();
            
            if (defenderAttackType != null) {
                double defenderWeaponLength = 0;
                if (defender.getWeapon() != null && !defender.isWeaponBroken()) {
                    defenderWeaponLength = defender.getWeapon().getHitboxLength();
                } else {
                    defenderWeaponLength = 40;
                }
                
                double defenderAngleRad = Math.toRadians(defender.getRotation() + defenderAttackType.getBaseAngle());
                double defenderTrajEndX = defenderTrajStartX + Math.cos(defenderAngleRad) * defenderWeaponLength;
                double defenderTrajEndY = defenderTrajStartY + Math.sin(defenderAngleRad) * defenderWeaponLength;
                
                double defenderCurrentX = defenderTrajStartX + (defenderTrajEndX - defenderTrajStartX) * defender.getAttackProgress();
                double defenderCurrentY = defenderTrajStartY + (defenderTrajEndY - defenderTrajStartY) * defender.getAttackProgress();
                
                double weaponDistance = Math.sqrt(
                    Math.pow(trajCurrentX - defenderCurrentX, 2) +
                    Math.pow(trajCurrentY - defenderCurrentY, 2)
                );
                
                if (weaponDistance < 40) {
                    lastResult.setWeaponClash(true);
                    
                    double balanceDamage = attackType.getBalanceMultiplier() * 10;
                    double weaponDamage = attackType.getWeaponDamageMultiplier() * 
                                          (attacker.getWeapon() != null ? 
                                           attacker.getWeapon().getType().getWeaponDamage() : 10) * 0.3;
                    
                    lastResult.setBalanceDamage(balanceDamage);
                    lastResult.setWeaponDamage(weaponDamage);
                    lastResult.setHit(true);
                    
                    return true;
                }
            }
        }
        
        if (distance < hitRadius) {
            lastResult.setHit(true);
            
            double balanceDamage = attackType.getBalanceMultiplier() * 
                                   (attacker.getWeapon() != null ? 
                                    attacker.getWeapon().getType().getBalanceDamage() : 10);
            
            double weaponDamage = 0;
            if (attacker.getWeapon() != null && !attacker.isWeaponBroken()) {
                weaponDamage = attackType.getWeaponDamageMultiplier() * 
                              attacker.getWeapon().getType().getWeaponDamage();
            }
            
            if (defender.isParrying() && !defender.isInParryWindow()) {
                balanceDamage *= 0.5;
                weaponDamage *= 0.5;
            }
            
            lastResult.setBalanceDamage(balanceDamage);
            lastResult.setWeaponDamage(weaponDamage);
            
            return true;
        }
        
        return false;
    }
    
    private double calculateAngleDifference(Player attacker, Player defender, AttackType attackType) {
        double attackerAngle = attacker.getRotation() + attackType.getBaseAngle();
        double defenderAngle = defender.getRotation();
        
        if (defender.getCurrentAttackType() != null && defender.isAttacking()) {
            defenderAngle += defender.getCurrentAttackType().getBaseAngle();
        }
        
        double diff = Math.abs(attackerAngle - defenderAngle);
        if (diff > 180) {
            diff = 360 - diff;
        }
        
        return diff;
    }
    
    public CollisionResult getLastResult() {
        return lastResult;
    }
}
