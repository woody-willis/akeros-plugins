package net.akeros.AkerosDisaster.manager;

import net.akeros.AkerosDisaster.task.WaterLevelIncreaseTask;
import org.bukkit.scheduler.BukkitRunnable;

public class DisasterManager {
    private GameManager gameManager;
    private Disaster disaster;

    private BukkitRunnable disasterTask;

    public DisasterManager(GameManager gameManager, Disaster disaster) {
        this.gameManager = gameManager;
        this.disaster = disaster;
    }

    public void startDisaster() {
        switch (disaster.getType()) {
            case FLOOD:
                gameManager.getGameMap().getWorld().setStorm(true);
                disasterTask = new WaterLevelIncreaseTask(gameManager);
                disasterTask.runTaskTimer(gameManager.getPlugin(), 0, 20 * 10);
                break;
            case ACID_RAIN:
                gameManager.getGameMap().getWorld().setStorm(true);
                break;
        }
    }

    public void stopDisaster() {
        disasterTask.cancel();
    }
}
