package net.akeros.AkerosLobby;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;

public class Utils {
    public static ItemStack createGameSelector() {
        ItemStack gameSelector = new ItemStack(Material.COMPASS);
        ItemMeta gameSelectorMeta = gameSelector.getItemMeta();
        gameSelectorMeta.setDisplayName("§aGame Selector");
        gameSelectorMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        gameSelector.setItemMeta(gameSelectorMeta);
        gameSelector.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        return gameSelector;
    }
    public static Inventory createGameSelectorMenu() {
        Inventory gameSelectorMenu = Main.instance.getServer().createInventory(null, 9, "§aGame Selector");
        ItemStack disasters = new ItemStack(Material.FIREBALL);
        ItemMeta skywarsMeta = disasters.getItemMeta();
        skywarsMeta.setDisplayName("§2Disasters");
        disasters.setItemMeta(skywarsMeta);
        gameSelectorMenu.setItem(4, disasters);
        return gameSelectorMenu;
    }

    private static final ArrayList<String> validGameNames = new ArrayList<>(Arrays.asList("disasters"));
    public static boolean queueGame(Player player, String game) {
        if (validGameNames.contains(game)) {
            ByteArrayDataOutput out = ByteStreams.newDataOutput();
            out.writeUTF("QueueGame");
            out.writeUTF(player.getUniqueId().toString() + "|" + game);
            player.sendPluginMessage(Main.instance, "BungeeCord", out.toByteArray());
            return true;
        }
        return false;
    }
}
