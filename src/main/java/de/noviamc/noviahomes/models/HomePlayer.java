package de.noviamc.noviahomes.models;


import java.util.List;
import java.util.UUID;

public class HomePlayer {

    private final UUID uuid;

    private int boughtHomes;

    private final List<Home> homes;

    public HomePlayer(UUID uuid, int boughtHomes, List<Home> homes) {
        this.uuid = uuid;
        this.boughtHomes = boughtHomes;
        this.homes = homes;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public void setBoughtHomes(int boughtHomes) {
        this.boughtHomes = boughtHomes;
    }

    public int getBoughtHomes() {
        return this.boughtHomes;
    }

    public void addHome(Home home) {
        this.homes.add(home);
    }

    public void deleteHome(String name) {
        this.deleteHome(this.getHome(name));
    }

    public void deleteHome(Home home) {
        this.homes.remove(home);
    }

    public Home getHome(String name) {
        Home finalHome = null;
        for (Home home : this.homes) {
            if (home.getName().equalsIgnoreCase(name)) {
                finalHome = home;
            }
        }
        return finalHome;
    }

    public List<Home> getHomes() {
        return this.homes;
    }
}
