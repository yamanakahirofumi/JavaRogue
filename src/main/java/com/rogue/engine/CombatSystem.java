package com.rogue.engine;

import com.rogue.model.Monster;
import com.rogue.model.Player;

import java.util.Random;

/**
 * Combat mechanics based on d20 rolls against Armor Class.
 */
public class CombatSystem {
    private final Random random;

    public CombatSystem() {
        this.random = new Random();
    }

    public CombatSystem(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Player attacks monster.
     * Returns log message describing the result.
     */
    public String playerAttack(Player player, Monster monster) {
        monster.setAwake(true);

        int roll = 1 + random.nextInt(20);
        int hitBonus = player.getLevel();
        int targetAC = monster.getType().getArmorClass();

        // Standard D&D 1st ed / Rogue rule: hit if (roll + hitBonus >= 20 - AC)
        boolean hit = (roll + hitBonus >= 20 - targetAC);

        if (hit) {
            int baseDamage = 1 + random.nextInt(6);
            if (player.getEquippedWeapon() != null) {
                baseDamage += player.getEquippedWeapon().getValue();
            }
            int strBonus = (player.getStrength() - 10) / 2;
            int totalDamage = Math.max(1, baseDamage + strBonus);

            monster.setHp(monster.getHp() - totalDamage);
            if (monster.isDead()) {
                player.addExp(monster.getType().getExp());
                return String.format("You defeated the %s! (+%d exp)", monster.getName(), monster.getType().getExp());
            } else {
                return String.format("You hit the %s for %d damage.", monster.getName(), totalDamage);
            }
        } else {
            return String.format("You missed the %s.", monster.getName());
        }
    }

    /**
     * Monster attacks player.
     * Returns log message describing the result.
     */
    public String monsterAttack(Monster monster, Player player) {
        int roll = 1 + random.nextInt(20);
        int hitBonus = monster.getType().getLevel();
        int targetAC = player.getArmorClass();

        boolean hit = (roll + hitBonus >= 20 - targetAC);

        if (hit) {
            int minDmg = monster.getType().getMinDamage();
            int maxDmg = monster.getType().getMaxDamage();
            int damage = minDmg + random.nextInt(Math.max(1, maxDmg - minDmg + 1));

            player.setHp(player.getHp() - damage);
            return String.format("The %s hits you for %d damage!", monster.getName(), damage);
        } else {
            return String.format("The %s missed you.", monster.getName());
        }
    }
}
