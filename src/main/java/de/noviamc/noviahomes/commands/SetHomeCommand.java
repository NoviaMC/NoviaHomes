package de.noviamc.noviahomes.commands;

import de.noviamc.noviadeveloperapi.model.GameLocation;
import de.noviamc.noviahomes.NoviaHomes;
import de.noviamc.noviahomes.models.Home;
import de.noviamc.noviahomes.models.HomePlayer;
import de.noviamc.noviahomes.utils.PermissionUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SetHomeCommand implements CommandExecutor {

    private final NoviaHomes plugin;

    public SetHomeCommand(NoviaHomes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if(!(sender instanceof Player player)) return true;

        if(!player.hasPermission("noviamc.command.sethome")) {
            player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
            return true;
        }

        if(args.length == 1) {
            HomePlayer homePlayer = this.plugin.getHomeService().getHomePlayer(player.getUniqueId());
            Home home = homePlayer.getHome(args[0]);
            if(home != null) {
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Home §b" + home.getName() + " §7existiert bereits.");
                return true;
            }
            if(homePlayer.getHomes().size() >= PermissionUtil.getPermittedHomes(player) + homePlayer.getBoughtHomes()) {
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast deine maximale Anzahl an Homes erreicht §8(§b" + homePlayer.getHomes().size() + "§8)§7.");
                return true;
            }
            if(!this.isValid(args[0])) {
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Der Name darf keine Sonderzeichen beinhalten.");
                return true;
            }

            homePlayer.addHome(new Home(args[0], new GameLocation(player.getLocation())));
            player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast das Home §b" + args[0] + " §7erstellt.");
            return true;
        }

        player.sendMessage(this.getHelpPage());
        return true;
    }

    private boolean isValid(String input) {
        for(char character : input.toCharArray()) {
            if(!Character.isAlphabetic(character)) {
                return false;
            }
        }
        return true;
    }

    private String getHelpPage() {
        String prefix = this.plugin.getDeveloperAPI().getMessage().getPrefix();
        return prefix + "§7§l⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊\n"
                + prefix + "§b/sethome <Name>\n"
                + prefix + "§7§l⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊";
    }
}
