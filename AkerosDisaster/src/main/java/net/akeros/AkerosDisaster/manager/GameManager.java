package net.akeros.AkerosDisaster.manager;

import net.akeros.AkerosDisaster.*;
import net.akeros.AkerosDisaster.task.DisasterStartTask;
import net.akeros.AkerosDisaster.task.GameStartCountdownTask;
import net.akeros.AkerosDisaster.task.WaterWarnTask;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;

public class GameManager {

    private final Main plugin;
    public GameState gameState = GameState.LOBBY;

    private final BlockManager blockManager;
    private final PlayerManager playerManager;
    private final DisasterManager disasterManager;
    private final GameMap gameMap;

    private GameStartCountdownTask gameStartCountdownTask;
    private DisasterStartTask disasterStartTask;
    private WaterWarnTask waterWarnTask;

    ArrayList<Player> allPlayers = new ArrayList<>();
    ArrayList<Player> alivePlayers = new ArrayList<>();
    long startMillis = -1;
    int minimumPlayers = 1;
    int maxPlayers = 8;
    Location spawnLocation;

    Disaster[] validDisasters = {new Disaster(DisasterType.FLOOD, "Flood", "Get as high as you can to avoid the water!")};
    Disaster disaster;

    public GameManager(Main plugin, GameMap gameMap, String mapName, Player player) {
        this.plugin = plugin;
        this.blockManager = new BlockManager(this);
        this.playerManager = new PlayerManager(this);
        this.gameMap = gameMap;
        spawnLocation = new Location(gameMap.getWorld(), 1543.5, 10, -166.5, 0, 0);
        disaster = validDisasters[(int) (Math.random() * validDisasters.length)];
        this.disasterManager = new DisasterManager(this, disaster);

        Main.gamesInQueue.add(this);
        onPlayerJoin(player);
    }

    private ArrayList<Player> invinciblePlayers = new ArrayList<>();

    public void setGameState(GameState gameState) {
        if (this.gameState == gameState) return;

        this.gameState = gameState;

        switch (gameState) {
            case LOBBY:
                break;
            case STARTING:
                gameStartCountdownTask = new GameStartCountdownTask(this);
                gameStartCountdownTask.runTaskTimer(plugin, 0, 20);
                this.alivePlayers = new ArrayList<>(allPlayers);
                break;
            case PREDISASTER:
                if (this.gameStartCountdownTask != null) this.gameStartCountdownTask.cancel();
                Main.gamesInQueue.remove(this);
                startMillis = System.currentTimeMillis();

                for (Player player : allPlayers) {
                    player.setGameMode(GameMode.SURVIVAL);
                    player.teleport(spawnLocation);
                    player.setHealth(20);
                    player.setFoodLevel(20);

                    Utils.sendTitle(player, "§c§l" + disaster.getPrettyName(), disaster.getDescription(), 5, 5, 50);
                }

                disasterStartTask = new DisasterStartTask(this);
                disasterStartTask.runTaskTimer(plugin, 0, 20);
                waterWarnTask = new WaterWarnTask(this);
                waterWarnTask.runTaskTimer(plugin, 0, 20);
                break;
            case ACTIVE:
                if (this.disasterStartTask != null) this.disasterStartTask.cancel();

                disasterManager.startDisaster();

                break;
            case WON:
                invinciblePlayers = new ArrayList<>(alivePlayers);
                disasterManager.stopDisaster();
                waterWarnTask.cancel();

                long timeTaken = System.currentTimeMillis() - startMillis;

                if (allPlayers.size() == 1) {
                    Player winner = allPlayers.get(0);
                    Utils.sendTitle(winner, "§a§lYou won!", "§7You survived for " + Math.round((float) timeTaken / 1000) + " seconds!" , 5, 5, 50);
                } else {
                    for (Player player : invinciblePlayers) {
                        Utils.sendTitle(player, "§a§lYou won!", "§7You survived the disaster!", 5, 5, 50);
                    }
                }

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        playerManager.kickAllPlayers();
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                gameMap.unload();
                            }
                        }.runTaskLater(plugin, 30);
                    }
                }.runTaskLater(plugin, 20 * 10);
                break;
        }
    }

    public boolean isPlayerInGame(Player player) {
        return allPlayers.contains(player);
    }

    public void cleanup() {
        Main.gamesInQueue.remove(this);
        Main.gamesByWorld.remove(gameMap.getWorld().getName());
    }

    public BlockManager getBlockManager() {
        return blockManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public DisasterManager getDisasterManager() {
        return disasterManager;
    }

    public Main getPlugin() {
        return plugin;
    }

    public GameMap getGameMap() {
        return gameMap;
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

        if (allPlayers.size() == maxPlayers) {
            Main.gamesInQueue.remove(this);
        }
    }

    public void onPlayerLeave(Player player) {
        allPlayers.remove(player);
        Main.playersInGame.remove(player);

        if ((gameState == GameState.LOBBY || gameState == GameState.STARTING) && allPlayers.size() < maxPlayers) {
            Main.gamesInQueue.add(this);
        }

        if (allPlayers.size() == 0) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    cleanup();
                    gameMap.unload();
                }
            }.runTaskLater(plugin, 3);
        }
    }

    private ArrayList<Player> playersInWater = new ArrayList<>();

    public void onPlayerMove(Player player) {
        if ((gameState == GameState.PREDISASTER || gameState == GameState.ACTIVE) && !playersInWater.contains(player) && (player.getLocation().getBlock().getType() == Material.WATER || player.getLocation().getBlock().getType() == Material.STATIONARY_WATER)) {
            playersInWater.add(player);
        } else playersInWater.remove(player);
    }

    public void onPlayerDeath(Player player) {
        alivePlayers.remove(player);
        player.setGameMode(GameMode.SPECTATOR);
        player.teleport(spawnLocation);

        for (Player p : allPlayers) {
            p.sendMessage("§c" + player.getName() + " §7has died!");
        }

        if (allPlayers.size() != 1) {
            Utils.sendTitle(player, "§c§lYou died!", "§7You survived for " + Math.round((float) (System.currentTimeMillis() - startMillis) / 1000) + " seconds!", 5, 5, 50);
        }

        if (alivePlayers.size() <= 1) {
            setGameState(GameState.WON);
        }
    }

    public void sendWaterWarning() {
        ArrayList<Player> playersToWarn = new ArrayList<>(playersInWater);
        for (Player player : playersToWarn) {
            if (!invinciblePlayers.contains(player)) {
                ActionBarUtil.sendActionBarMessage(player, "§c§lYou are in the water! Get out!", 1, plugin);
                if (player.getHealth() <= 10) {
                    playersInWater.remove(player);
                    onPlayerDeath(player);
                } else {
                    player.damage(10);
                }
            }
        }
    }
}
