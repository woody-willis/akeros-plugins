package net.akeros.AkerosLobby;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LobbyQueueCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return false;
        Player player = (Player) sender;
        if (args.length == 0) {
            player.sendMessage("§cUsage: /queue <game>");
            return false;
        }
        String game = args[0];
        boolean res = Utils.queueGame(player, game);
        if (!res) {
            player.sendMessage("§cGame not found: " + game);
        } else {
            player.sendMessage("§aSending you to the server...");
        }
        return true;
    }
}
