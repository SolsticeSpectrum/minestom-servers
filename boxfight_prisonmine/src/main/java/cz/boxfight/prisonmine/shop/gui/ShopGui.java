package cz.boxfight.prisonmine.shop.gui;

import cz.boxfight.prisonmine.shop.gui.xp.DamageShopGui;
import cz.boxfight.prisonmine.shop.gui.xp.XPShopGui;
import de.themoep.minedown.adventure.MineDown;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.entity.Player;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemHideFlag;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import org.jetbrains.annotations.NotNull;

public class ShopGui extends Inventory {
    public ShopGui() {
        super(InventoryType.CHEST_3_ROW, MineDown.parse("&8&lSHOP", new String[0]));
        this.setItemStack(12, ItemStack.of(Material.EXPERIENCE_BOTTLE).withDisplayName(MineDown.parse("&#66bd55&&lXP Boost", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(Component.empty(), MineDown.parse("&#a6a6a6&Click to buy", new String[0]).decoration(TextDecoration.ITALIC, false))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.hideFlag(ItemHideFlag.values());
        }));
        this.setItemStack(14, ItemStack.of(Material.IRON_SWORD).withDisplayName(MineDown.parse("&#e33b3b&&lDamage Boost", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(Component.empty(), MineDown.parse("&#a6a6a6&Click to buy", new String[0]).decoration(TextDecoration.ITALIC, false))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.hideFlag(ItemHideFlag.values());
        }));
    }

    public boolean leftClick(@NotNull Player player, int slot) {
        if (slot == 12) {
            player.openInventory(new XPShopGui());
        } else if (slot == 14) {
            player.openInventory(new DamageShopGui());
        }

        return false;
    }
}