package com.buffy.customenchants;

import org.bukkit.Material;

import java.util.EnumSet;
import java.util.Set;

public enum EnchantType {

    LIFESTEAL("lifesteal", "Вампиризм", "Лечит на %v%% нанесённого урона за уровень", Material.REDSTONE,
            ItemKind.SWORD, ItemKind.AXE),
    AUTOSMELT("autosmelt", "Автоплавка", "Руда и блоки сразу выпадают переплавленными", Material.BLAST_FURNACE,
            ItemKind.PICKAXE, ItemKind.SHOVEL, ItemKind.AXE, ItemKind.HOE),
    VEINMINER("veinminer", "Жила", "Ломает цепочку руды за раз", Material.IRON_PICKAXE,
            ItemKind.PICKAXE),
    XPBOOST("xpboost", "Опыт", "Даёт больше опыта за добычу и убийства", Material.EXPERIENCE_BOTTLE,
            ItemKind.SWORD, ItemKind.AXE, ItemKind.PICKAXE, ItemKind.SHOVEL, ItemKind.HOE,
            ItemKind.BOW, ItemKind.CROSSBOW, ItemKind.TRIDENT),
    POISON("poison", "Яд", "Шанс отравить цель при ударе", Material.SPIDER_EYE,
            ItemKind.SWORD, ItemKind.AXE),
    AREA("area", "Площадь", "Кирка копает область 2x2, 3x3, 4x4, 5x5 (уровень 1-4)", Material.DIAMOND_PICKAXE,
            ItemKind.PICKAXE),
    THUNDER("thunder", "Гром", "Шанс ударить молнией по цели при ударе", Material.LIGHTNING_ROD,
            ItemKind.SWORD, ItemKind.AXE),
    MAGNET("magnet", "Магнит", "Притягивает выпавшие предметы к игроку", Material.COMPASS,
            ItemKind.PICKAXE, ItemKind.SHOVEL, ItemKind.AXE, ItemKind.HOE),
    FORTUNE("fortune", "Удача", "Шанс получить дополнительный дроп с блока", Material.EMERALD,
            ItemKind.PICKAXE, ItemKind.SHOVEL, ItemKind.AXE, ItemKind.HOE),
    UNBREAKING("unbreaking", "Неснимаемость", "Шанс не потратить прочность предмета", Material.NETHERITE_INGOT,
            ItemKind.ANY),
    SWIFTNESS("swiftness", "Скорость", "Увеличивает скорость передвижения (ботинки)", Material.FEATHER,
            ItemKind.BOOTS),
    SMITE("smite", "Смерч", "Дополнительный урон нежити", Material.IRON_SWORD,
            ItemKind.SWORD, ItemKind.AXE),
    BANE_ARTHROPODS("bane_arthropods", "Уварка", "Дополнительный урон паукам и членистоногим", Material.FERMENTED_SPIDER_EYE,
            ItemKind.SWORD, ItemKind.AXE),
    PROTECTION("protection", "Защита", "Уменьшает получаемый урон (шлем)", Material.SHIELD,
            ItemKind.HELMET),
    THORNS("thorns", "Шипы", "Возвращает часть урона атакующему (нагрудник)", Material.CACTUS,
            ItemKind.CHESTPLATE),
    REGENERATION("regeneration", "Регенерация", "Восстанавливает здоровье (поножи)", Material.GOLDEN_APPLE,
            ItemKind.LEGGINGS),
    FIRE_SHIELD("fire_shield", "Огненный щит", "Поджигает атакующего (нагрудник)", Material.BLAZE_POWDER,
            ItemKind.CHESTPLATE),
    JUMP("jump", "Прыгучесть", "Увеличивает высоту прыжка в ботинках", Material.RABBIT_FOOT,
            ItemKind.BOOTS),
    FEATHER("feather", "Легкость", "Нет урона от падения", Material.FEATHER,
            ItemKind.BOOTS),
    AQUA("aqua", "Подводник", "Дыхание под водой в шлеме", Material.TURTLE_HELMET,
            ItemKind.HELMET),
    FIRE_RESIST("fire_resist", "Огнестойкость", "Огнестойкость (поножи)", Material.MAGMA_CREAM,
            ItemKind.LEGGINGS),
    MENDING("mending", "Починка", "Медленно восстанавливает прочность", Material.ANVIL,
            ItemKind.ANY),
    EXECUTE("execute", "Казнь", "Доп. урон по раненым целям", Material.NETHERITE_SWORD,
            ItemKind.SWORD),
    FIRE_BLADE("fire_blade", "Огненный клинок", "Поджигает цель при ударе", Material.BLAZE_ROD,
            ItemKind.SWORD),
    RAGE("rage", "Ярость", "Шанс нанести двойной урон", Material.REDSTONE_BLOCK,
            ItemKind.SWORD),
    SHOCKWAVE("shockwave", "Ударная волна", "Урон по области при ударе булавой", Material.WIND_CHARGE,
            ItemKind.MACE),
    MACE_THUNDER("mace_thunder", "Громовой удар", "Шанс ударить молнией булавой", Material.LIGHTNING_ROD,
            ItemKind.MACE),
    HEAVY("heavy", "Тяжесть", "Доп. урон булавой", Material.HEAVY_CORE,
            ItemKind.MACE),
    HASTE("haste", "Спешка", "Ускоряет копание инструментом в руке", Material.GOLDEN_PICKAXE,
            ItemKind.PICKAXE, ItemKind.SHOVEL, ItemKind.AXE, ItemKind.HOE),
    NIGHT_VISION("night_vision", "Ночное зрение", "Видно в темноте в шлеме", Material.GOLDEN_HELMET,
            ItemKind.HELMET),
    SLOWNESS("slowness", "Замедление", "Шанс замедлить цель при ударе", Material.SLIME_BALL,
            ItemKind.SWORD, ItemKind.AXE, ItemKind.MACE),
    WITHER("wither", "Иссушение", "Шанс наложить иссушение при ударе", Material.WITHER_SKELETON_SKULL,
            ItemKind.SWORD, ItemKind.AXE, ItemKind.MACE),
    CRITICAL("critical", "Крит", "Шанс нанести дополнительный крит-урон", Material.NETHER_STAR,
            ItemKind.SWORD, ItemKind.AXE, ItemKind.MACE),
    LOOTING("looting", "Добыча", "Больше дропа с мобов", Material.GOLD_NUGGET,
            ItemKind.SWORD),
    VITALITY("vitality", "Живучесть", "Даёт дополнительные сердца (нагрудник)", Material.APPLE,
            ItemKind.CHESTPLATE),
    CRUSH("crush", "Сокрушение", "Замедляет и ослабляет цель при ударе булавой", Material.ANVIL,
            ItemKind.MACE),
    LEVITATION("levitation", "Подброс", "Подбрасывает цель в воздух булавой", Material.FEATHER,
            ItemKind.MACE),
    BONUS("bonus", "Бонус", "Полный комплект брони: +уровень всем чарам", Material.NETHER_STAR,
            ItemKind.HELMET, ItemKind.CHESTPLATE, ItemKind.LEGGINGS, ItemKind.BOOTS),
    // Extra armor enchants (one per piece)
    NIGHT_WALKER("night_walker", "Ночной ход", "Дает скорость в темноте (шлем)", Material.LANTERN,
            ItemKind.HELMET),
    BERSERK("berserk", "Берсерк", "Шанс получить Силу при уроне (нагрудник)", Material.IRON_CHESTPLATE,
            ItemKind.CHESTPLATE),
    STURDY("sturdy", "Стойкость", "Снижает отбрасывание (поножи)", Material.IRON_LEGGINGS,
            ItemKind.LEGGINGS),
    FROST_WALKER("frost_walker", "Ледоход", "Замедляет атакующих при ударе (ботинки)", Material.PACKED_ICE,
            ItemKind.BOOTS);

