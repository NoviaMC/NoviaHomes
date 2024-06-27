package de.noviamc.noviahomes.services;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import de.noviamc.noviadeveloperapi.json.Json;
import de.noviamc.noviadeveloperapi.utils.GameLocationSerializer;
import de.noviamc.noviahomes.NoviaHomes;
import de.noviamc.noviahomes.file.File;
import de.noviamc.noviahomes.models.Home;
import de.noviamc.noviahomes.models.HomePlayer;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class HomeService {

    private final NoviaHomes plugin;

    private final Map<UUID, HomePlayer> homes;

    private final Map<Integer, Long> slotPrice;

    public HomeService(NoviaHomes plugin) {
        this.plugin = plugin;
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
        if (this.homes.containsKey(uuid)) {
            return;
        }
        File.Home[] jsonHomes = new Json().fromJson(this.plugin.getHomeFile(), File.Home[].class);
        if (jsonHomes != null) {
            for(File.Home homeFile : jsonHomes) {
                if (homeFile.uuid == uuid) {
                    List<Home> homes = new ArrayList<>();
                    for (Map.Entry<String, String> map : homeFile.homes.entrySet()) {
                        homes.add(new Home(map.getKey(), new GameLocationSerializer().getLocationFromData(map.getValue())));
                    }
                    this.homes.put(uuid, new HomePlayer(uuid, homeFile.boughtHomes, homes));
                    break;
                }
            }
        }
    }

    public void saveHomePlayer(UUID uuid) {
        HomePlayer homePlayer = this.getHomePlayer(uuid);
        Map<String, String> map = new HashMap<>();
        for (Home home : homePlayer.getHomes()) {
            map.put(home.getName(), new GameLocationSerializer().getDataFromLocation(home.getLocation()));
        }

        File.Home homeFile = new File.Home(uuid, homePlayer.getBoughtHomes(), map);
        List<File.Home> list = new ArrayList<>(Arrays.stream(new Json().fromJson(this.plugin.getHomeFile(), File.Home[].class)).toList());
        list.add(homeFile);
        new Json().toJson(this.plugin.getHomeFile(), list);
    }

    public HomePlayer getHomePlayer(UUID uuid) {
        this.loadHomePlayer(uuid);

        HomePlayer homePlayer;
        if (!this.homes.containsKey(uuid)) {
            homePlayer = new HomePlayer(uuid, 0, new ArrayList<>());
            this.homes.put(uuid, homePlayer);
            return homePlayer;
        } else {
            homePlayer = this.homes.get(uuid);
        }
        return homePlayer;
    }

    public long getPriceForLeve(int level) {
        return this.slotPrice.getOrDefault(level, 0L);
    }
}
