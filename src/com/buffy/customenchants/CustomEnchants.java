package com.buffy.customenchants;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public final class CustomEnchants extends JavaPlugin {

    private EnchantManager enchantManager;
    private BukkitTask passiveTask;
    private BukkitTask mendingTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.enchantManager = new EnchantManager(this);
        getServer().getPluginManager().registerEvents(new EnchantListener(enchantManager), this);

        PluginCommand command = getCommand("cenchant");
        if (command != null) {
            EnchantCommand executor = new EnchantCommand(this, enchantManager);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        passiveTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    applyPassiveEffects(player);
                }
            }
        }.runTaskTimer(this, 0L, 20L);

        // Mending: repair items every 5 seconds
        mendingTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    for (ItemStack item : player.getInventory().getContents()) {
                        repairItem(item);
                    }
                    for (ItemStack armor : player.getInventory().getArmorContents()) {
                        repairItem(armor);
                    }
                }
            }
        }.runTaskTimer(this, 100L, 100L);

        getLogger().info("CustomEnchants enabled.");
    }

    private void applyPassiveEffects(Player player) {
        // Swiftness (armor)
        int swiftness = maxArmorLevel(player, EnchantType.SWIFTNESS);
        if (swiftness > 0) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SPEED, 60, swiftness - 1, true, false, false));
        }

        // Jump (boots)
        ItemStack boots = player.getInventory().getBoots();
        int jump = (boots != null) ? enchantManager.getLevel(boots, EnchantType.JUMP) : 0;
        if (jump > 0) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.JUMP_BOOST, 60, jump - 1, true, false, false));
        }

        // Aqua (helmet)
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null && enchantManager.getLevel(helmet, EnchantType.AQUA) > 0) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.WATER_BREATHING, 60, 0, true, false, false));
        }

        // Night vision (helmet)
        if (helmet != null && enchantManager.getLevel(helmet, EnchantType.NIGHT_VISION) > 0) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.NIGHT_VISION, 300, 0, true, false, false));
        }

        // Night walker (helmet): speed in the dark
        if (helmet != null && enchantManager.getLevel(helmet, EnchantType.NIGHT_WALKER) > 0
                && player.getLocation().getBlock().getLightLevel() <= 7) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SPEED, 60, 0, true, false, false));
        }

        // Fire resist (any armor)
        int fireRes = maxArmorLevel(player, EnchantType.FIRE_RESIST);
        if (fireRes > 0) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.FIRE_RESISTANCE, 60, 0, true, false, false));
        }

        // Haste (hand)
        ItemStack hand = player.getInventory().getItemInMainHand();
        int haste = enchantManager.getLevel(hand, EnchantType.HASTE);
        if (haste > 0) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.HASTE, 60, haste - 1, true, false, false));
        }

        // Regeneration (armor) - heals directly
        int regen = maxArmorLevel(player, EnchantType.REGENERATION);
        if (regen > 0 && player.getHealth() > 0 && player.getHealth() < player.getMaxHealth()) {
            double heal = enchantManager.getDouble(EnchantType.REGENERATION, "heal-per-level", 0.5) * regen;
            player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + heal));
        }

        // Vitality (armor) - extra max health via attribute modifier
        applyVitality(player);

        // Bonus set: effects based on bonus level
        int bonusLevel = enchantManager.getBonusLevel(player);
        if (bonusLevel > 0) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.RESISTANCE, 60, bonusLevel - 1, true, false, false));
            if (bonusLevel >= 2) {
                player.addPotionEffect(new PotionEffect(
                        PotionEffectType.SPEED, 60, 1, true, false, false));
                player.addPotionEffect(new PotionEffect(
                        PotionEffectType.STRENGTH, 60, 1, true, false, false));
            }
        }
    }

    private void applyVitality(Player player) {
        int vitality = maxArmorLevel(player, EnchantType.VITALITY);
        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        NamespacedKey key = new NamespacedKey(this, "vitality_bonus");
        AttributeModifier existing = findModifier(maxHealth, key);
        if (vitality <= 0) {
            if (existing != null) {
                maxHealth.removeModifier(existing);
                if (player.getHealth() > maxHealth.getValue()) {
                    player.setHealth(maxHealth.getValue());
                }
            }
            return;
        }
        double hearts = enchantManager.getDouble(EnchantType.VITALITY, "hearts-per-level", 2);
        double bonus = hearts * 2.0 * vitality;
        if (existing != null && existing.getAmount() == bonus) {
            return;
        }
        if (existing != null) {
            maxHealth.removeModifier(existing);
        }
        maxHealth.addModifier(new AttributeModifier(key, bonus,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
        if (player.getHealth() > maxHealth.getValue()) {
            player.setHealth(maxHealth.getValue());
        }
    }

    private AttributeModifier findModifier(AttributeInstance instance, NamespacedKey key) {
        for (AttributeModifier modifier : instance.getModifiers()) {
            if (modifier.getKey().equals(key)) {
                return modifier;
            }
        }
        return null;
    }

    private int maxArmorLevel(Player player, EnchantType type) {
        return enchantManager.getArmorLevel(player, type);
    }

    private void repairItem(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return;
        }
        int level = enchantManager.getLevel(item, EnchantType.MENDING);
        if (level <= 0) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (!(meta instanceof Damageable damageable)) {
            return;
        }
        int damage = damageable.getDamage();
        if (damage <= 0) {
            return;
        }
        int repair = (int) Math.max(1, enchantManager.getDouble(EnchantType.MENDING, "repair-per-level", 1) * level);
        damageable.setDamage(Math.max(0, damage - repair));
        item.setItemMeta(meta);
    }

    @Override
    public void onDisable() {
        if (passiveTask != null) {
            passiveTask.cancel();
        }
        if (mendingTask != null) {
            mendingTask.cancel();
        }
        // Clean up vitality modifiers
        NamespacedKey key = new NamespacedKey(this, "vitality_bonus");
        for (Player player : Bukkit.getOnlinePlayers()) {
            AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
            if (maxHealth != null) {
                AttributeModifier existing = findModifier(maxHealth, key);
                if (existing != null) {
                    maxHealth.removeModifier(existing);
                    if (player.getHealth() > maxHealth.getValue()) {
                        player.setHealth(maxHealth.getValue());
                    }
                }
            }
        }
    }

    public EnchantManager getEnchantManager() {
        return enchantManager;
    }

    public String msg(String key) {
        String raw = getConfig().getString("messages." + key, "&cMissing message: " + key);
        return color(getConfig().getString("messages.prefix", "") + raw);
    }

    public static String color(String text) {
        if (text == null) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
