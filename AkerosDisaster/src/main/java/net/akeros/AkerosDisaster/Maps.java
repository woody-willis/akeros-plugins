package net.akeros.AkerosDisaster;

public class Maps {
    public static String randomMap() {
        String[] maps = {"supermarket", "skyscraper"};
        return maps[(int) (Math.random() * maps.length)];
    }
}
