package net.akeros.AkerosDisaster;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import net.akeros.AkerosDisaster.manager.GameManager;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.PacketPlayOutTitle;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class Utils {
    public static void clearFullInv(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
    }

    public static GameManager gameOfPlayer(Player player) {
        GameManager game = Main.gamesByWorld.get(player.getWorld().getName());
        if(game != null && game.isPlayerInGame(player)) {
            return game;
        }
        return null;
    }

    public static void sendTitle(Player player, String titleText, String subtitleText, int fadeIn, int fadeOut, int duration) {
        IChatBaseComponent chatTitle = IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + titleText + "\"}");
        IChatBaseComponent chatSubtitle = IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + subtitleText + "\"}");

        PacketPlayOutTitle title = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.TITLE, chatTitle);
        PacketPlayOutTitle subtitle = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.SUBTITLE, chatSubtitle);
        PacketPlayOutTitle length = new PacketPlayOutTitle(fadeIn, duration, fadeOut);

        // For some reason if we don't send this length packet then the first time we try to send a title to a player
        // after they have disconnected the title does not show up.
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(length);

        // send the actual title
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(title);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(subtitle);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(length);
    }

    public static void connectPlayerToLobby(Player player, Main plugin) {
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("SendToServer");
        out.writeUTF(player.getUniqueId().toString() + "|lobby");
        player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
    }
}
