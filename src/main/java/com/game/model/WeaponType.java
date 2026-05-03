package com.game.model;

public enum WeaponType {
    DAGGER("匕首", 40, 80, 25, 120, 15, 35, 8),
    SHORT_SWORD("短剑", 70, 95, 45, 90, 18, 45, 12),
    LONG_SWORD("长剑", 100, 110, 60, 70, 20, 55, 15),
    SPEAR("长枪", 140, 90, 75, 50, 25, 65, 18),
    HALBERD("戟", 120, 100, 65, 60, 22, 60, 16),
    TWIN_BLADES("双刀", 80, 105, 50, 85, 16, 40, 10);

    private final String name;
    private final double length;
    private final double durability;
    private final double weight;
    private final double speed;
    private final double balanceDamage;
    private final double weaponDamage;
    private final double parryWindow;

    WeaponType(String name, double length, double durability, double weight, 
               double speed, double balanceDamage, double weaponDamage, double parryWindow) {
        this.name = name;
        this.length = length;
        this.durability = durability;
        this.weight = weight;
        this.speed = speed;
        this.balanceDamage = balanceDamage;
        this.weaponDamage = weaponDamage;
        this.parryWindow = parryWindow;
    }

    public String getName() { return name; }
    public double getLength() { return length; }
    public double getDurability() { return durability; }
    public double getWeight() { return weight; }
    public double getSpeed() { return speed; }
    public double getBalanceDamage() { return balanceDamage; }
    public double getWeaponDamage() { return weaponDamage; }
    public double getParryWindow() { return parryWindow; }

    public double getEffectiveSpeed() {
        return speed - (weight * 0.3);
    }
}
