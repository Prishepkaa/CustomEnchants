package com.buffy.customenchants;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class EnchantManager {

    private static final String[] ROMAN = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    private final CustomEnchants plugin;

    public EnchantManager(CustomEnchants plugin) {
        this.plugin = plugin;
    }

    public CustomEnchants getPlugin() {
        return plugin;
    }

    public NamespacedKey key(EnchantType type) {
        return new NamespacedKey(plugin, "ench_" + type.getId());
    }

    public boolean isEnabled(EnchantType type) {
        return plugin.getConfig().getBoolean("enchants." + type.getId() + ".enabled", true);
    }

    public boolean isAllowed(ItemStack item, EnchantType type) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        return type.canApply(item.getType());
    }


    public int getMaxLevel(EnchantType type) {
        return Math.max(1, plugin.getConfig().getInt("enchants." + type.getId() + ".max-level", 1));
    }

    public double getDouble(EnchantType type, String path, double def) {
        return plugin.getConfig().getDouble("enchants." + type.getId() + "." + path, def);
    }

    public int getLevel(ItemStack item, EnchantType type) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return 0;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return 0;
        }
        Integer level = meta.getPersistentDataContainer().get(key(type), PersistentDataType.INTEGER);
        return level == null ? 0 : level;
    }

    public void setLevel(ItemStack item, EnchantType type, int level) {
        if (item == null || item.getType().isAir()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        if (level <= 0) {
            pdc.remove(key(type));
        } else {
            pdc.set(key(type), PersistentDataType.INTEGER, level);
        }

        List<String> lore = meta.hasLore() && meta.getLore() != null
                ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        String prefix = lorePrefix(type);
        lore.removeIf(line -> ChatColor.stripColor(line).startsWith(ChatColor.stripColor(prefix)));
        if (level > 0) {
            lore.add(prefix + " " + roman(level));
        }
        meta.setLore(lore.isEmpty() ? null : lore);
        item.setItemMeta(meta);
    }

    private String lorePrefix(EnchantType type) {
        return ChatColor.LIGHT_PURPLE + "" + ChatColor.ITALIC + type.getDisplayName();
    }

    public boolean hasAnyCustomEnchant(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        for (EnchantType type : EnchantType.values()) {
            if (getLevel(item, type) > 0) {
                return true;
            }
        }
        return false;
    }

    public boolean hasBonusSet(Player player) {
        if (!plugin.getConfig().getBoolean("enchants.bonus.enabled", true)) {
            return false;
        }
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            if (armor == null || armor.getType().isAir() || getLevel(armor, EnchantType.BONUS) <= 0) {
                return false;
            }
        }
        return true;
    }

    public boolean hasFullSet(Player player) {
        return hasBonusSet(player);
    }

    public int getBonusLevel(Player player) {
        if (!hasBonusSet(player)) {
            return 0;
        }
        int min = Integer.MAX_VALUE;
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            int lvl = getLevel(armor, EnchantType.BONUS);
            if (lvl < min) {
                min = lvl;
            }
        }
        return min == Integer.MAX_VALUE ? 0 : min;
    }

    public int getArmorLevel(Player player, EnchantType type) {
        int max = 0;
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            if (armor != null && !armor.getType().isAir()) {
                int level = getLevel(armor, type);
                if (level > max) {
                    max = level;
                }
            }
        }
        if (max > 0 && type != EnchantType.BONUS) {
            int bonus = getBonusLevel(player);
            if (bonus > 0) {
                max = Math.min(getMaxLevel(type) + bonus, max + bonus);
            }
        }
        return max;
    }

    public static String roman(int level) {
        if (level > 0 && level < ROMAN.length) {
            return ROMAN[level];
        }
        return String.valueOf(level);
    }
}
