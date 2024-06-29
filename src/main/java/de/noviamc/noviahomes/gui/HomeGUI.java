package de.noviamc.noviahomes.gui;

import de.noviamc.noviadeveloperapi.inventory.ItemPreset;
import de.noviamc.noviadeveloperapi.pagination.PaginatedArrayList;
import de.noviamc.noviadeveloperapi.utils.StringUtil;
import de.noviamc.noviahomes.NoviaHomes;
import de.noviamc.noviahomes.models.Home;
import de.noviamc.noviahomes.models.HomePlayer;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.components.InteractionModifier;
import dev.triumphteam.gui.guis.Gui;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class HomeGUI extends Gui {

    private final NoviaHomes plugin;

    private final Player player;

    private final String name;

    private final UUID uuid;

    private final int page;


    public HomeGUI(NoviaHomes plugin, Player player, String name, UUID uuid, int page) {
        super(3, plugin.getDeveloperAPI().getMessage().getPrefix() + "§8Homes von " + name, Set.of());
        this.disableAllInteractions();

        this.plugin = plugin;
        this.player = player;
        this.name = name;
        this.uuid = uuid;
        this.page = page;

        this.getFiller().fillBorder(new ItemPreset().fillItem(event -> {}));

        this.build();

        this.open(player);
    }

    private void build() {
        HomePlayer homePlayer = this.plugin.getHomeService().getHomePlayer(this.uuid);

        PaginatedArrayList pagination = new PaginatedArrayList(homePlayer.getHomes(), 7);
        List<Home> paginatedList = (List<Home>) pagination.getPage(this.page);
        for(Home home : paginatedList) {
            this.addItem(ItemBuilder.from(new de.noviamc.noviadeveloperapi.builder.ItemBuilder(Material.LIGHT_BLUE_BED)
                    .displayName("§6§l" + home.getName())
                    .lore("§7", "§7Linksklick§8: §bTeleportieren", "§7Rechtsklick§8: §bLöschen")
                    .toItemStack()).asGuiItem(event -> {
                        if(event.isLeftClick()) {
                            if(this.player.getUniqueId() == this.uuid) {
                                this.player.chat("/home " + home.getName());
                            } else {
                                try {
                                    this.player.teleport(home.getLocation().toLocation());
                                    this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast dich zum Home §b" + home.getName() + " §7von §b" + this.name + " §7teleportiert.");
                                } catch (Exception ignored) {
                                    this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du konntest nicht zum Home §b" + home.getName() + " §7von §b" + this.name + " §7teleportiert werden.");
                                }
                            }
                        } else if(event.isRightClick()) {
                            if(this.player.getUniqueId() == this.uuid) {
                                this.player.chat("/deletehome " + home.getName());
                                this.player.closeInventory();
                            } else {
                                homePlayer.deleteHome(home);
                                this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast das Home §b" + home.getName() + " §7von §b" + this.name + " §7gelöscht.");
                            }
                        }
            }));
        }

        if(homePlayer.getBoughtHomes() < 10 && this.player.getUniqueId() == this.uuid) {
            this.setItem(22, ItemBuilder.from(new de.noviamc.noviadeveloperapi.builder.ItemBuilder(Material.GOLD_NUGGET)
                    .displayName("§6§lHome kaufen")
                    .lore("§7", "§7Zusätzliche Homes§8: §b" + homePlayer.getBoughtHomes() + "§8/§b" + 10, "§7Preis§8: §b" + StringUtil.moneyFormat(this.plugin.getHomeService().getPriceForLevel(homePlayer.getBoughtHomes() + 1)) + "$", "§7", "§cHome-Erweiterungen gelten nur für diesen Server!")
                    .toItemStack()).asGuiItem(event -> {
                        if(homePlayer.getBoughtHomes() >= 10) {
                            this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast bereits die maximale Anzahl an kaufbaren Homes erreicht.");
                            this.player.closeInventory();
                        } else {
                            long price = this.plugin.getHomeService().getPriceForLevel(homePlayer.getBoughtHomes() + 1);
                            EconomyResponse economyResponse = this.plugin.getDeveloperAPI().getEconomy().withdrawPlayer(player, price);
                            if(economyResponse.type == EconomyResponse.ResponseType.SUCCESS) {
                                homePlayer.setBoughtHomes(homePlayer.getBoughtHomes() + 1);
                                this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du hast dir erfolgreich ein zusätzliches Home gekauft §8(§b" + homePlayer.getBoughtHomes() + "§8/§b10§8)§7.");
                            } else {
                                this.player.sendMessage(this.plugin.getDeveloperAPI().getMessage().getPrefix() + "§7Du besitzt nicht genug Geld.");
                            }

                            this.player.closeInventory();
                        }
            }));
        }

        if(pagination.hasPreviousPage()) {
            this.setItem(21, new ItemPreset().previousPageAction(event -> new HomeGUI(this.plugin, this.player, this.name, this.uuid, this.page - 1), this.page));
        }
        if(pagination.hasNextPage()) {
            this.setItem(23, new ItemPreset().nextPageAction(event -> new HomeGUI(this.plugin, this.player, this.name, this.uuid, this.page + 1), this.page));
        }
    }
}
