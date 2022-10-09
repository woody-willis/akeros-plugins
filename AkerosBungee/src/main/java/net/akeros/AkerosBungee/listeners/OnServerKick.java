package net.akeros.AkerosBungee.listeners;

import net.akeros.AkerosBungee.Main;
import net.md_5.bungee.api.AbstractReconnectHandler;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.event.ServerKickEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class OnServerKick implements Listener {
    @EventHandler
    public void onServerKick(ServerKickEvent ev) {
        ServerInfo kickedFrom = null;

        if (ev.getPlayer().getServer() != null)
        {
            kickedFrom = ev.getPlayer().getServer().getInfo();
        }

        else if (Main.instance.getProxy().getReconnectHandler() != null)
        {
            kickedFrom = Main.instance.getProxy().getReconnectHandler().getServer(ev.getPlayer());
        }

        else
        {
            kickedFrom = AbstractReconnectHandler.getForcedHost(ev.getPlayer().getPendingConnection());
            if (kickedFrom == null)
            {
                kickedFrom = ProxyServer.getInstance().getServerInfo(ev.getPlayer().getPendingConnection().getListener().getDefaultServer());
            }
        }

        ServerInfo kickTo = Main.instance.getProxy().getServerInfo("lobby");

        if (kickedFrom != null && kickedFrom.equals(kickTo)) {
            return;
        }

        ev.setCancelled(true);
        ev.setCancelServer(kickTo);

        ev.getPlayer().sendMessage(new ComponentBuilder("The previous server you were on shut down. You have been sent to the lobby.").color(ChatColor.RED).create());
    }
}
