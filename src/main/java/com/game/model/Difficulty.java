package com.game.model;

public enum Difficulty {
    EASY("简单", 0.6, 0.8, 1.2),
    NORMAL("普通", 0.8, 1.0, 1.0),
    HARD("困难", 1.0, 1.2, 0.8),
    EXTREME("极难", 1.2, 1.5, 0.6);

    private final String name;
    private final double aiReactionMultiplier;
    private final double aiDamageMultiplier;
    private final double playerParryWindowMultiplier;

    Difficulty(String name, double aiReactionMultiplier, 
               double aiDamageMultiplier, double playerParryWindowMultiplier) {
        this.name = name;
        this.aiReactionMultiplier = aiReactionMultiplier;
        this.aiDamageMultiplier = aiDamageMultiplier;
        this.playerParryWindowMultiplier = playerParryWindowMultiplier;
    }

    public String getName() { return name; }
    public double getAiReactionMultiplier() { return aiReactionMultiplier; }
    public double getAiDamageMultiplier() { return aiDamageMultiplier; }
    public double getPlayerParryWindowMultiplier() { return playerParryWindowMultiplier; }
}
