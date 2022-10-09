package net.akeros.AkerosLobby.listeners;

import net.akeros.AkerosLobby.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class OnPlayerMove implements Listener {
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent e) {
        if (e.getTo().getY() < 32) {
            e.getPlayer().teleport(Main.spawn);
        }
    }
}
