package net.akeros.AkerosLobby;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import net.akeros.AkerosLobby.listeners.*;
import net.luckperms.api.LuckPerms;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main extends JavaPlugin implements PluginMessageListener {
    public static Main instance;
    public static LuckPerms luckperms;

    public static Location spawn;

    @Override
    public void onEnable() {
        instance = this;
        spawn = new Location(Bukkit.getWorld("lobby"), -545.5, 102.1, 1363.5, -90, 0);

        // Register Listeners
        Bukkit.getPluginManager().registerEvents(new OnPlayerJoin(), this);
        Bukkit.getPluginManager().registerEvents(new OnPlayerLeave(), this);
        Bukkit.getPluginManager().registerEvents(new OnBlockBreak(), this);
        Bukkit.getPluginManager().registerEvents(new OnBlockPlace(), this);
        Bukkit.getPluginManager().registerEvents(new OnPlayerInteract(), this);
        Bukkit.getPluginManager().registerEvents(new OnInventoryInteract(), this);
        Bukkit.getPluginManager().registerEvents(new OnPlayerHunger(), this);
        Bukkit.getPluginManager().registerEvents(new OnPlayerDamage(), this);
        Bukkit.getPluginManager().registerEvents(new OnPlayerMove(), this);
        Bukkit.getPluginManager().registerEvents(new OnWeatherChange(), this);

        // Register Commands
        getCommand("lobbyqueue").setExecutor(new LobbyQueueCommand());

        this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        this.getServer().getMessenger().registerIncomingPluginChannel(this, "BungeeCord", this);

        RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) {
            luckperms = provider.getProvider();
        }

        gameSelectorMenu = Utils.createGameSelectorMenu();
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

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!channel.equals("BungeeCord")) {
            return;
        }
        ByteArrayDataInput in = ByteStreams.newDataInput(message);
        String subchannel = in.readUTF();
        switch (subchannel) {
            case "PLACEHOLDER":
                break;
        }
    }

    public static Inventory gameSelectorMenu;
}
