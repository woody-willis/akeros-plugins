package net.akeros.AkerosDisaster;

import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LocalGameMap implements GameMap {
    private final File sourceWorldFolder;
    private File activeWorldFolder;

    private World bukkitWorld;

    public LocalGameMap(File worldFolder, String worldName, boolean loadOnInit) {
        this.sourceWorldFolder = new File(
                worldFolder,
                worldName
        );

        if (loadOnInit) {
            load();
        }
    }

    // Utility

    @Override
    public boolean load() {
        if (isLoaded()) return true;
        long startMillis = System.currentTimeMillis();

        this.activeWorldFolder = new File(
                Bukkit.getWorldContainer().getParentFile(),
                sourceWorldFolder.getName() + "_active_" + System.currentTimeMillis()
        );

        try {
            copyDirectory(sourceWorldFolder.getAbsolutePath(), activeWorldFolder.getAbsolutePath());
        } catch (Exception e) {
            Bukkit.getLogger().severe("Failed to load GameMap from source folder " + sourceWorldFolder.getAbsolutePath());
            e.printStackTrace();
            return false;
        }

        this.bukkitWorld = Bukkit.createWorld(
                new WorldCreator(activeWorldFolder.getName())
        );

        if (bukkitWorld != null) this.bukkitWorld.setKeepSpawnInMemory(false);
        if (bukkitWorld != null) this.bukkitWorld.setAutoSave(false);
        if (bukkitWorld != null) this.bukkitWorld.setDifficulty(Difficulty.PEACEFUL);
        System.out.println("Loaded GameMap " + sourceWorldFolder.getName() + " in " + (System.currentTimeMillis() - startMillis) + "ms");
        return isLoaded();
    }

    private static void copyDirectory(String sourceDirectoryLocation, String destinationDirectoryLocation)
            throws IOException {
        Files.walk(Paths.get(sourceDirectoryLocation))
                .forEach(source -> {
                    Path destination = Paths.get(destinationDirectoryLocation, source.toString()
                            .substring(sourceDirectoryLocation.length()));
                    try {
                        Files.copy(source, destination);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
    }

    @Override
    public void unload() {
        long startMillis = System.currentTimeMillis();
        if (bukkitWorld != null) Bukkit.unloadWorld(bukkitWorld, false);
        if (activeWorldFolder != null) deleteFile(activeWorldFolder);

        bukkitWorld = null;
        activeWorldFolder = null;
        System.out.println("Unloaded GameMap " + sourceWorldFolder.getName() + " in " + (System.currentTimeMillis() - startMillis) + "ms");
    }

    @Override
    public boolean restoreFromSource() {
        unload();
        return load();
    }

    // Accessors

    @Override
    public boolean isLoaded() {
        return getWorld() != null;
    }

    @Override
    public World getWorld() {
        return bukkitWorld;
    }

    private static void deleteFile(File file) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files == null) return;
            for (File f : files) {
                deleteFile(f);
            }
        }

        file.delete();
    }
}
