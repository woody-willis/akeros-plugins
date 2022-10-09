package net.akeros.AkerosDisaster;

import net.akeros.AkerosDisaster.manager.GameManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class Main extends JavaPlugin implements Listener, PluginMessageListener {
    public Main instance;
    public static File gameMapsFolder;
    public static ArrayList<Player> playersInGame = new ArrayList<>();
    public static ArrayList<GameManager> games = new ArrayList<>();
    public static ArrayList<GameManager> gamesInQueue = new ArrayList<>();
    public static HashMap<String, GameManager> gamesByWorld = new HashMap<>();

    // We have a GameMap pool to help with stress on the server
//    public static ArrayList<GameMap> gameMapPool = new ArrayList<>();

    @Override
    public void onEnable() {
        instance = this;

        getDataFolder().mkdirs();
        gameMapsFolder = new File(getDataFolder(), "gameMaps");
        if (!gameMapsFolder.exists()) {
            gameMapsFolder.mkdirs();
        }

        getServer().getPluginManager().registerEvents(this, this);

        this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        this.getServer().getMessenger().registerIncomingPluginChannel(this, "BungeeCord", this);

        // If we have lots of players, we need to do this
//        System.out.println("Loading game maps...");
//        for (int i = 0; i < 6; i++) {
//            gameMapPool.add(new LocalGameMap(gameMapsFolder, Maps.randomMap(), true));
//        }
//        System.out.println("Loaded game maps!");
    }

    @Override
    public void onDisable() {
        for (GameManager game : games) {
            game.getGameMap().unload();
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        if (Bukkit.getWorld("disasters") != null) {
            e.setJoinMessage("");

            Utils.clearFullInv(player);
            player.teleport(new Location(Bukkit.getWorld("disasters"), -385.5, 40, 1370.4, 0, 0));

            checkForQueueingGames(player);
        }
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent e) {
        Player player = e.getPlayer();
        e.setQuitMessage("");

        GameManager playerGame = Utils.gameOfPlayer(player);
        if (playerGame != null) {
            playerGame.onPlayerLeave(player);
        }

        playersInGame.remove(player);
    }

    @EventHandler
    public void onPlayerBreakBlock(BlockBreakEvent e) {
        Player player = e.getPlayer();
        if (playersInGame.contains(player)) {
            if (!Objects.requireNonNull(Utils.gameOfPlayer(player)).getBlockManager().canBreak(e.getBlock())) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent e) {
        Player player = e.getPlayer();
        if (playersInGame.contains(player)) {
            Objects.requireNonNull(Utils.gameOfPlayer(player)).onPlayerMove(player);
        }
    }

    @EventHandler
    public void onPlayerDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player) {
            Player player = (Player) e.getEntity();
            if (playersInGame.contains(player)) {
                GameManager playerGame = Utils.gameOfPlayer(player);
                if (player.getHealth() - e.getFinalDamage() <= 0.5 && playerGame != null) {
                    e.setCancelled(true);
                    playerGame.onPlayerDeath(player);
                }
            } else {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerHitByPlayer(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player && e.getDamager() instanceof Player) {
            Player player = (Player) e.getEntity();
            Player damager = (Player) e.getDamager();
            if (playersInGame.contains(player) && playersInGame.contains(damager)) {
                GameManager playerGame = Utils.gameOfPlayer(player);
                GameManager damagerGame = Utils.gameOfPlayer(damager);
                if (playerGame != null && damagerGame != null) {
                    if (playerGame == damagerGame) {
                        e.setDamage(0);
                    } else {
                        e.setCancelled(true);
                    }
                }
            } else {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onWeatherChange(WeatherChangeEvent e) {
        e.setCancelled(true);
    }

    @Override
    public void onPluginMessageReceived(String s, Player player, byte[] bytes) {
        // We might use this in the future!
    }

    public void checkForQueueingGames(Player player) {
        if (gamesInQueue.size() > 0) {
            gamesInQueue.get(0).onPlayerJoin(player);
        } else {
            createQueue(player, Maps.randomMap());
        }
    }

    public void createQueue(Player player, String map) {
        // Create the world
        GameMap gameMap = new LocalGameMap(gameMapsFolder, map, true);
        (new BukkitRunnable() {
            @Override
            public void run() {
                World world = gameMap.getWorld();
                if(!player.isOnline()) {
                    // since we delay 3, we need to make sure they are still online
                    // if they are offline, all we have to do is unload the world
                    // because the game hasn't been created yet.
                    gameMap.unload();
                    return;
                }
                gamesByWorld.put(world.getName(), new GameManager(instance, gameMap, map, player));
            }
        }).runTaskLater(instance, 5); // we need to delay since the player has just joined
    }
}
