package net.akeros.AkerosBungee.listeners;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.akeros.AkerosBungee.Main;
import net.akeros.AkerosBungee.Utils;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PlayerLoginEvent implements Listener {
    @EventHandler
    public void onPlayerLogin(LoginEvent e) {
        String ip = e.getConnection().getAddress().getAddress().getHostAddress();
        if (isBadIp(ip)) {
            disconnectBadIp(e.getConnection(), ip);
            return;
        }

        try {
            PreparedStatement checkDuplicate = Main.connection.prepareStatement("SELECT * FROM ips WHERE ip = ?");
            checkDuplicate.setString(1, ip);
            ResultSet res = checkDuplicate.executeQuery();
            if (res.next()) {
                return;
            }
        } catch (SQLException exception) {
            exception.printStackTrace();
        }

        try {
            URL url = new URL("http://ip-api.com/json/"+ip+"?fields=status,message,proxy,hosting,query");
            HttpURLConnection http = (HttpURLConnection) url.openConnection();
            BufferedReader in = new BufferedReader(new InputStreamReader(http.getInputStream()));
            String inputLine;
            StringBuffer content = new StringBuffer();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();
            http.disconnect();
            JsonParser parser = new JsonParser();
            JsonElement json = parser.parse(content.toString());

            if (json.getAsJsonObject().get("status").getAsString().equals("success")) {
                boolean badIp = json.getAsJsonObject().get("hosting").getAsBoolean() || json.getAsJsonObject().get("proxy").getAsBoolean();
                if (badIp) {
                    Utils.setIpStatus(ip, true);
                    disconnectBadIp(e.getConnection(), ip);
                } else {
                    Utils.setIpStatus(ip, false);
                }
            } else {
                System.out.println(e.getConnection().getName() + " " + json.getAsJsonObject().get("message").getAsString());
            }
        } catch (IOException exception) {
            // We'll get 'em next time
        }
    }

    private void disconnectBadIp(PendingConnection con, String ip) {
        con.disconnect(new ComponentBuilder("Your IP ").color(ChatColor.RED)
                .append("("+ip+")").bold(true)
                .append(" appears to be related to known bad IPs\nso you have been blocked from joining the server.\n\n").bold(false)
                .append("If you are using a VPN/proxy, disable it to play.").bold(true).color(ChatColor.WHITE)
                .append("\n\nIf you are not using a VPN and are still being blocked,\nplease join the Discord and report it by making a ticket in #support.").bold(false).color(ChatColor.GOLD)
                .append("\nTo join the discord, go to ").color(ChatColor.WHITE)
                .append("https://akeros.net/discord").color(ChatColor.AQUA).underlined(true)
                .create());
    }

    private boolean isBadIp(String ip) {
        try {
            PreparedStatement statement = Main.connection.prepareStatement("SELECT * FROM ips WHERE ip = ?");
            statement.setString(1, ip);
            ResultSet res = statement.executeQuery();
            if (!res.next()) {
                return false;
            }
            return res.getBoolean("bad");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
