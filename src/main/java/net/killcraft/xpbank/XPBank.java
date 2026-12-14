
package net.killcraft.xpbank;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class XPBank extends JavaPlugin implements CommandExecutor, Listener {

    private final String GUI_NAME = "§6§lXP-Bank";

    @Override
    public void onEnable() {
        saveDefaultConfig();

        if (getCommand("xpbank") != null) {
            getCommand("xpbank").setExecutor(this);
        }

        Bukkit.getPluginManager().registerEvents(this, this);

        getLogger().info("§cYo Killa das beste Plugin des Servers wurde geladen!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Dieser Befehl kann nur von Spielern benutzt werden.");
            return true;
        }

        Player player = (Player) sender;
        openBankGUI(player);
        return true;
    }

    public void openBankGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 9, GUI_NAME);

        String uuid = player.getUniqueId().toString();
        int savedLevels = getConfig().getInt("bank." + uuid, 0);

        // Alle Slots mit grauen Glasscheiben füllen
        ItemStack placeholder = createItem(
                Material.GRAY_STAINED_GLASS_PANE,
                " "
        );

        for (int i = 0; i < 9; i++) {
            gui.setItem(i, placeholder);
        }

        // Slot 2: Einzahlen
        gui.setItem(2, createItem(
                Material.EMERALD,
                "§a§lEinzahlen",
                "§7Links: §f1 Level",
                "§7Rechts: §f10 Level",
                "§7Shift+Links: §fAlle Level",
                "",
                "§eKlicke hier zum Einzahlen!"
        ));

        // Slot 4: Guthaben
        gui.setItem(4, createItem(
                Material.BOOK,
                "§6§lDein Guthaben",
                "§e" + savedLevels + " Level",
                "",
                "§7Das ist dein aktuelles",
                "§7XP-Bank-Guthaben."
        ));

        // Slot 5: Tutorial
        gui.setItem(5, createItem(
                Material.PLAYER_HEAD,
                "§e§l? Tutorial",
                "§7Hier findest du eine",
                "§7Erklärung zur XP-Bank.",
                "",
                "§eKlicke hier für Hilfe!"
        ));

        // Slot 6: Auszahlen
        gui.setItem(6, createItem(
                Material.EXPERIENCE_BOTTLE,
                "§e§lAuszahlen",
                "§7Links: §f1 Level",
                "§7Rechts: §f10 Level",
                "§7Shift+Links: §fAlle Level",
                "",
                "§eKlicke hier zum Auszahlen!"
        ));

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(GUI_NAME)) {
            return;
        }

        event.setCancelled(true);

        // Nur Klicks im oberen Inventar bearbeiten
        if (event.getClickedInventory() == null
                || event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();

        String uuid = player.getUniqueId().toString();
        int currentBank = getConfig().getInt("bank." + uuid, 0);
        ClickType click = event.getClick();

        // Tutorial
        if (event.getSlot() == 5) {
            player.sendMessage("§8§m--------------------------------");
            player.sendMessage("§6§l          XP-BANK TUTORIAL");
            player.sendMessage("");
            player.sendMessage("§a§lEINZAHLEN");
            player.sendMessage("§7Links-Klick: §f1 Level einzahlen");
            player.sendMessage("§7Rechts-Klick: §f10 Level einzahlen");
            player.sendMessage("§7Shift+Links: §fAlle Level einzahlen");
            player.sendMessage("");
            player.sendMessage("§e§lAUSZAHLEN");
            player.sendMessage("§7Links-Klick: §f1 Level auszahlen");
            player.sendMessage("§7Rechts-Klick: §f10 Level auszahlen");
            player.sendMessage("§7Shift+Links: §fAlle Level auszahlen");
            player.sendMessage("");
            player.sendMessage("§6§lGUTHABEN");
            player.sendMessage("§7Dein Buch in der Mitte zeigt");
            player.sendMessage("§7dein aktuelles Bankguthaben.");
            player.sendMessage("");
            player.sendMessage("§b§lWICHTIG");
            player.sendMessage("§7Deine eingezahlten Level bleiben");
            player.sendMessage("§7auch nach einem Relog gespeichert.");
            player.sendMessage("§8§m--------------------------------");
            return;
        }

        // Einzahlen
        if (event.getSlot() == 2) {
            int amountToSave = 0;

            if (click == ClickType.LEFT) {
                amountToSave = 1;
            } else if (click == ClickType.RIGHT) {
                amountToSave = 10;
            } else if (click == ClickType.SHIFT_LEFT) {
                amountToSave = player.getLevel();
            }

            if (amountToSave > 0 && player.getLevel() >= amountToSave) {
                player.setLevel(player.getLevel() - amountToSave);

                getConfig().set("bank." + uuid, currentBank + amountToSave);
                saveConfig();

                player.playSound(
                        player.getLocation(),
                        Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                        1.0f,
                        1.0f
                );

                player.sendMessage(
                        "§a§l+ " + amountToSave + " Level §7eingezahlt."
                );

                openBankGUI(player);

            } else {
                player.sendMessage("§cDu hast nicht genug Level!");
            }
        }

        // Auszahlen
        else if (event.getSlot() == 6) {
            int amountToGet = 0;

            if (click == ClickType.LEFT) {
                amountToGet = 1;
            } else if (click == ClickType.RIGHT) {
                amountToGet = 10;
            } else if (click == ClickType.SHIFT_LEFT) {
                amountToGet = currentBank;
            }

            if (amountToGet > 0 && currentBank >= amountToGet) {
                getConfig().set("bank." + uuid, currentBank - amountToGet);
                saveConfig();

                player.setLevel(player.getLevel() + amountToGet);

                player.playSound(
                        player.getLocation(),
                        Sound.ENTITY_PLAYER_LEVELUP,
                        1.0f,
                        1.0f
                );

                player.sendMessage(
                        "§e§l- " + amountToGet + " Level §7ausgezahlt."
                );

                openBankGUI(player);

            } else {
                player.sendMessage("§cDeine Bank hat nicht genug Level!");
            }
        }
    }

    private ItemStack createItem(Material mat, String name, String... lores) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);

            List<String> list = new ArrayList<>();

            for (String s : lores) {
                list.add(s);
            }

            meta.setLore(list);
            item.setItemMeta(meta);
        }

        return item;
    }
}
