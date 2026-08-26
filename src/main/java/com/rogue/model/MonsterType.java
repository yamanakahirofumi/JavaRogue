package com.rogue.model;

public enum MonsterType {
    AQUATOR('A', 5, 2, 20, 1, 3, "Aquator"),
    BAT('B', 1, 3, 1, 1, 2, "Bat"),
    CENTAUR('C', 4, 4, 17, 1, 6, "Centaur"),
    DRAGON('D', 10, -1, 5000, 1, 10, "Dragon"),
    EMU('E', 1, 7, 2, 1, 2, "Emu"),
    FLYTRAP('F', 8, 3, 80, 1, 4, "Flytrap"),
    GRIFFIN('G', 13, 2, 2000, 1, 8, "Griffin"),
    HOBGOBLIN('H', 1, 5, 3, 1, 8, "Hobgoblin"),
    ICE_MONSTER('I', 1, 9, 5, 1, 2, "Ice Monster"),
    JABBERWOCK('J', 15, 6, 3000, 2, 12, "Jabberwock"),
    KESTREL('K', 1, 7, 1, 1, 4, "Kestrel"),
    LEPRECHAUN('L', 3, 8, 10, 1, 1, "Leprechaun"),
    MEDUSA('M', 8, 2, 200, 1, 6, "Medusa"),
    NYMPH('N', 3, 9, 37, 1, 1, "Nymph"),
    ORC('O', 1, 6, 5, 1, 8, "Orc"),
    PHANTOM('P', 8, 3, 120, 1, 4, "Phantom"),
    QUAGGOTH('Q', 3, 2, 15, 1, 10, "Quaggoth"),
    RATTLESNAKE('R', 2, 3, 9, 1, 6, "Rattlesnake"),
    SNAKE('S', 1, 5, 2, 1, 3, "Snake"),
    TROLL('T', 6, 4, 120, 1, 8, "Troll"),
    UR_VILE('U', 7, -2, 190, 1, 10, "Ur-vile"),
    VAMPIRE('V', 8, 1, 350, 1, 10, "Vampire"),
    WRAITH('W', 5, 4, 55, 1, 6, "Wraith"),
    XORN('X', 7, -2, 190, 1, 8, "Xorn"),
    YETI('Y', 4, 6, 50, 1, 6, "Yeti"),
    ZOMBIE('Z', 2, 8, 6, 1, 8, "Zombie");

    private final char symbol;
    private final int level;
    private final int armorClass;
    private final int exp;
    private final int minDamage;
    private final int maxDamage;
    private final String name;

    MonsterType(char symbol, int level, int armorClass, int exp, int minDamage, int maxDamage, String name) {
        this.symbol = symbol;
        this.level = level;
        this.armorClass = armorClass;
        this.exp = exp;
        this.minDamage = minDamage;
        this.maxDamage = maxDamage;
        this.name = name;
    }

    public char getSymbol() { return symbol; }
    public int getLevel() { return level; }
    public int getArmorClass() { return armorClass; }
    public int getExp() { return exp; }
    public int getMinDamage() { return minDamage; }
    public int getMaxDamage() { return maxDamage; }
    public String getName() { return name; }

    public static MonsterType getRandomForDepth(int depth) {
        MonsterType[] types = values();
        // Filter suitable monsters based on dungeon depth
        java.util.List<MonsterType> pool = new java.util.ArrayList<>();
        for (MonsterType t : types) {
            if (t.level <= depth + 2) {
                pool.add(t);
            }
        }
        if (pool.isEmpty()) return SNAKE;
        return pool.get((int)(Math.random() * pool.size()));
    }
}
