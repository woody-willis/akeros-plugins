package net.akeros.AkerosBungee.listeners;

import net.akeros.AkerosBungee.Main;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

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
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
