package de.noviamc.noviahomes.utils;

import org.bukkit.entity.Player;

public class PermissionUtil {

    public static int getPermittedHomes(Player player) {
        for (int i = 50; i >= 0; i--) {
            if (player.hasPermission("noviamc.command.home.limit." + i)) {
                return i;
            }
        }
        return 0;
    }
}
