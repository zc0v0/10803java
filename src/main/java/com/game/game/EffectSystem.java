package com.game.game;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class EffectSystem {
    private final List<Effect> effects;
    
    public EffectSystem() {
        this.effects = new ArrayList<>();
    }
    
    public void update(double deltaTime) {
        Iterator<Effect> it = effects.iterator();
        while (it.hasNext()) {
            Effect effect = it.next();
            effect.update(deltaTime);
            if (effect.isExpired()) {
                it.remove();
            }
        }
    }
    
    public void addParryEffect(double x, double y) {
        effects.add(new ParryEffect(x, y));
    }
    
    public void addPerfectParryEffect(double x, double y) {
        effects.add(new PerfectParryEffect(x, y));
    }
    
    public void addClashEffect(double x, double y) {
        effects.add(new ClashEffect(x, y));
    }
    
    public void addHitEffect(double x, double y) {
        effects.add(new HitEffect(x, y));
    }
    
    public void addWeaponBreakEffect(double x, double y) {
        effects.add(new WeaponBreakEffect(x, y));
    }
    
    public void addCloseCombatEffect(double x, double y) {
        effects.add(new CloseCombatEffect(x, y));
    }
    
    public void clearEffects() {
        effects.clear();
    }
    
    public List<Effect> getEffects() {
        return effects;
    }
    
    public static abstract class Effect {
        protected final double x;
        protected final double y;
        protected double lifetime;
        protected double maxLifetime;
        protected double progress;
        
        public Effect(double x, double y, double maxLifetime) {
            this.x = x;
            this.y = y;
            this.maxLifetime = maxLifetime;
            this.lifetime = maxLifetime;
            this.progress = 0;
        }
        
        public void update(double deltaTime) {
            lifetime -= deltaTime;
            progress = 1.0 - (lifetime / maxLifetime);
        }
        
        public boolean isExpired() {
            return lifetime <= 0;
        }
        
        public double getX() { return x; }
        public double getY() { return y; }
        public double getProgress() { return progress; }
        public double getLifetime() { return lifetime; }
    }
    
    public static class ParryEffect extends Effect {
        private final Color baseColor;
        
        public ParryEffect(double x, double y) {
            super(x, y, 300);
            this.baseColor = new Color(200, 200, 255);
        }
        
        public Color getColor() {
            int alpha = (int) (255 * (1.0 - getProgress()));
            return new Color(
                baseColor.getRed(),
                baseColor.getGreen(),
                baseColor.getBlue(),
                Math.max(0, Math.min(255, alpha))
            );
        }
        
        public double getRadius() {
            return 20 + getProgress() * 40;
        }
    }
    
    public static class PerfectParryEffect extends Effect {
        private final Color baseColor;
        
        public PerfectParryEffect(double x, double y) {
            super(x, y, 500);
            this.baseColor = new Color(255, 215, 0);
        }
        
        public Color getColor() {
            int alpha = (int) (255 * (1.0 - getProgress()));
            return new Color(
                baseColor.getRed(),
                baseColor.getGreen(),
                baseColor.getBlue(),
                Math.max(0, Math.min(255, alpha))
            );
        }
        
        public double getRadius() {
            return 30 + getProgress() * 60;
        }
        
        public int getRingCount() {
            return 3;
        }
    }
    
    public static class ClashEffect extends Effect {
        private final Color baseColor;
        
        public ClashEffect(double x, double y) {
            super(x, y, 250);
            this.baseColor = new Color(255, 150, 100);
        }
        
        public Color getColor() {
            int alpha = (int) (255 * (1.0 - getProgress()));
            return new Color(
                baseColor.getRed(),
                baseColor.getGreen(),
                baseColor.getBlue(),
                Math.max(0, Math.min(255, alpha))
            );
        }
        
        public double getRadius() {
            return 15 + getProgress() * 25;
        }
        
        public int getSparks() {
            return (int) (5 * (1.0 - getProgress()));
        }
    }
    
    public static class HitEffect extends Effect {
        private final Color baseColor;
        
        public HitEffect(double x, double y) {
            super(x, y, 200);
            this.baseColor = new Color(255, 100, 100);
        }
        
        public Color getColor() {
            int alpha = (int) (200 * (1.0 - getProgress()));
            return new Color(
                baseColor.getRed(),
                baseColor.getGreen(),
                baseColor.getBlue(),
                Math.max(0, Math.min(255, alpha))
            );
        }
        
        public double getRadius() {
            return 10 + getProgress() * 20;
        }
    }
    
    public static class WeaponBreakEffect extends Effect {
        private final Color baseColor;
        private final List<Particle> particles;
        
        public WeaponBreakEffect(double x, double y) {
            super(x, y, 800);
            this.baseColor = new Color(192, 192, 192);
            this.particles = new ArrayList<>();
            
            for (int i = 0; i < 12; i++) {
                double angle = Math.toRadians(Math.random() * 360);
                double speed = 50 + Math.random() * 100;
                particles.add(new Particle(x, y, angle, speed));
            }
        }
        
        @Override
        public void update(double deltaTime) {
            super.update(deltaTime);
            for (Particle p : particles) {
                p.update(deltaTime);
            }
        }
        
        public Color getColor() {
            int alpha = (int) (255 * (1.0 - getProgress() * 0.5));
            return new Color(
                baseColor.getRed(),
                baseColor.getGreen(),
                baseColor.getBlue(),
                Math.max(0, Math.min(255, alpha))
            );
        }
        
        public List<Particle> getParticles() {
            return particles;
        }
        
        public static class Particle {
            private double x;
            private double y;
            private final double angle;
            private final double speed;
            private double vx;
            private double vy;
            
            public Particle(double x, double y, double angle, double speed) {
                this.x = x;
                this.y = y;
                this.angle = angle;
                this.speed = speed;
                this.vx = Math.cos(angle) * speed;
                this.vy = Math.sin(angle) * speed;
            }
            
            public void update(double deltaTime) {
                x += vx * deltaTime * 0.01;
                y += vy * deltaTime * 0.01;
                vy += deltaTime * 0.5;
            }
            
            public double getX() { return x; }
            public double getY() { return y; }
        }
    }
    
    public static class CloseCombatEffect extends Effect {
        private final Color baseColor;
        
        public CloseCombatEffect(double x, double y) {
            super(x, y, 600);
            this.baseColor = new Color(255, 50, 50);
        }
        
        public Color getColor() {
            int alpha = (int) (200 * (1.0 - getProgress() * 0.7));
            return new Color(
                baseColor.getRed(),
                baseColor.getGreen(),
                baseColor.getBlue(),
                Math.max(0, Math.min(255, alpha))
            );
        }
        
        public double getPulseSize() {
            return 80 + Math.sin(getProgress() * Math.PI * 4) * 20;
        }
    }
}
