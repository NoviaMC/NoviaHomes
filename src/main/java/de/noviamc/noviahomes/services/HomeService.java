package de.noviamc.noviahomes.services;

import de.noviamc.noviadeveloperapi.utils.GameLocationSerializer;
import de.noviamc.noviahomes.NoviaHomes;
import de.noviamc.noviahomes.models.Home;
import de.noviamc.noviahomes.models.HomePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.util.*;

public class HomeService {

    private final java.io.File file;

    private final FileConfiguration configuration;

    private final Map<UUID, HomePlayer> homes;

    private final Map<Integer, Long> slotPrice;

    public HomeService(NoviaHomes plugin) {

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
        if(this.homes.containsKey(uuid)) {
            return;
        }

        HomePlayer homePlayer = new HomePlayer(uuid, 0, new ArrayList<>());

        ConfigurationSection section = this.configuration.getConfigurationSection(uuid.toString());
        if(section != null) {
            List<Home> homes = new ArrayList<>();
            ConfigurationSection homeSection = this.configuration.getConfigurationSection(uuid + ".homes");
            if(homeSection != null) {
                for(String key : homeSection.getKeys(false)) {
                    homes.add(new Home(key, new GameLocationSerializer().getLocationFromData(uuid + ".homes." + key)));
                }
            }

            homePlayer = new HomePlayer(uuid, section.getInt("homesBought"), homes);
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
}
