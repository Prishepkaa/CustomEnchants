package com.buffy.customenchants;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnchantMenu implements InventoryHolder {

    private static final int[] SLOTS = {
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44,
            45, 46, 47, 48, 49, 50, 51, 52, 53};

    private final CustomEnchants plugin;
    private final EnchantManager ench;
    private final Inventory inventory;
    private final Map<Integer, EnchantType> slotMap = new HashMap<>();

    public EnchantMenu(CustomEnchants plugin, EnchantManager ench, Player player) {
        this.plugin = plugin;
        this.ench = ench;
        String title = CustomEnchants.color(plugin.getConfig().getString("messages.menu-title", "&8» &dЗачарования &8«"));
        this.inventory = Bukkit.createInventory(this, 54, title);
        fill(player);
    }

    private void fill(Player player) {
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta gm = glass.getItemMeta();
        if (gm != null) {
            gm.setDisplayName(" ");
            glass.setItemMeta(gm);
        }
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
        int idx = 0;
        for (EnchantType type : EnchantType.values()) {
            if (!ench.isEnabled(type)) {
                continue;
            }
            if (idx >= SLOTS.length) {
                break;
            }
            int slot = SLOTS[idx++];
            slotMap.put(slot, type);
            inventory.setItem(slot, buildItem(type, player));
        }
    }

    private ItemStack buildItem(EnchantType type, Player player) {
        ItemStack item = new ItemStack(type.getIcon());
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        String display = ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + type.getDisplayName();
        meta.setDisplayName(display);
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + type.getDescription());
        lore.add("");
        lore.add(ChatColor.GRAY + "Макс. уровень: " + ChatColor.YELLOW + ench.getMaxLevel(type));
        int current = ench.getLevel(player.getInventory().getItemInMainHand(), type);
        lore.add(ChatColor.GRAY + "На предмете: "
                + (current > 0 ? ChatColor.GREEN + EnchantManager.roman(current) : ChatColor.RED + "нет"));
        lore.add("");
        lore.add(ChatColor.GREEN + "ЛКМ " + ChatColor.GRAY + "- следующий уровень");
        lore.add(ChatColor.YELLOW + "ПКМ " + ChatColor.GRAY + "- снять зачарование");
        lore.add(ChatColor.AQUA + "Shift+ЛКМ " + ChatColor.GRAY + "- макс. уровень");
        // Check if applicable
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType().isAir() || !type.canApply(hand.getType())) {
            lore.add(ChatColor.RED + "§lНе подходит для этого предмета");
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public void handleClick(Player player, int slot, ClickType click) {
        EnchantType type = slotMap.get(slot);
        if (type == null) {
            return;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType().isAir()) {
            player.sendMessage(plugin.msg("no-item"));
            return;
        }
        // Check applicability
        if (!type.canApply(item.getType())) {
            player.sendMessage(plugin.msg("wrong-item").replace("%enchant%", type.getDisplayName()));
            // reset inventory slot item back
            inventory.setItem(slot, buildItem(type, player));
            return;
        }

        int max = ench.getMaxLevel(type);
        int current = ench.getLevel(item, type);

        if (click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT) {
            if (current <= 0) {
                player.sendMessage(plugin.msg("not-present").replace("%enchant%", type.getDisplayName()));
                return;
            }
            ench.setLevel(item, type, 0);
            player.sendMessage(plugin.msg("removed").replace("%enchant%", type.getDisplayName()));
        } else if (click.isShiftClick()) {
            ench.setLevel(item, type, max);
            player.sendMessage(plugin.msg("applied")
                    .replace("%enchant%", type.getDisplayName())
                    .replace("%level%", EnchantManager.roman(max)));
        } else {
            int next = current >= max ? 1 : current + 1;
            ench.setLevel(item, type, next);
            player.sendMessage(plugin.msg("applied")
                    .replace("%enchant%", type.getDisplayName())
                    .replace("%level%", EnchantManager.roman(next)));
        }
        // refresh slot item with updated state
        inventory.setItem(slot, buildItem(type, player));
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    @Override
    public org.bukkit.inventory.Inventory getInventory() {
        return inventory;
    }
}
