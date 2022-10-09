package net.akeros.AkerosDisaster.manager;

import net.akeros.AkerosDisaster.Main;
import net.akeros.AkerosDisaster.Utils;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class PlayerManager {

    private final GameManager gameManager;

    public PlayerManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public void kickAllPlayers() {
        ArrayList<Player> allPlayersClone = new ArrayList<>(gameManager.allPlayers);
        for (Player player : allPlayersClone) {
            Utils.connectPlayerToLobby(player, gameManager.getPlugin());
        }
    }

    public void givePlayerItems() {
        // We don't need this because players don't have items at the moment
    }

    public void givePlayerItem(Player player) {
        // We don't need this because players don't have items at the moment
    }
}
