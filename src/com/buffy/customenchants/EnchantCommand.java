package com.buffy.customenchants;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class EnchantCommand implements CommandExecutor, TabCompleter {

    private final CustomEnchants plugin;
    private final EnchantManager ench;

    public EnchantCommand(CustomEnchants plugin, EnchantManager ench) {
        this.plugin = plugin;
        this.ench = ench;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.msg("player-only"));
            return true;
        }
        if (!player.hasPermission("customenchants.admin")) {
            player.sendMessage(plugin.msg("no-permission"));
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("menu")) {
            new EnchantMenu(plugin, ench, player).open(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("list")) {
            player.sendMessage(plugin.msg("list-header"));
            for (EnchantType type : EnchantType.values()) {
                if (!ench.isEnabled(type)) {
                    continue;
                }
                String line = plugin.msg("list-entry")
                        .replace("%name%", type.getDisplayName())
                        .replace("%max%", String.valueOf(ench.getMaxLevel(type)))
                        .replace("%desc%", type.getDescription());
                player.sendMessage(line);
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("remove")) {
            if (args.length < 2) {
                player.sendMessage(plugin.msg("usage"));
                return true;
            }
            EnchantType type = EnchantType.byId(args[1]);
            if (type == null) {
                player.sendMessage(plugin.msg("unknown-enchant").replace("%name%", args[1]));
                return true;
            }
            ItemStack item = player.getInventory().getItemInMainHand();
            if (item.getType().isAir()) {
                player.sendMessage(plugin.msg("no-item"));
                return true;
            }
            if (ench.getLevel(item, type) <= 0) {
                player.sendMessage(plugin.msg("not-present").replace("%enchant%", type.getDisplayName()));
                return true;
            }
            ench.setLevel(item, type, 0);
            player.sendMessage(plugin.msg("removed").replace("%enchant%", type.getDisplayName()));
            return true;
        }

        EnchantType type = EnchantType.byId(args[0]);
        if (type == null) {
            player.sendMessage(plugin.msg("unknown-enchant").replace("%name%", args[0]));
            return true;
        }
        if (!ench.isEnabled(type)) {
            player.sendMessage(plugin.msg("unknown-enchant").replace("%name%", args[0]));
            return true;
        }

        int max = ench.getMaxLevel(type);
        int level = 1;
        if (args.length >= 2) {
            try {
                level = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(plugin.msg("bad-level").replace("%max%", String.valueOf(max)));
                return true;
            }
        }
        if (level < 1 || level > max) {
            player.sendMessage(plugin.msg("bad-level").replace("%max%", String.valueOf(max)));
            return true;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            player.sendMessage(plugin.msg("no-item"));
            return true;
        }
        if (!ench.isAllowed(item, type)) {
            player.sendMessage(plugin.msg("wrong-item").replace("%enchant%", type.getDisplayName()));
            return true;
        }
        ench.setLevel(item, type, level);
        player.sendMessage(plugin.msg("applied")
                .replace("%enchant%", type.getDisplayName())
                .replace("%level%", EnchantManager.roman(level)));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase();
            if ("list".startsWith(prefix)) {
                out.add("list");
            }
            if ("menu".startsWith(prefix)) {
                out.add("menu");
            }
            if ("remove".startsWith(prefix)) {
                out.add("remove");
            }
            for (EnchantType type : EnchantType.values()) {
                if (ench.isEnabled(type) && type.getId().startsWith(prefix)) {
                    out.add(type.getId());
                }
            }
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("remove")) {
                String prefix = args[1].toLowerCase();
                for (EnchantType type : EnchantType.values()) {
                    if (type.getId().startsWith(prefix)) {
                        out.add(type.getId());
                    }
                }
            } else {
                EnchantType type = EnchantType.byId(args[0]);
                if (type != null) {
                    for (int i = 1; i <= ench.getMaxLevel(type); i++) {
                        out.add(String.valueOf(i));
                    }
                }
            }
        }
        return out;
    }
}
