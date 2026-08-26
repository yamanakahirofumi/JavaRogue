package com.rogue.engine;

import com.rogue.model.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameEngine {
    public static final int MAP_WIDTH = 80;
    public static final int MAP_HEIGHT = 22;

    private int dungeonDepth;
    private DungeonMap currentMap;
    private Player player;
    private final List<Monster> monsters;
    private final List<Item> items;
    private final DungeonGenerator dungeonGenerator;
    private final FOVSystem fovSystem;
    private final CombatSystem combatSystem;
    private final ItemSystem itemSystem;

    private final List<String> messageLog;
    private boolean gameOver;
    private boolean gameWon;

    public GameEngine() {
        this.dungeonDepth = 1;
        this.monsters = new ArrayList<>();
        this.items = new ArrayList<>();
        this.dungeonGenerator = new DungeonGenerator();
        this.fovSystem = new FOVSystem();
        this.combatSystem = new CombatSystem();
        this.itemSystem = new ItemSystem();
        this.messageLog = new ArrayList<>();
        this.gameOver = false;
        this.gameWon = false;

        initLevel();
    }

    public void initLevel() {
        monsters.clear();
        items.clear();

        currentMap = dungeonGenerator.generateMap(MAP_WIDTH, MAP_HEIGHT, dungeonDepth);

        // Place player in the first room center
        if (player == null) {
            Room startRoom = currentMap.getRooms().get(0);
            player = new Player(startRoom.getCenter());
        } else {
            Room startRoom = currentMap.getRooms().get(0);
            player.setPosition(startRoom.getCenter());
        }

        // Spawn monsters
        Random rand = new Random();
        for (Room room : currentMap.getRooms()) {
            // Random monsters per room
            int monsterCount = rand.nextInt(3);
            for (int i = 0; i < monsterCount; i++) {
                Position monsterPos = room.getRandomPosition(rand);
                if (!monsterPos.equals(player.getPosition())) {
                    MonsterType type = MonsterType.getRandomForDepth(dungeonDepth);
                    monsters.add(new Monster(type, monsterPos));
                }
            }

            // Random items per room
            if (rand.nextDouble() < 0.7) {
                Position itemPos = room.getRandomPosition(rand);
                Item item = generateRandomItem(dungeonDepth, itemPos, rand);
                items.add(item);
            }
        }

        // Spawn Amulet of Yendor if depth >= 26
        if (dungeonDepth >= 26 && !player.hasAmulet()) {
            Room amuletRoom = currentMap.getRooms().get(rand.nextInt(currentMap.getRooms().size()));
            Position amuletPos = amuletRoom.getRandomPosition(rand);
            items.add(new Item(ItemType.AMULET, "Amulet of Yendor", 0, amuletPos));
        }

        fovSystem.updateFOV(currentMap, player.getPosition());
        addMessage(String.format("Welcome to level %d of the Dungeons of Doom.", dungeonDepth));
    }

    private Item generateRandomItem(int depth, Position pos, Random rand) {
        double roll = rand.nextDouble();
        if (roll < 0.35) {
            int amount = 10 + rand.nextInt(30 + depth * 10);
            return new Item(ItemType.GOLD, "Gold", amount, pos);
        } else if (roll < 0.55) {
            String[] potions = {"Potion of Healing", "Potion of Extra Healing", "Potion of Strength"};
            String name = potions[rand.nextInt(potions.length)];
            return new Item(ItemType.POTION, name, 0, pos);
        } else if (roll < 0.70) {
            String[] weapons = {"Short Sword", "Longsword", "Mace", "Dagger"};
            String name = weapons[rand.nextInt(weapons.length)];
            int bonus = rand.nextInt(3);
            return new Item(ItemType.WEAPON, name, bonus, pos);
        } else if (roll < 0.85) {
            String[] armors = {"Leather Armor", "Ring Mail", "Chain Mail", "Plate Mail"};
            String name = armors[rand.nextInt(armors.length)];
            int acBonus = 2 + rand.nextInt(4);
            return new Item(ItemType.ARMOR, name, acBonus, pos);
        } else {
            return new Item(ItemType.FOOD, "Ration of food", 0, pos);
        }
    }

    public void movePlayer(int dx, int dy) {
        if (gameOver || gameWon) return;

        Position target = player.getPosition().translate(dx, dy);

        if (!currentMap.isInBounds(target)) return;

        // Check monster attack
        Monster targetMonster = getMonsterAt(target);
        if (targetMonster != null) {
            String result = combatSystem.playerAttack(player, targetMonster);
            addMessage(result);
            if (targetMonster.isDead()) {
                monsters.remove(targetMonster);
            }
            endTurn();
            return;
        }

        // Check tile walkability
        Tile targetTile = currentMap.getTile(target);
        if (targetTile.isWalkable()) {
            player.setPosition(target);

            // Auto-pickup gold / check items
            Item item = getItemAt(target);
            if (item != null && item.getType() == ItemType.GOLD) {
                addMessage(itemSystem.pickupItem(player, item));
                items.remove(item);
            }

            endTurn();
        }
    }

    public void waitTurn() {
        if (gameOver || gameWon) return;
        addMessage("You wait a turn.");
        endTurn();
    }

    public void pickupItem() {
        if (gameOver || gameWon) return;

        Item item = getItemAt(player.getPosition());
        if (item != null) {
            addMessage(itemSystem.pickupItem(player, item));
            items.remove(item);
            endTurn();
        } else {
            addMessage("There is nothing here to pick up.");
        }
    }

    public void useItem(int inventoryIndex) {
        if (gameOver || gameWon) return;

        String msg = itemSystem.useItem(player, inventoryIndex);
        addMessage(msg);
        endTurn();
    }

    public void dropItem(int inventoryIndex) {
        if (gameOver || gameWon) return;

        String msg = itemSystem.dropItem(player, inventoryIndex);
        addMessage(msg);
        endTurn();
    }

    public void descendStairs() {
        if (gameOver || gameWon) return;

        Position stairsPos = currentMap.getStairsDownPos();
        if (stairsPos != null && stairsPos.equals(player.getPosition())) {
            dungeonDepth++;
            initLevel();
            addMessage("You descend deeper into the dungeon.");
        } else {
            addMessage("There are no stairs leading down here.");
        }
    }

    private void endTurn() {
        player.decreaseHunger();
        if (player.getHunger() <= 0) {
            player.setHp(player.getHp() - 1);
            if (player.getHp() <= 0) {
                addMessage("You starved to death! GAME OVER.");
                gameOver = true;
                return;
            }
        }

        // Update FOV
        fovSystem.updateFOV(currentMap, player.getPosition());

        // Update monster turns
        for (Monster monster : monsters) {
            if (monster.isDead()) continue;

            // Wake up if visible
            if (currentMap.getTile(monster.getPosition()).isVisible()) {
                monster.setAwake(true);
            }

            if (monster.isAwake()) {
                Position mPos = monster.getPosition();
                Position pPos = player.getPosition();

                if (mPos.isAdjacentTo(pPos)) {
                    // Attack player
                    String result = combatSystem.monsterAttack(monster, player);
                    addMessage(result);
                    if (player.getHp() <= 0) {
                        addMessage("You died! GAME OVER.");
                        gameOver = true;
                        break;
                    }
                } else {
                    // Move towards player
                    int stepX = Integer.compare(pPos.x(), mPos.x());
                    int stepY = Integer.compare(pPos.y(), mPos.y());
                    Position nextPos = mPos.translate(stepX, stepY);

                    if (currentMap.isInBounds(nextPos) &&
                        currentMap.getTile(nextPos).isWalkable() &&
                        getMonsterAt(nextPos) == null &&
                        !nextPos.equals(pPos)) {
                        monster.setPosition(nextPos);
                    }
                }
            }
        }
    }

    public Monster getMonsterAt(Position pos) {
        for (Monster m : monsters) {
            if (m.getPosition().equals(pos) && !m.isDead()) {
                return m;
            }
        }
        return null;
    }

    public Item getItemAt(Position pos) {
        for (Item item : items) {
            if (pos.equals(item.getPosition())) {
                return item;
            }
        }
        return null;
    }

    public void addMessage(String msg) {
        messageLog.add(msg);
        if (messageLog.size() > 50) {
            messageLog.remove(0);
        }
    }

    public String getLastMessage() {
        if (messageLog.isEmpty()) return "";
        return messageLog.get(messageLog.size() - 1);
    }

    public DungeonMap getCurrentMap() { return currentMap; }
    public Player getPlayer() { return player; }
    public List<Monster> getMonsters() { return monsters; }
    public List<Item> getItems() { return items; }
    public int getDungeonDepth() { return dungeonDepth; }
    public List<String> getMessageLog() { return messageLog; }
    public boolean isGameOver() { return gameOver; }
    public boolean isGameWon() { return gameWon; }
}
