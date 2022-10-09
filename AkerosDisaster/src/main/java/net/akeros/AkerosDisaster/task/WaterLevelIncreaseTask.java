package net.akeros.AkerosDisaster.task;

import net.akeros.AkerosDisaster.manager.GameManager;
import net.akeros.AkerosDisaster.manager.GameState;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.scheduler.BukkitRunnable;

public class WaterLevelIncreaseTask extends BukkitRunnable {

    private final GameManager gameManager;

    public WaterLevelIncreaseTask(GameManager gameManager) {
        this.gameManager = gameManager;
    }
    int minx = 1458;
    int miny = 5;
    int minz = -249;

    int maxx = 1632;
    int maxy = 5;
    int maxz = -85;

    int maxWaterY = 64;

    @Override
    public void run() {
        if (maxy < maxWaterY) {
            for (int x = minx; x <= maxx; x++) {
                for (int y = miny; y <= maxy; y++) {
                    for (int z = minz; z <= maxz; z++) {
                        Location loc = new Location(gameManager.getGameMap().getWorld(), x, y, z);
                        if (loc.getBlock().getType() == Material.AIR) {
                            loc.getBlock().setType(Material.STATIONARY_WATER);
                        }
                    }
                }
            }
            maxy++;
        } else {
            cancel();
            gameManager.setGameState(GameState.WON);
        }
    }
}
