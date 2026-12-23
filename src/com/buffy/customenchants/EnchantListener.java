package com.buffy.customenchants;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityCategory;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityKnockbackByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class EnchantListener implements Listener {

    private final EnchantManager ench;
    private final Set<UUID> processingBreak = new HashSet<>();
    private final Set<UUID> processingAttack = new HashSet<>();
    private final Set<UUID> processingDefense = new HashSet<>();
    private final Map<UUID, Long> thunderCooldown = new HashMap<>();
    private final Map<Material, Material> smeltMap = new HashMap<>();
    private final Random random = new Random();

    public EnchantListener(EnchantManager ench) {
        this.ench = ench;
        smeltMap.put(Material.IRON_ORE, Material.IRON_INGOT);
        smeltMap.put(Material.DEEPSLATE_IRON_ORE, Material.IRON_INGOT);
        smeltMap.put(Material.GOLD_ORE, Material.GOLD_INGOT);
        smeltMap.put(Material.DEEPSLATE_GOLD_ORE, Material.GOLD_INGOT);
        smeltMap.put(Material.NETHER_GOLD_ORE, Material.GOLD_INGOT);
        smeltMap.put(Material.COPPER_ORE, Material.COPPER_INGOT);
        smeltMap.put(Material.DEEPSLATE_COPPER_ORE, Material.COPPER_INGOT);
        smeltMap.put(Material.ANCIENT_DEBRIS, Material.NETHERITE_SCRAP);
        smeltMap.put(Material.SAND, Material.GLASS);
        smeltMap.put(Material.RED_SAND, Material.GLASS);
        smeltMap.put(Material.COBBLESTONE, Material.STONE);
        smeltMap.put(Material.COBBLED_DEEPSLATE, Material.DEEPSLATE);
    }

    // --- Attack enchants ---
    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (!(event.getDamager() instanceof Player damager)) {
            return;
        }
        if (!processingAttack.add(damager.getUniqueId())) {
            return;
        }
        try {
            handleAttack(event, damager);
        } finally {
            processingAttack.remove(damager.getUniqueId());
        }
    }

    private void handleAttack(EntityDamageByEntityEvent event, Player damager) {
        ItemStack item = damager.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            return;
        }

        double baseDamage = event.getDamage();

        int lifesteal = ench.getLevel(item, EnchantType.LIFESTEAL);
        if (lifesteal > 0) {
            double pct = ench.getDouble(EnchantType.LIFESTEAL, "heal-percent-per-level", 10);
            double heal = event.getFinalDamage() * (pct / 100.0) * lifesteal;
            if (heal > 0) {
                damager.setHealth(Math.min(damager.getMaxHealth(), damager.getHealth() + heal));
            }
        }

        if (event.getEntity() instanceof LivingEntity target) {
            int poison = ench.getLevel(item, EnchantType.POISON);
            if (poison > 0) {
                double chance = ench.getDouble(EnchantType.POISON, "chance-per-level", 20) * poison / 100.0;
                if (random.nextDouble() < chance) {
                    int seconds = (int) ench.getDouble(EnchantType.POISON, "duration-seconds", 3);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, seconds * 20, poison - 1));
                }
            }

            int thunder = ench.getLevel(item, EnchantType.THUNDER);
            if (thunder > 0) {
                double chance = ench.getDouble(EnchantType.THUNDER, "chance-per-level", 15) * thunder / 100.0;
                if (random.nextDouble() < chance && canThunder(damager)) {
                    strikeThunder(target, damager, thunder);
                }
            }

            int smite = ench.getLevel(item, EnchantType.SMITE);
            if (smite > 0 && target.getCategory() == EntityCategory.UNDEAD) {
                event.setDamage(event.getDamage()
                        + ench.getDouble(EnchantType.SMITE, "extra-damage-per-level", 2.5) * smite);
            }

            int bane = ench.getLevel(item, EnchantType.BANE_ARTHROPODS);
            if (bane > 0 && target.getCategory() == EntityCategory.ARTHROPOD) {
                event.setDamage(event.getDamage()
                        + ench.getDouble(EnchantType.BANE_ARTHROPODS, "extra-damage-per-level", 2.5) * bane);
            }

            int execute = ench.getLevel(item, EnchantType.EXECUTE);
            if (execute > 0 && target.getHealth() / target.getMaxHealth() <= 0.3) {
                double pct = ench.getDouble(EnchantType.EXECUTE, "extra-percent-per-level", 25) * execute / 100.0;
                event.setDamage(event.getDamage() * (1.0 + pct));
            }

            int fireBlade = ench.getLevel(item, EnchantType.FIRE_BLADE);
            if (fireBlade > 0) {
                int seconds = (int) ench.getDouble(EnchantType.FIRE_BLADE, "burn-seconds-per-level", 3) * fireBlade;
                target.setFireTicks(Math.max(target.getFireTicks(), seconds * 20));
            }

            int rage = ench.getLevel(item, EnchantType.RAGE);
            if (rage > 0) {
                double chance = ench.getDouble(EnchantType.RAGE, "chance-per-level", 10) * rage / 100.0;
                if (random.nextDouble() < chance) {
                    event.setDamage(event.getDamage() * 2.0);
                }
            }

            int heavy = ench.getLevel(item, EnchantType.HEAVY);
            if (heavy > 0 && EnchantType.kindOf(item.getType()) == EnchantType.ItemKind.MACE) {
                event.setDamage(event.getDamage()
                        + ench.getDouble(EnchantType.HEAVY, "extra-damage-per-level", 2.0) * heavy);
            }

            int maceThunder = ench.getLevel(item, EnchantType.MACE_THUNDER);
            if (maceThunder > 0) {
                double chance = ench.getDouble(EnchantType.MACE_THUNDER, "chance-per-level", 15) * maceThunder / 100.0;
                if (random.nextDouble() < chance && canThunder(damager)) {
                    strikeThunder(target, damager, maceThunder);
                }
            }

            int wither = ench.getLevel(item, EnchantType.WITHER);
            if (wither > 0) {
                double chance = ench.getDouble(EnchantType.WITHER, "chance-per-level", 15) * wither / 100.0;
                if (random.nextDouble() < chance) {
                    int seconds = (int) ench.getDouble(EnchantType.WITHER, "duration-seconds", 3);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, seconds * 20, wither - 1));
                }
            }

            int critical = ench.getLevel(item, EnchantType.CRITICAL);
            if (critical > 0) {
                double chance = ench.getDouble(EnchantType.CRITICAL, "chance-per-level", 15) * critical / 100.0;
                if (random.nextDouble() < chance) {
                    double mult = ench.getDouble(EnchantType.CRITICAL, "extra-multiplier-per-level", 0.5) * critical;
                    event.setDamage(event.getDamage() + baseDamage * mult);
                }
            }

            int crush = ench.getLevel(item, EnchantType.CRUSH);
            if (crush > 0) {
                double chance = ench.getDouble(EnchantType.CRUSH, "chance-per-level", 20) * crush / 100.0;
                if (random.nextDouble() < chance) {
                    int seconds = (int) ench.getDouble(EnchantType.CRUSH, "duration-seconds", 3);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, seconds * 20, crush - 1));
                    target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, seconds * 20, crush - 1));
                }
            }

            int levitation = ench.getLevel(item, EnchantType.LEVITATION);
            if (levitation > 0) {
                double chance = ench.getDouble(EnchantType.LEVITATION, "chance-per-level", 20) * levitation / 100.0;
                if (random.nextDouble() < chance) {
                    int seconds = (int) ench.getDouble(EnchantType.LEVITATION, "duration-seconds", 2);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, seconds * 20, levitation - 1));
                }
            }

            int slowness = ench.getLevel(item, EnchantType.SLOWNESS);
            if (slowness > 0) {
                double chance = ench.getDouble(EnchantType.SLOWNESS, "chance-per-level", 20) * slowness / 100.0;
                if (random.nextDouble() < chance) {
                    int seconds = (int) ench.getDouble(EnchantType.SLOWNESS, "duration-seconds", 3);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, seconds * 20, slowness - 1));
                }
            }

            int shockwave = ench.getLevel(item, EnchantType.SHOCKWAVE);
            if (shockwave > 0) {
                double radius = 2.0 + shockwave;
                double dmg = baseDamage
                        * ench.getDouble(EnchantType.SHOCKWAVE, "damage-percent-per-level", 40) * shockwave / 100.0;
                for (Entity nearby : target.getWorld().getNearbyEntities(target.getLocation(), radius, radius, radius)) {
                    if (nearby instanceof LivingEntity le && !nearby.equals(target) && !nearby.equals(damager)) {
                        le.damage(dmg);
                    }
                }
            }
        }
    }

    // --- Armor enchants on being hit: Thorns + Fire Shield ---
    @EventHandler
    public void onDefense(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        if (!(event.getDamager() instanceof LivingEntity attacker)) {
            return;
        }
        if (!processingDefense.add(victim.getUniqueId())) {
            return;
        }
        try {
            int thorns = getMaxArmorLevel(victim, EnchantType.THORNS);
            if (thorns > 0) {
                double reflect = ench.getDouble(EnchantType.THORNS, "reflect-percent-per-level", 15) * thorns / 100.0;
                if (random.nextDouble() < reflect) {
                    attacker.damage(event.getDamage() * reflect);
                }
            }
            int fire = getMaxArmorLevel(victim, EnchantType.FIRE_SHIELD);
            if (fire > 0) {
                double seconds = ench.getDouble(EnchantType.FIRE_SHIELD, "burn-seconds-per-level", 2) * fire;
                attacker.setFireTicks((int) (seconds * 20));
            }
            int berserk = getMaxArmorLevel(victim, EnchantType.BERSERK);
            if (berserk > 0) {
                double chance = ench.getDouble(EnchantType.BERSERK, "chance-per-level", 20) * berserk / 100.0;
                if (random.nextDouble() < chance) {
                    int seconds = (int) ench.getDouble(EnchantType.BERSERK, "duration-seconds", 5);
                    victim.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, seconds * 20, berserk - 1));
                }
            }
            int frostWalker = getMaxArmorLevel(victim, EnchantType.FROST_WALKER);
            if (frostWalker > 0) {
                double chance = ench.getDouble(EnchantType.FROST_WALKER, "chance-per-level", 25) * frostWalker / 100.0;
                if (random.nextDouble() < chance) {
                    int seconds = (int) ench.getDouble(EnchantType.FROST_WALKER, "duration-seconds", 3);
                    attacker.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, seconds * 20, frostWalker - 1));
                }
            }
        } finally {
            processingDefense.remove(victim.getUniqueId());
        }
    }

    // --- Sturdy: reduce knockback (leggings) ---
    @EventHandler
    public void onKnockback(EntityKnockbackByEntityEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack leggings = player.getInventory().getLeggings();
        if (leggings == null) {
            return;
        }
        int sturdy = ench.getArmorLevel(player, EnchantType.STURDY);
        if (sturdy <= 0) {
            return;
        }
        double reduce = ench.getDouble(EnchantType.STURDY, "reduce-percent-per-level", 20) * sturdy / 100.0;
        reduce = Math.min(0.9, reduce);
        event.setFinalKnockback(event.getFinalKnockback().multiply(1.0 - reduce));
    }

    // Thunder: visual lightning + direct damage, with cooldown to avoid lag
    private boolean canThunder(Player player) {
        long now = System.currentTimeMillis();
        Long last = thunderCooldown.get(player.getUniqueId());
        if (last != null && now - last < 1000L) {
            return false;
        }
        thunderCooldown.put(player.getUniqueId(), now);
        return true;
    }

    private void strikeThunder(LivingEntity target, Player damager, int level) {
        target.getWorld().strikeLightningEffect(target.getLocation());
        target.damage(4.0 * level);
    }

    // --- Protection + Feather ---
    @EventHandler
    public void onProtection(EntityDamageEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            ItemStack boots = player.getInventory().getBoots();
            if (boots != null && ench.getLevel(boots, EnchantType.FEATHER) > 0) {
                event.setCancelled(true);
                return;
            }
        }
        int protect = getMaxArmorLevel(player, EnchantType.PROTECTION);
        if (protect <= 0) {
            return;
        }
        double reduce = ench.getDouble(EnchantType.PROTECTION, "reduce-percent-per-level", 4) * protect / 100.0;
        double newDamage = event.getDamage() * (1.0 - reduce);
        if (newDamage < 1.0 && event.getDamage() > 0.0) {
            newDamage = 1.0;
        }
        event.setDamage(newDamage);
    }

    // --- Block break enchants (single handler to avoid double-processing) ---
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) {
            return;
        }
        Player player = event.getPlayer();
        if (processingBreak.contains(player.getUniqueId())) {
            return;
        }
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (tool.getType().isAir()) {
            return;
        }

        Block start = event.getBlock();

        // Autosmelt: only for the original block
        int autosmelt = ench.getLevel(tool, EnchantType.AUTOSMELT);
        if (autosmelt > 0) {
            Material result = smeltMap.get(start.getType());
            if (result != null) {
                event.setDropItems(false);
                Location loc = start.getLocation().add(0.5, 0.5, 0.5);
                player.getWorld().dropItemNaturally(loc, new ItemStack(result, 1));
            }
        }

        // Fortune: extra drop for the original block
        int fortune = ench.getLevel(tool, EnchantType.FORTUNE);
        if (fortune > 0) {
            double chance = ench.getDouble(EnchantType.FORTUNE, "chance-per-level", 25) * fortune / 100.0;
            if (random.nextDouble() < chance) {
                List<ItemStack> drops = new ArrayList<>(start.getDrops(tool));
                if (!drops.isEmpty()) {
                    ItemStack extra = drops.get(random.nextInt(drops.size())).clone();
                    extra.setAmount(1);
                    player.getWorld().dropItemNaturally(start.getLocation().add(0.5, 0.5, 0.5), extra);
                }
            }
        }

        // Collect extra blocks from VeinMiner and Area, then break once
        Set<Block> extraBlocks = new HashSet<>();
        Set<Block> areaBlocks = new HashSet<>();

        int vein = ench.getLevel(tool, EnchantType.VEINMINER);
        if (vein > 0) {
            int limit = (int) (vein * ench.getDouble(EnchantType.VEINMINER, "blocks-per-level", 6));
            collectVeinBlocks(start, limit, extraBlocks);
        }

        int area = ench.getLevel(tool, EnchantType.AREA);
        if (area > 0) {
            int size = Math.min(5, area + 1);
            collectAreaBlocks(start, size, areaBlocks);
            extraBlocks.addAll(areaBlocks);
        }

        extraBlocks.remove(start);
        areaBlocks.remove(start);
        if (!extraBlocks.isEmpty()) {
            processingBreak.add(player.getUniqueId());
            try {
                for (Block block : extraBlocks) {
                    if (block.getType().isAir() || block.isLiquid() || block.getType().getHardness() < 0) {
                        continue;
                    }
                    block.breakNaturally(tool);
                }
            } finally {
                processingBreak.remove(player.getUniqueId());
            }
        }

        // Big area (4x4 and 5x5) costs extra durability: 1 per extra block
        if (area >= 3 && !areaBlocks.isEmpty()) {
            int maxDurability = tool.getType().getMaxDurability();
            int newDamage = tool.getDurability() + areaBlocks.size();
            if (maxDurability > 0 && newDamage >= maxDurability) {
                player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
            } else {
                tool.setDurability((short) newDamage);
            }
        }

        // Magnet: pull drops after block breaks
        int magnet = ench.getLevel(tool, EnchantType.MAGNET);
        if (magnet > 0) {
            double radius = ench.getDouble(EnchantType.MAGNET, "radius", 6);
            Location center = start.getLocation().add(0.5, 0.5, 0.5);
            ench.getPlugin().getServer().getScheduler().runTaskLater(ench.getPlugin(),
                    () -> pullItems(player, center, radius), 1L);
        }
    }

    private void collectVeinBlocks(Block start, int limit, Set<Block> out) {
        Material type = start.getType();
        Set<Block> visited = new HashSet<>();
        Deque<Block> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start);
        int found = 0;

        while (!queue.isEmpty() && found < limit) {
            Block current = queue.poll();
            for (Block next : neighbors(current)) {
                if (visited.contains(next) || next.getType() != type) {
                    continue;
                }
                visited.add(next);
                queue.add(next);
                out.add(next);
                found++;
                if (found >= limit) {
                    break;
                }
            }
        }
    }

    private Block[] neighbors(Block block) {
        return new Block[]{
                block.getRelative(1, 0, 0),
                block.getRelative(-1, 0, 0),
                block.getRelative(0, 1, 0),
                block.getRelative(0, -1, 0),
                block.getRelative(0, 0, 1),
                block.getRelative(0, 0, -1)
        };
    }

    private void collectAreaBlocks(Block start, int size, Set<Block> out) {
        int startOffset = -(size / 2);
        int endOffset = startOffset + size - 1;
        for (int dx = startOffset; dx <= endOffset; dx++) {
            for (int dy = startOffset; dy <= endOffset; dy++) {
                for (int dz = startOffset; dz <= endOffset; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    Block block = start.getRelative(dx, dy, dz);
                    if (block.getType().isAir() || block.isLiquid() || block.getType().getHardness() < 0) {
                        continue;
                    }
                    out.add(block);
                }
            }
        }
    }

    private void pullItems(Player player, Location center, double radius) {
        for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (entity instanceof Item item && !item.isDead()) {
                item.teleport(player.getLocation());
            }
        }
    }

    // --- Enchanting table: chance to get a custom enchant ---
    @EventHandler
    public void onEnchantItem(EnchantItemEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (!ench.getPlugin().getConfig().getBoolean("enchanting-table.enabled", true)) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null || item.getType().isAir()) {
            return;
        }
        double chance = ench.getPlugin().getConfig().getDouble("enchanting-table.chance", 35) / 100.0;
        if (random.nextDouble() >= chance) {
            return;
        }
        List<EnchantType> candidates = new ArrayList<>();
        for (EnchantType type : EnchantType.values()) {
            if (ench.isEnabled(type) && type.canApply(item.getType())) {
                candidates.add(type);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        EnchantType chosen = candidates.get(random.nextInt(candidates.size()));
        int max = Math.min(ench.getMaxLevel(chosen),
                ench.getPlugin().getConfig().getInt("enchanting-table.max-level", 2));
        int level = 1 + random.nextInt(Math.max(1, max));
        ench.setLevel(item, chosen, level);
    }

    // --- Looting: extra mob drops ---
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            return;
        }
        ItemStack item = killer.getInventory().getItemInMainHand();
        int looting = ench.getLevel(item, EnchantType.LOOTING);
        if (looting <= 0) {
            return;
        }
        double chance = ench.getDouble(EnchantType.LOOTING, "chance-per-level", 25) * looting / 100.0;
        List<ItemStack> drops = event.getDrops();
        if (drops.isEmpty()) {
            return;
        }
        List<ItemStack> extra = new ArrayList<>();
        for (ItemStack drop : drops) {
            if (random.nextDouble() < chance) {
                extra.add(drop.clone());
            }
        }
        drops.addAll(extra);
    }

    // --- Unbreaking ---
    @EventHandler
    public void onItemDamage(PlayerItemDamageEvent event) {
        if (event.isCancelled()) {
            return;
        }
        int level = ench.getLevel(event.getItem(), EnchantType.UNBREAKING);
        if (level <= 0) {
            return;
        }
        double chance = ench.getDouble(EnchantType.UNBREAKING, "save-chance-per-level", 20) * level / 100.0;
        if (random.nextDouble() < chance) {
            event.setCancelled(true);
        }
    }

    // --- XP Boost ---
    @EventHandler
    public void onExpChange(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        int level = ench.getLevel(item, EnchantType.XPBOOST);
        if (level <= 0) {
            return;
        }
        double bonus = ench.getDouble(EnchantType.XPBOOST, "bonus-per-level", 0.5);
        event.setAmount((int) Math.round(event.getAmount() * (1.0 + bonus * level)));
    }

    // --- Menu clicks ---
    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof EnchantMenu menu)) {
            return;
        }
        event.setCancelled(true);
        if (event.getClickedInventory() == null
                || !(event.getClickedInventory().getHolder() instanceof EnchantMenu)) {
            return;
        }
        if (event.getWhoClicked() instanceof Player player) {
            menu.handleClick(player, event.getRawSlot(), event.getClick());
        }
    }

    private int getMaxArmorLevel(Player player, EnchantType type) {
        return ench.getArmorLevel(player, type);
    }
}
