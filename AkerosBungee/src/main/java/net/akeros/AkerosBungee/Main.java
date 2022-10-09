package net.akeros.AkerosBungee;

import net.akeros.AkerosBungee.commands.Lobby;
import net.akeros.AkerosBungee.commands.Queue;
import net.akeros.AkerosBungee.commands.UnwhitelistIp;
import net.akeros.AkerosBungee.commands.WhitelistIp;
import net.akeros.AkerosBungee.listeners.OnPluginMessage;
import net.akeros.AkerosBungee.listeners.OnPlayerLogin;
import net.akeros.AkerosBungee.listeners.OnServerKick;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

public class Main extends Plugin {
    public static Main instance;

    @Override
    public void onEnable() {
        instance = this;

        // Register Commands
        ProxyServer.getInstance().getPluginManager().registerCommand(this, new WhitelistIp());
        ProxyServer.getInstance().getPluginManager().registerCommand(this, new UnwhitelistIp());
        ProxyServer.getInstance().getPluginManager().registerCommand(this, new Queue());
        ProxyServer.getInstance().getPluginManager().registerCommand(this, new Lobby());

        // Register Listeners
        getProxy().getPluginManager().registerListener(this, new OnPlayerLogin());
        getProxy().getPluginManager().registerListener(this, new OnPluginMessage());
        getProxy().getPluginManager().registerListener(this, new OnServerKick());

        getProxy().registerChannel("BungeeCord");

        openConnection();
    }

    // db related things
    String host = "localhost";
    String port = "3306";
    String database = "akeros";
    String username = "akerosu";
    String password = "akerospassword";
    public static Connection connection;

    public void openConnection() {
        try {
            if(connection != null && !connection.isClosed()) {
                return;
            }
            // NOTE: If something around this are fails, something is different between my host machine and the machine
            //       this is running on. Getting rid of the `characterEncoding` query parameter may help, but other
            //       solutions are likely.
            connection = DriverManager.getConnection("jdbc:mysql://"
                            + this.host + ":" + this.port + "/" + this.database + "?characterEncoding=latin1&autoReconnect=true",
                    this.username, this.password);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void parsePlayerSendMessage(String message) {
        String[] data = message.split("\\|");
        String playerUuid = data[0];
        String serverName = data[1];
        ProxiedPlayer player = ProxyServer.getInstance().getPlayer(UUID.fromString(playerUuid));
        player.connect(ProxyServer.getInstance().getServerInfo(serverName));
    }

    public static void parseQueueGame(String message) {
        String[] data = message.split("\\|");
        String playerUuid = data[0];
        String gameName = data[1];
        ProxiedPlayer player = ProxyServer.getInstance().getPlayer(UUID.fromString(playerUuid));
        switch (gameName) {
            case "disasters":
                player.connect(ProxyServer.getInstance().getServerInfo("di01"));
                break;
        }
    }
}
