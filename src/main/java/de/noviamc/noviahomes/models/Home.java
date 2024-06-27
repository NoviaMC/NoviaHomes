package de.noviamc.noviahomes.models;

import de.noviamc.noviadeveloperapi.model.GameLocation;

public class Home {

    private final String name;

    private GameLocation location;

    public Home(String name, GameLocation location) {
        this.name = name;
        this.location = location;
    }

    public String getName() {
        return this.name;
    }

    public GameLocation getLocation() {
        return this.location;
    }

    public void setLocation(GameLocation location) {
        this.location = location;
    }
}
