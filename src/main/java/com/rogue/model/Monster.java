package com.rogue.model;

public class Monster {
    private final MonsterType type;
    private Position position;
    private int hp;
    private int maxHp;
    private boolean awake;

    public Monster(MonsterType type, Position position) {
        this.type = type;
        this.position = position;
        int baseHp = type.getLevel() * 8 + (int)(Math.random() * 8);
        this.maxHp = Math.max(4, baseHp);
        this.hp = this.maxHp;
        this.awake = false;
    }

    public MonsterType getType() { return type; }
    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }

    public int getMaxHp() { return maxHp; }
    public boolean isAwake() { return awake; }
    public void setAwake(boolean awake) { this.awake = awake; }

    public char getSymbol() { return type.getSymbol(); }
    public String getName() { return type.getName(); }

    public boolean isDead() {
        return hp <= 0;
    }
}
