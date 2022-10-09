package net.akeros.AkerosBungee.commands;

import net.akeros.AkerosBungee.Main;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

public class Queue extends Command {
    public Queue() {
        super("queue", null, "q");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof ProxiedPlayer)) {
            sender.sendMessage(new ComponentBuilder("You must be a player to use this command.").color(ChatColor.RED).create());
            return;
        }
        if (args.length != 1) {
            sender.sendMessage(new ComponentBuilder("Usage: /queue <game>").color(ChatColor.RED).create());
            return;
        }

        ProxiedPlayer player = (ProxiedPlayer) sender;
        String game = args[0];
        switch (game) {
            case "disaster":
                player.connect(Main.instance.getProxy().getServerInfo("di01"));
                break;
        }
    }
}
