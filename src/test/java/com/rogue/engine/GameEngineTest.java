package com.rogue.engine;

import com.rogue.model.Position;
import com.rogue.model.TileType;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameEngineTest {

    @Test
    public void testGameEngineInitialization() {
        GameEngine engine = new GameEngine();

        assertNotNull(engine.getCurrentMap());
        assertNotNull(engine.getPlayer());
        assertEquals(1, engine.getDungeonDepth());
        assertFalse(engine.isGameOver());
        assertFalse(engine.isGameWon());
    }

    @Test
    public void testStairsTraversal() {
        GameEngine engine = new GameEngine();
        Position stairsPos = engine.getCurrentMap().getStairsDownPos();

        // Move player directly onto stairs
        engine.getPlayer().setPosition(stairsPos);
        engine.descendStairs();

        assertEquals(2, engine.getDungeonDepth(), "Dungeon depth should increase upon descending stairs");
    }

    @Test
    public void testPlayerWaitTurn() {
        GameEngine engine = new GameEngine();
        int initialHunger = engine.getPlayer().getHunger();

        engine.waitTurn();

        assertTrue(engine.getPlayer().getHunger() < initialHunger, "Hunger should decrease each turn");
    }
}
