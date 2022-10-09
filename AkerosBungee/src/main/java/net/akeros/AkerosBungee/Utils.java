package net.akeros.AkerosBungee;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Utils {
    public static void setIpStatus(String ip, boolean isBad) {
        try {
            PreparedStatement checkDuplicate = Main.connection.prepareStatement("SELECT * FROM ips WHERE ip = ?");
            checkDuplicate.setString(1, ip);
            ResultSet res = checkDuplicate.executeQuery();
            if (!res.next()) {
                PreparedStatement statement = Main.connection.prepareStatement("INSERT INTO ips (ip, bad, lastChecked) VALUES (?, ?, ?)");
                statement.setString(1, ip);
                statement.setBoolean(2, isBad);
                statement.setDate(3, Date.valueOf(java.time.LocalDate.now()));
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void setIpWhitelist(String ip, boolean shouldWhitelist) {
        try {
            PreparedStatement checkDuplicate = Main.connection.prepareStatement("SELECT * FROM ips WHERE ip = ?");
            checkDuplicate.setString(1, ip);
            ResultSet res = checkDuplicate.executeQuery();
            if (!shouldWhitelist) {
                PreparedStatement statement = Main.connection.prepareStatement("DELETE FROM ips WHERE ip = ?");
                statement.setString(1, ip);
                statement.executeUpdate();
                return;
            }
            if (!res.next()) {
                PreparedStatement statement = Main.connection.prepareStatement("INSERT INTO ips (ip, bad, lastChecked, whitelisted) VALUES (?, ?, ?, ?)");
                statement.setString(1, ip);
                statement.setBoolean(2, false);
                statement.setDate(3, Date.valueOf(java.time.LocalDate.now()));
                statement.setBoolean(4, true);
                statement.executeUpdate();
            } else {
                PreparedStatement statement = Main.connection.prepareStatement("UPDATE ips SET bad = ? AND whitelisted = ? WHERE ip = ?");
                statement.setBoolean(1, false);
                statement.setBoolean(2, true);
                statement.setString(3, ip);
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