    public enum ItemKind {
        SWORD, AXE, PICKAXE, SHOVEL, HOE, BOW, CROSSBOW, TRIDENT, MACE,
        HELMET, CHESTPLATE, LEGGINGS, BOOTS, ANY
    }

    private final String id;
    private final String displayName;
    private final String description;
    private final Material icon;
    private final Set<ItemKind> kinds;

    EnchantType(String id, String displayName, String description, Material icon, ItemKind... kinds) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.icon = icon;
        this.kinds = EnumSet.noneOf(ItemKind.class);
        for (ItemKind kind : kinds) {
            this.kinds.add(kind);
        }
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public Material getIcon() {
        return icon;
    }

    public boolean canApply(Material material) {
        if (material == null || material.isAir()) {
            return false;
        }
        if (kinds.contains(ItemKind.ANY)) {
            return true;
        }
        ItemKind kind = kindOf(material);
        return kind != null && kinds.contains(kind);
    }

    public static ItemKind kindOf(Material material) {
        String name = material.name();
        if (name.endsWith("_SWORD")) {
            return ItemKind.SWORD;
        }
        if (name.endsWith("_AXE")) {
            return ItemKind.AXE;
        }
        if (name.endsWith("_PICKAXE")) {
            return ItemKind.PICKAXE;
        }
        if (name.endsWith("_SHOVEL")) {
            return ItemKind.SHOVEL;
        }
        if (name.endsWith("_HOE")) {
            return ItemKind.HOE;
        }
        if (name.equals("BOW")) {
            return ItemKind.BOW;
        }
        if (name.equals("CROSSBOW")) {
            return ItemKind.CROSSBOW;
        }
        if (name.equals("TRIDENT")) {
            return ItemKind.TRIDENT;
        }
        if (name.equals("MACE")) {
            return ItemKind.MACE;
        }
        if (name.endsWith("_HELMET")) {
            return ItemKind.HELMET;
        }
        if (name.endsWith("_CHESTPLATE")) {
            return ItemKind.CHESTPLATE;
        }
        if (name.endsWith("_LEGGINGS")) {
            return ItemKind.LEGGINGS;
        }
        if (name.endsWith("_BOOTS")) {
            return ItemKind.BOOTS;
        }
        return null;
    }

    public static EnchantType byId(String id) {
        if (id == null) {
            return null;
        }
        for (EnchantType type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return type;
            }
        }
        return null;
    }
}
