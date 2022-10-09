package net.akeros.AkerosDisaster.manager;

import org.bukkit.entity.Player;

public class PlayerManager {

    private GameManager gameManager;

    public PlayerManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public void givePlayerItems() {
        // We don't need this because players don't have items at the moment
    }

    public void givePlayerItem(Player player) {
        // We don't need this because players don't have items at the moment
    }
}
