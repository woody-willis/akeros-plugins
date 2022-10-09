package net.akeros.AkerosDisaster.task;

import net.akeros.AkerosDisaster.manager.GameManager;
import net.akeros.AkerosDisaster.manager.GameState;
import org.bukkit.scheduler.BukkitRunnable;

public class GameStartCountdownTask extends BukkitRunnable {

    private GameManager gameManager;

    public GameStartCountdownTask(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    private int timeLeft = 30;

    @Override
    public void run() {
        timeLeft--;
        if (timeLeft <= 0) {
            cancel();
            gameManager.setGameState(GameState.PREDISASTER);
            return;
        }
    }
}
