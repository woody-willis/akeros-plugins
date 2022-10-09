package net.akeros.AkerosBungee.listeners;

import net.akeros.AkerosBungee.Main;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.UUID;

public class OnPluginMessage implements Listener {
    @EventHandler
    public void onPluginMessage(PluginMessageEvent e) {
        if (!e.getTag().equals("BungeeCord")) return;
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(e.getData()));

        try {
            String channel = in.readUTF();
            switch (channel) {
                case "QueueGame":
                    String msg = in.readUTF();
                    Main.parseQueueGame(msg);
                    break;
                case "SendToServer":
                    String[] serverData = in.readUTF().split("\\|");
                    String playerUuid = serverData[0];
                    String serverName = serverData[1];
                    ProxiedPlayer player = ProxyServer.getInstance().getPlayer(UUID.fromString(playerUuid));
                    player.connect(ProxyServer.getInstance().getServerInfo(serverName));
                    break;
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
