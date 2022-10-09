package net.akeros.AkerosDisaster.task;

import net.akeros.AkerosDisaster.manager.GameManager;
import org.bukkit.scheduler.BukkitRunnable;

public class WaterWarnTask extends BukkitRunnable {

    private final GameManager gameManager;

    public WaterWarnTask(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public void run() {
        gameManager.sendWaterWarning();
    }
}
