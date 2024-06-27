package de.noviamc.noviahomes;

import de.noviamc.noviadeveloperapi.NoviaDeveloperAPI;
import de.noviamc.noviahomes.commands.DeleteHomeCommand;
import de.noviamc.noviahomes.commands.HomeCommand;
import de.noviamc.noviahomes.commands.HomesCommand;
import de.noviamc.noviahomes.commands.SetHomeCommand;
import de.noviamc.noviahomes.listeners.PlayerJoinListener;
import de.noviamc.noviahomes.listeners.PlayerQuitListener;
import de.noviamc.noviahomes.services.HomeService;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public final class NoviaHomes extends JavaPlugin {

    private final File homeFile = new File("homes.json");

    private HomeService homeService;

    @Override
    public void onEnable() {
        try {
            this.createFiles();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        this.homeService = new HomeService(this);

        this.init();
    }

    private void init() {
        this.getCommand("deletehome").setExecutor(new DeleteHomeCommand(this));
        this.getCommand("home").setExecutor(new HomeCommand(this));
        this.getCommand("homes").setExecutor(new HomesCommand(this));
        this.getCommand("sethome").setExecutor(new SetHomeCommand(this));

        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
    }

    private void createFiles() throws IOException {
        File homeEndFile = new File(this.getDeveloperAPI().getDataFolder(), this.homeFile.getPath());
        if (!homeEndFile.exists()) {
            boolean ignored = homeEndFile.createNewFile();
        }
    }

    @Override
    public void onDisable() {

    }

    public HomeService getHomeService() {
        return homeService;
    }

    public File getHomeFile() {
        return homeFile;
    }

    public NoviaDeveloperAPI getDeveloperAPI() {
        return NoviaDeveloperAPI.getInstance();
    }
}
