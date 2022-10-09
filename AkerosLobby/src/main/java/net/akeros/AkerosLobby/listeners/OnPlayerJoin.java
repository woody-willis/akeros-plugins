package net.akeros.AkerosLobby.listeners;

import net.akeros.AkerosLobby.Main;
import net.akeros.AkerosLobby.Utils;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class OnPlayerJoin implements Listener {
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        player.setGameMode(GameMode.ADVENTURE);
        player.teleport(Main.spawn);
        givePlayerItems(player);

        player.setHealth(20);
        player.setFoodLevel(20);

        e.setJoinMessage("§a+ " + player.getDisplayName() + " §7joined the server!");
    }

    private static final ItemStack gameSelector = Utils.createGameSelector();

    private static void givePlayerItems(Player player) {
        Inventory inv = player.getInventory();
        inv.clear();
        inv.setItem(4, gameSelector);
    }
}
