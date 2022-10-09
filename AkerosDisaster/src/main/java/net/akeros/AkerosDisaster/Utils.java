package net.akeros.AkerosDisaster;

import net.akeros.AkerosDisaster.manager.GameManager;
import org.bukkit.entity.Player;

public class Utils {
    public static void clearFullInv(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
    }

    public static GameManager gameOfPlayer(Player player) {
        GameManager game = Main.gamesByWorld.get(player.getWorld().getName());
        if(game != null && game.isPlayerInGame(player)) {
            return game;
        }
        return null;
    }
}
