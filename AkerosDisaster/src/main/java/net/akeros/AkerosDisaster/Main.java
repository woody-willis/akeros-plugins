package net.akeros.AkerosDisaster;

import net.akeros.AkerosDisaster.manager.GameManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class Main extends JavaPlugin implements Listener {
    public Main instance;
    public static File gameMapsFolder;
    public static ArrayList<Player> playersInGame = new ArrayList<>();
    public static ArrayList<GameManager> games = new ArrayList<>();
    public static ArrayList<GameManager> gamesInQueue = new ArrayList<>();
    public static HashMap<String, GameManager> gamesByWorld = new HashMap<>();

    @Override
    public void onEnable() {
        instance = this;

        getDataFolder().mkdirs();
        gameMapsFolder = new File(getDataFolder(), "gameMaps");
        if (!gameMapsFolder.exists()) {
            gameMapsFolder.mkdirs();
        }

        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        if (player.getWorld().getName().equals("disasters")) {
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
        }).runTaskLater(instance, 3); // we need to delay since the player has just joined
    }
}
