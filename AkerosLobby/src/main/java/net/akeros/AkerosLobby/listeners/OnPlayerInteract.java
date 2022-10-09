package net.akeros.AkerosLobby.listeners;

import net.akeros.AkerosLobby.Main;
import net.akeros.AkerosLobby.Utils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;

public class OnPlayerInteract implements Listener {
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent e) {
        Player player = e.getPlayer();
        if (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (e.getItem() != null) {
                if (e.getItem().getType() == Material.COMPASS) {
                    openGameSelector(player);
                }
            }
        }
    }

    private static void openGameSelector(Player player) {
        player.openInventory(Main.gameSelectorMenu);
    }
}
