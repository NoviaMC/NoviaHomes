package de.noviamc.noviahomes.utils;

import org.bukkit.entity.Player;

public class PermissionUtil {

    public static int getPermittedHomes(Player player) {
        int permittedHomes = 0;
        for (int i = 50; i >= 0; i--) {
            if (player.hasPermission("noviamc.command.home.limit." + i)) {
                permittedHomes = i;
            }
        }
        return permittedHomes;
    }
}
