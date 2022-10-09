package net.akeros.AkerosDisaster.task;

import net.akeros.AkerosDisaster.manager.GameManager;
import net.akeros.AkerosDisaster.manager.GameState;
import org.bukkit.scheduler.BukkitRunnable;

public class DisasterStartTask extends BukkitRunnable {

    private GameManager gameManager;

    public DisasterStartTask(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    private int timeLeftToRun = 10;

    @Override
    public void run() {
        timeLeftToRun--;
        if (timeLeftToRun <= 0) {
            cancel();
            gameManager.setGameState(GameState.ACTIVE);
            return;
        }
    }
}
