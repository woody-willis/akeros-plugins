package net.akeros.AkerosBungee.commands;

import net.akeros.AkerosBungee.Utils;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.plugin.Command;

public class WhitelistIp extends Command {
    public WhitelistIp() {
        super("WhitelistIp", "akeros.admin");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length != 1) {
            sender.sendMessage(new ComponentBuilder("Usage: /whitelistip <ip>").color(ChatColor.RED).create());
            return;
        }

        if (args[0].matches("^((25[0-5]|(2[0-4]|1\\d|[1-9]|)\\d)\\.?\\b){4}$")) {
            Utils.setIpWhitelist(args[0], true);
            sender.sendMessage(new ComponentBuilder("Successfully whitelisted ip "+args[0]).color(ChatColor.GREEN).create());
        } else {
            sender.sendMessage(new ComponentBuilder("Hmmm... "+args[0]+" doesn't seem to be an ip.").color(ChatColor.RED).create());
        }
    }
}
