package de.noviamc.noviahomes.services;

import de.noviamc.noviadeveloperapi.model.GameLocation;
import de.noviamc.noviadeveloperapi.utils.GameLocationSerializer;
import de.noviamc.noviahomes.NoviaHomes;
import de.noviamc.noviahomes.models.Home;
import de.noviamc.noviahomes.models.HomePlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class HomeService {

    private final NoviaHomes plugin;

    private final java.io.File file;

    private final FileConfiguration configuration;

    private final Map<UUID, HomePlayer> homes;

    private final Map<Integer, Long> slotPrice;

    public HomeService(NoviaHomes plugin) {
        this.plugin = plugin;

        this.file = new java.io.File("/home/storage/" + plugin.getServer().getPort() + "/homes", "homes.yml");
        if(this.file.exists()) {
            boolean ignored = this.file.mkdirs();
        }
        if(this.file.exists()) {
            try {
                boolean ignored = this.file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        this.configuration = YamlConfiguration.loadConfiguration(this.file);
        this.homes = Collections.synchronizedMap(new HashMap<>());
        this.slotPrice = new HashMap<>();
        this.loadSlotPrices();
    }

    private void loadSlotPrices() {
        this.slotPrice.put(1, 50000L);
        this.slotPrice.put(2, 100000L);
        this.slotPrice.put(3, 200000L);
        this.slotPrice.put(4, 300000L);
        this.slotPrice.put(5, 400000L);
        this.slotPrice.put(6, 500000L);
        this.slotPrice.put(7, 750000L);
        this.slotPrice.put(8, 1000000L);
        this.slotPrice.put(9, 1250000L);
        this.slotPrice.put(10, 1500000L);
    }

    public void loadHomePlayer(UUID uuid) {
        List<Home> oldHomes = this.getOldHomes(uuid);
        if(this.homes.containsKey(uuid) && oldHomes.isEmpty()) {
            return;
        }

        HomePlayer homePlayer = new HomePlayer(uuid, 0, new ArrayList<>());

        ConfigurationSection section = this.configuration.getConfigurationSection(uuid.toString());
        if(section != null) {
            List<Home> homes = new ArrayList<>();
            ConfigurationSection homeSection = this.configuration.getConfigurationSection(uuid + ".homes");
            if(homeSection != null) {
                for(String key : homeSection.getKeys(false)) {
                    homes.add(new Home(key, new GameLocationSerializer().getLocationFromData(homeSection.getString(key))));
                }
            }

            homePlayer = new HomePlayer(uuid, section.getInt("homesBought"), homes);
        }
        if(!oldHomes.isEmpty()) {
            for(Home home : oldHomes) {
                homePlayer.addHome(home);
            }
        }
        int oldHomesBought = this.getOldHomesBought(uuid);
        if(oldHomesBought != -1) {
            homePlayer.setBoughtHomes(oldHomesBought);
        }
        this.homes.put(uuid, homePlayer);
    }

    public void saveHomePlayer(UUID uuid) {
        HomePlayer homePlayer = this.getHomePlayer(uuid);
        this.configuration.set(uuid + ".homesBought", homePlayer.getBoughtHomes());
        this.configuration.set(uuid + ".homes", null);
        for(Home home : homePlayer.getHomes()) {
            this.configuration.set(uuid + ".homes." + home.getName(), new GameLocationSerializer().getDataFromLocation(home.getLocation()));
        }

        this.saveConfiguration();
    }

    private void saveConfiguration() {
        try {
            this.configuration.save(this.file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public HomePlayer getHomePlayer(UUID uuid) {
        this.loadHomePlayer(uuid);

        return this.homes.get(uuid);
    }

    public long getPriceForLeve(int level) {
        return this.slotPrice.getOrDefault(level, 0L);
    }

    private List<Home> getOldHomes(UUID uuid) {
        File oldFile = new File("/home/storage/NoviaHomes", "data_" + this.plugin.getServer().getPort() + ".yml");
        FileConfiguration fileConfiguration = YamlConfiguration.loadConfiguration(oldFile);

        ConfigurationSection section = fileConfiguration.getConfigurationSection(uuid.toString());
        if(section == null) {
            return new ArrayList<>();
        }
        List<Home> homes = new ArrayList<>();
        ConfigurationSection homeSection = fileConfiguration.getConfigurationSection(uuid + ".homes.server-" + this.plugin.getServer().getPort());
        if(homeSection != null) {
            for(String key : homeSection.getKeys(false)) {
                String[] parts = homeSection.getString(uuid + ".homes.server-" + this.plugin.getServer().getPort() + "." + key).split(":");
                homes.add(new Home(key, new GameLocation(new Location(Bukkit.getWorld(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]), Float.parseFloat(parts[4]), Float.parseFloat(parts[5])))));
            }
        }

        fileConfiguration.set(uuid + ".homes", null);
        try {
            fileConfiguration.save(oldFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return homes;
    }

    private int getOldHomesBought(UUID uuid) {
        File oldFile = new File("/home/storage/NoviaHomes", "data_" + this.plugin.getServer().getPort() + ".yml");
        FileConfiguration fileConfiguration = YamlConfiguration.loadConfiguration(oldFile);

        ConfigurationSection section = fileConfiguration.getConfigurationSection(uuid.toString());
        if(section != null) {
            fileConfiguration.set(uuid.toString(), null);
            try {
                fileConfiguration.save(oldFile);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return section.getInt("homesBought-" + this.plugin.getServer().getPort());
        }
        return -1;
    }
}
