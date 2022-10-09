package net.akeros.AkerosLobby.listeners;

import net.akeros.AkerosLobby.Main;
import net.akeros.AkerosLobby.Utils;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class OnInventoryInteract implements Listener {
    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player player = (Player) e.getWhoClicked();
        if (player.getGameMode() == GameMode.ADVENTURE) {
            e.setCancelled(true);
        }
        if (e.getInventory().getName().equals(Main.gameSelectorMenu.getName())) {
            e.setCancelled(true);
            if (e.getCurrentItem() == null) return;
            switch (e.getCurrentItem().getType()) {
                case FIREBALL:
                    player.closeInventory();
                    Utils.queueGame(player, "disasters");
                    break;
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player player = (Player) e.getWhoClicked();
        if (player.getGameMode() == GameMode.ADVENTURE) {
            e.setCancelled(true);
        }
    }
}
