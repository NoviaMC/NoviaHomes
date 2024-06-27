package de.noviamc.noviahomes.listeners;

import de.noviamc.noviahomes.NoviaHomes;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final NoviaHomes plugin;

    public PlayerQuitListener(NoviaHomes plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.plugin.getHomeService().saveHomePlayer(event.getPlayer().getUniqueId());
    }
}
