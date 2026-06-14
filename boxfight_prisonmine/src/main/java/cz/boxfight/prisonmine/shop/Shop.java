package cz.boxfight.prisonmine.shop;

import cz.boxfight.prisonmine.shop.gui.ShopGui;
import de.themoep.minedown.adventure.MineDown;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.entity.Player;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;

public class Shop {
    public Shop() {
    }

    public static ItemStack createShopItem(long coins) {
        return ItemStack.of(Material.CHEST).withDisplayName(MineDown.parse("&6&lBooster Shop &7(Coins: " + coins + ")", new String[0]).decoration(TextDecoration.ITALIC, false));
    }

    public static void openShop(Player player) {
        player.openInventory(new ShopGui());
    }
}