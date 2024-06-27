package de.noviamc.noviahomes.listeners;

import de.noviamc.noviahomes.NoviaHomes;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final NoviaHomes plugin;

    public PlayerJoinListener(NoviaHomes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.plugin.getHomeService().loadHomePlayer(event.getPlayer().getUniqueId());
    }
}
