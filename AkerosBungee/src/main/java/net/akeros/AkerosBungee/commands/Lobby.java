package net.akeros.AkerosBungee.commands;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

public class Lobby extends Command {
    public Lobby() {
        super("Lobby", null, "l", "spawn", "hub");
    }
    public void execute(CommandSender sender, String[] args) {
        if(!(sender instanceof ProxiedPlayer)) {
            sender.sendMessage(new ComponentBuilder("This command can only be run by a player!").color(ChatColor.RED).create());
            return;
        }
        ProxiedPlayer p = (ProxiedPlayer) sender;
        if(args.length == 0) {
            p.connect(ProxyServer.getInstance().getServerInfo("lobby"));
        } else {
            String lobbyName = args[0];
            String serverName;
            switch(lobbyName) {
                case "":
                case "hub":
                    serverName = "lobby";
                    break;
                default:
                    p.sendMessage(new ComponentBuilder("Unknown lobby '" + lobbyName + "'").color(ChatColor.RED).create());
                    return;
            }
            ServerInfo server = ProxyServer.getInstance().getServerInfo(serverName);
            if(server == null) {
                p.sendMessage(new ComponentBuilder("That server is not available right now!").color(ChatColor.RED).create());
                return;
            }
            p.connect(server);
        }
    }
}
