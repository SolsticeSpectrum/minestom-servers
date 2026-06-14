package cz.boxfight.prisonmine.weapon;

import cz.boxfight.prisonmine.area.Area;
import de.themoep.minedown.adventure.MineDown;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.item.Enchantment;
import net.minestom.server.item.ItemHideFlag;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.tag.Tag;

public class Weapon {
    private static final Tag<Byte> areaTag = Tag.Byte("area");
    private static final Tag<Integer> levelTag = Tag.Integer("level");

    public Weapon() {
    }

    public static ItemStack createWeapon(Area area, int level, int killsToLevelUp) {
        ItemStack var10000;
        switch (area) {
            case OVERWORLD:
                var10000 = createOverworldWeapon(level, killsToLevelUp);
                break;
            case DESERT:
                var10000 = createDesertWeapon(level, killsToLevelUp);
                break;
            case NETHER:
                var10000 = createNetherWeapon(level, killsToLevelUp);
                break;
            case END:
                var10000 = createEndWeapon(level, killsToLevelUp);
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    private static Material getWeaponTypeById(int level) {
        if (level > 20) {
            return Material.NETHERITE_SWORD;
        } else if (level > 15) {
            return Material.DIAMOND_SWORD;
        } else if (level > 10) {
            return Material.IRON_SWORD;
        } else {
            return level > 5 ? Material.GOLDEN_SWORD : Material.STONE_SWORD;
        }
    }

    private static ItemStack createOverworldWeapon(int level, int killsToLevelUp) {
        return ItemStack.of(getWeaponTypeById(level), 1).withTag(areaTag, Area.OVERWORLD.getId()).withTag(levelTag, level).withDisplayName(MineDown.parse("&#037ffc&&lOverworld Weapon &7(Level: " + level + ")", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&7&oWind weapon", new String[0]), Component.empty(), MineDown.parse("&7&oLevel up in " + killsToLevelUp + " XP", new String[0]))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.enchantment(Enchantment.UNBREAKING, (short)1).hideFlag(ItemHideFlag.values());
        });
    }

    private static ItemStack createDesertWeapon(int level, int killsToLevelUp) {
        return ItemStack.of(getWeaponTypeById(level), 1).withTag(areaTag, Area.DESERT.getId()).withTag(levelTag, level).withDisplayName(MineDown.parse("&#bdb639&&lDesert Weapon &7(Level: " + level + ")", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&7&oMelting weapon", new String[0]), Component.empty(), MineDown.parse("&7&oLevel up in " + killsToLevelUp + " XP", new String[0]))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.enchantment(Enchantment.UNBREAKING, (short)1).hideFlag(ItemHideFlag.values());
        });
    }

    private static ItemStack createNetherWeapon(int level, int killsToLevelUp) {
        return ItemStack.of(getWeaponTypeById(level), 1).withTag(areaTag, Area.NETHER.getId()).withTag(levelTag, level).withDisplayName(MineDown.parse("&#a62140&&lNether Weapon &7(Level: " + level + ")", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&7&oFlame weapon", new String[0]), Component.empty(), MineDown.parse("&7&oLevel up in " + killsToLevelUp + " XP", new String[0]))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.enchantment(Enchantment.UNBREAKING, (short)1).hideFlag(ItemHideFlag.values());
        });
    }

    private static ItemStack createEndWeapon(int level, int killsToLevelUp) {
        return ItemStack.of(getWeaponTypeById(level), 1).withTag(areaTag, Area.DESERT.getId()).withTag(levelTag, level).withDisplayName(MineDown.parse("&#9c1e7c&&lEnd Weapon &7(Level: " + level + ")", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&7&oMysterious weapon", new String[0]), Component.empty(), MineDown.parse("&7&oLevel up in " + killsToLevelUp + " XP", new String[0]))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.enchantment(Enchantment.UNBREAKING, (short)1).hideFlag(ItemHideFlag.values());
        });
    }

    public static Area getAreaType(ItemStack itemStack) {
        Byte b = (Byte)itemStack.getTag(areaTag);
        return b == null ? null : Area.getById(b);
    }

    public static int getLevel(ItemStack itemStack) {
        Integer i = (Integer)itemStack.getTag(levelTag);
        return i == null ? 0 : i;
    }
}