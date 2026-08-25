package com.rogue.engine;

import com.rogue.model.Monster;
import com.rogue.model.MonsterType;
import com.rogue.model.Player;
import com.rogue.model.Position;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CombatSystemTest {

    @Test
    public void testPlayerAttackAndDefeatMonster() {
        CombatSystem combat = new CombatSystem(100L); // Seeded random
        Player player = new Player(new Position(5, 5));
        Monster monster = new Monster(MonsterType.SNAKE, new Position(5, 6));

        int initialMonsterHp = monster.getHp();
        String result = combat.playerAttack(player, monster);

        assertNotNull(result);
        assertTrue(monster.isAwake(), "Monster should wake up when attacked");
        assertTrue(monster.getHp() < initialMonsterHp || result.contains("missed"), "Attack result should alter HP or report miss");
    }

    @Test
    public void testMonsterAttackPlayer() {
        CombatSystem combat = new CombatSystem(200L);
        Player player = new Player(new Position(5, 5));
        Monster monster = new Monster(MonsterType.HOBGOBLIN, new Position(5, 6));

        int initialPlayerHp = player.getHp();
        String result = combat.monsterAttack(monster, player);

        assertNotNull(result);
        assertTrue(player.getHp() <= initialPlayerHp);
    }
}
