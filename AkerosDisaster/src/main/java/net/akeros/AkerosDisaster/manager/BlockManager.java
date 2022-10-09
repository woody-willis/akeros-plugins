package net.akeros.AkerosDisaster.manager;

import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.HashSet;
import java.util.Set;

public class BlockManager {

    private GameManager gameManager;

    public BlockManager(GameManager gameManager) {
        this.gameManager = gameManager;

        // read from config file
        // (no blocks should be able to be broken)
        // this is just for other games to use

        // allowedToBreak.add(Material.GOLD_BLOCK);
    }

    private Set<Material> allowedToBreak = new HashSet<>();

    public boolean canBreak(Block block) {
        return allowedToBreak.contains(block.getType());
    }
}
