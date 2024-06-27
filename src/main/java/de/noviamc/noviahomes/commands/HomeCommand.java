package de.noviamc.noviahomes.commands;

import de.noviamc.noviahomes.NoviaHomes;
import de.noviamc.noviahomes.models.Home;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class HomeCommand implements CommandExecutor, TabExecutor {

    private final NoviaHomes plugin;

    public HomeCommand(NoviaHomes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if(!(sender instanceof Player player)) return true;

        if(!player.hasPermission("noviamc.command.home")) {
            player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
            return true;
        }

        if(args.length == 1) {
            Home home = this.plugin.getHomeService().getHomePlayer(player.getUniqueId()).getHome(args[0]);
            if(home == null) {
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Das Home §b" + args[0] + " §7existiert nicht.");
                return true;
            }

            try {
                player.teleport(home.getLocation().toLocation());
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast dich zum Home §b" + home.getName() + " §7teleportiert.");
            } catch (Exception ignored) {
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du konntest nicht zum Home §b" + home.getName() + " §7teleportiert werden.");
            }
            return true;
        }
        player.sendMessage(this.getHelpPage());
        return true;
    }

    private String getHelpPage() {
        String prefix = this.plugin.getDeveloperAPI().getMessage().getPrefix();
        return prefix + "§7§l⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊\n"
                + prefix + "§b/deletehome <Name>\n"
                + prefix + "§7§l⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊";
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        List<String> list = new ArrayList<>();

        if(!(sender instanceof Player)) return list;

        if(args.length == 1) {
            if(sender.hasPermission("noviamc.command.home")) {
                for(Home home : this.plugin.getHomeService().getHomePlayer(((Player)sender).getUniqueId()).getHomes()) {
                    list.add(home.getName());
                }
            }
        }

        List<String> tabList = new ArrayList<>();
        String currentArg = args[args.length - 1].toLowerCase();
        for(String s1 : list) {
            String s2 = s1.toLowerCase();
            if(s2.startsWith(currentArg)) {
                tabList.add(s1);
            }
        }
        return tabList;
    }
}
