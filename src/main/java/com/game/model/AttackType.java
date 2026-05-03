package com.game.model;

public enum AttackType {
    OVERHEAD("劈砍", 90, 1.2, 0.8, 1.0),
    HORIZONTAL("横扫", 0, 1.0, 1.2, 1.0),
    THRUST("刺击", -45, 0.8, 0.6, 1.5),
    SLASH("斜砍", 45, 1.1, 1.0, 1.0),
    BACKHAND("反手", -90, 0.9, 1.1, 0.9);

    private final String name;
    private final double baseAngle;
    private final double balanceMultiplier;
    private final double weaponDamageMultiplier;
    private final double parryDifficultyMultiplier;

    AttackType(String name, double baseAngle, 
               double balanceMultiplier, double weaponDamageMultiplier, 
               double parryDifficultyMultiplier) {
        this.name = name;
        this.baseAngle = baseAngle;
        this.balanceMultiplier = balanceMultiplier;
        this.weaponDamageMultiplier = weaponDamageMultiplier;
        this.parryDifficultyMultiplier = parryDifficultyMultiplier;
    }

    public String getName() { return name; }
    public double getBaseAngle() { return baseAngle; }
    public double getBalanceMultiplier() { return balanceMultiplier; }
    public double getWeaponDamageMultiplier() { return weaponDamageMultiplier; }
    public double getParryDifficultyMultiplier() { return parryDifficultyMultiplier; }
}
