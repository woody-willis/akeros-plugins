package net.akeros.AkerosDisaster.manager;

import net.akeros.AkerosDisaster.GameMap;
import net.akeros.AkerosDisaster.Main;
import net.akeros.AkerosDisaster.task.GameStartCountdownTask;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class GameManager {

    private final Main plugin;
    public GameState gameState = GameState.LOBBY;

    private final BlockManager blockManager;
    private final PlayerManager playerManager;

    private GameStartCountdownTask gameStartCountdownTask;

    ArrayList<Player> allPlayers = new ArrayList<>();
    long startMillis = -1;
    int minimumPlayers = 1;
    Location spawnLocation;

    public GameManager(Main plugin, GameMap gameMap, String mapName, Player player) {
        this.plugin = plugin;
        this.blockManager = new BlockManager(this);
        this.playerManager = new PlayerManager(this);
        spawnLocation = new Location(gameMap.getWorld(), 1543.5, 10, -166.5, 0, 0);

        onPlayerJoin(player);
    }

    public void setGameState(GameState gameState) {
        if (this.gameState == gameState) return;

        this.gameState = gameState;

        switch (gameState) {
            case LOBBY:
                break;
            case STARTING:
                gameStartCountdownTask = new GameStartCountdownTask(this);
                gameStartCountdownTask.runTaskTimer(plugin, 0, 20);
                break;
            case ACTIVE:
                if (this.gameStartCountdownTask != null) this.gameStartCountdownTask.cancel();
                startMillis = System.currentTimeMillis();
                break;
        }
    }

    public boolean isPlayerInGame(Player player) {
        return allPlayers.contains(player);
    }

    public void cleanup() {

    }

    public BlockManager getBlockManager() {
        return blockManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    // Handle events

    public void onPlayerJoin(Player player) {
        allPlayers.add(player);
        Main.playersInGame.add(player);
        player.setGameMode(GameMode.SPECTATOR);
        player.teleport(spawnLocation);

        if (allPlayers.size() >= minimumPlayers) {
            setGameState(GameState.STARTING);
        }
    }

    public void onPlayerLeave(Player player) {
        allPlayers.remove(player);
        Main.playersInGame.remove(player);
    }
}
