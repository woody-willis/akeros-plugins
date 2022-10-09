package net.akeros.AkerosDisaster.manager;

public class Disaster {
    DisasterType type;
    String prettyName;
    String description;

    public Disaster(DisasterType type, String prettyName, String description) {
        this.type = type;
        this.prettyName = prettyName;
        this.description = description;
    }

    public DisasterType getType() {
        return type;
    }

    public String getPrettyName() {
        return prettyName;
    }

    public String getDescription() {
        return description;
    }
}
