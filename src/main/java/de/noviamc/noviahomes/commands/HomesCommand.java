package de.noviamc.noviahomes.commands;

import de.noviamc.noviadeveloperapi.user.UserInfo;
import de.noviamc.noviadeveloperapi.user.xUser;
import de.noviamc.noviahomes.NoviaHomes;
import de.noviamc.noviahomes.gui.HomeGUI;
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

public class HomesCommand implements CommandExecutor, TabExecutor {

    private final NoviaHomes plugin;

    public HomesCommand(NoviaHomes plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if(!(sender instanceof Player player)) return true;

        if(!player.hasPermission("noviamc.command.home")) {
            player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
            return true;
        }

        if(args.length == 0) {
            new HomeGUI(this.plugin, player, player.getName(), player.getUniqueId(), 1);
            return true;
        }
        if(args.length == 1) {
            if(!player.hasPermission("noviamc.command.home.admin")) {
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getNoPermission());
                return true;
            }

            UserInfo userInfo = this.plugin.getDeveloperAPI().getUser().getUserInfo(args[0]);
            if(userInfo == null) {
                player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getMessageWithPrefix("player_not_exits"));
                return true;
            }

            new HomeGUI(this.plugin, player, userInfo.getName(), userInfo.getUniqueId(), 1);
            return true;
        }
        player.sendMessage(this.getHelpPage());
        return true;
    }

    private String getHelpPage() {
        String prefix = this.plugin.getDeveloperAPI().getMessage().getPrefix();
        return prefix + "§7§l⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊\n"
                + prefix + "§b/homes\n"
                + prefix + "§b/homes <Name\n"
                + prefix + "§7§l⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊⚊";
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        List<String> list = new ArrayList<>();

        if(!(sender instanceof Player)) return list;

        if(args.length == 1) {
            if(sender.hasPermission("noviamc.command.home.admin")) {
                for(Player player : this.plugin.getServer().getOnlinePlayers()) {
                    list.add(player.getName());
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
