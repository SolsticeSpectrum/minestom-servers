package cz.boxfight.prisonmine.shop.gui.xp;

import cz.boxfight.prisonmine.PrisonMine;
import cz.boxfight.prisonmine.boost.Boost;
import cz.boxfight.prisonmine.boost.BoostType;
import cz.boxfight.prisonmine.playerdata.PlayerData;
import cz.boxfight.prisonmine.shop.Shop;
import de.themoep.minedown.adventure.MineDown;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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

public class XPShopGui extends Inventory {
    public XPShopGui() {
        super(InventoryType.CHEST_3_ROW, MineDown.parse("&8&lXP BOOST SHOP", new String[0]));
        this.setItemStack(11, ItemStack.of(Material.EXPERIENCE_BOTTLE).withDisplayName(MineDown.parse("&#66bd55&&lXP Boost &71.5x", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&#b3b3ab&Price: &#c7c748&1000 coins", new String[0]).decoration(TextDecoration.ITALIC, false), MineDown.parse("&#b3b3ab&Duration: &#49b364&1 hour", new String[0]).decoration(TextDecoration.ITALIC, false), Component.empty(), MineDown.parse("&#a6a6a6&Click to buy", new String[0]).decoration(TextDecoration.ITALIC, false))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.hideFlag(ItemHideFlag.values());
        }));
        this.setItemStack(12, ItemStack.of(Material.EXPERIENCE_BOTTLE).withDisplayName(MineDown.parse("&#66bd55&&lXP Boost &71.5x", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&#b3b3ab&Price: &#5c5c5c&&m2000&r &#c7c748&1800 coins", new String[0]).decoration(TextDecoration.ITALIC, false), MineDown.parse("&#b3b3ab&Duration: &#49b364&2 hours", new String[0]).decoration(TextDecoration.ITALIC, false), Component.empty(), MineDown.parse("&#a6a6a6&Click to buy", new String[0]).decoration(TextDecoration.ITALIC, false))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.hideFlag(ItemHideFlag.values());
        }));
        this.setItemStack(13, ItemStack.of(Material.EXPERIENCE_BOTTLE).withDisplayName(MineDown.parse("&#66bd55&&lXP Boost &72x", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&#b3b3ab&Price: &#c7c748&3000 coins", new String[0]).decoration(TextDecoration.ITALIC, false), MineDown.parse("&#b3b3ab&Duration: &#49b364&1 hour", new String[0]).decoration(TextDecoration.ITALIC, false), Component.empty(), MineDown.parse("&#a6a6a6&Click to buy", new String[0]).decoration(TextDecoration.ITALIC, false))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.hideFlag(ItemHideFlag.values());
        }));
        this.setItemStack(14, ItemStack.of(Material.EXPERIENCE_BOTTLE).withDisplayName(MineDown.parse("&#66bd55&&lXP Boost &72x", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&#b3b3ab&Price: &#5c5c5c&&m6000&r &#c7c748&5600 coins", new String[0]).decoration(TextDecoration.ITALIC, false), MineDown.parse("&#b3b3ab&Duration: &#49b364&2 hours", new String[0]).decoration(TextDecoration.ITALIC, false), Component.empty(), MineDown.parse("&#a6a6a6&Click to buy", new String[0]).decoration(TextDecoration.ITALIC, false))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.hideFlag(ItemHideFlag.values());
        }));
        this.setItemStack(15, ItemStack.of(Material.EXPERIENCE_BOTTLE).withDisplayName(MineDown.parse("&#66bd55&&lXP Boost &72.5x", new String[0]).decoration(TextDecoration.ITALIC, false)).withLore(List.of(MineDown.parse("&#b3b3ab&Price: &#c7c748&4000 coins", new String[0]).decoration(TextDecoration.ITALIC, false), MineDown.parse("&#b3b3ab&Duration: &#49b364&1 hour", new String[0]).decoration(TextDecoration.ITALIC, false), Component.empty(), MineDown.parse("&#a6a6a6&Click to buy", new String[0]).decoration(TextDecoration.ITALIC, false))).withMeta((itemMetaBuilder) -> {
            return itemMetaBuilder.hideFlag(ItemHideFlag.values());
        }));
        this.setItemStack(22, ItemStack.of(Material.ARROW).withDisplayName(MineDown.parse("&#e63737&Back", new String[0]).decoration(TextDecoration.ITALIC, false)));
    }

    private void buy(Player player, double multiplier, int hours, int price) {
        PlayerData playerData = (PlayerData)PrisonMine.getInstance().getItemHandler().getPlayerDataMap().get(player.getUuid());
        if (playerData != null) {
            playerData.getMoney().updateAndGet((operand) -> {
                if (operand < (long)price) {
                    player.sendMessage(MineDown.parse("&#e63737&You don't have enough money!", new String[0]));
                    return operand;
                } else {
                    playerData.getBoosts().updateAndGet((boosts) -> {
                        boosts.add(new Boost(BoostType.XP, multiplier, Instant.now().plus((long)hours, ChronoUnit.HOURS)));
                        player.sendMessage(MineDown.parse("&#c7c748&You have bought an &#66bd55&XP boost &#c7c748&with &7multiplier " + multiplier + " &#c7c748&for &#49b364&" + hours + " hours&#c7c748&!", new String[0]));
                        return boosts;
                    });
                    return operand - (long)price;
                }
            });
            player.closeInventory();
        }

    }

    public boolean leftClick(@NotNull Player player, int slot) {
        switch (slot) {
            case 11:
                this.buy(player, 1.5, 1, 1000);
                break;
            case 12:
                this.buy(player, 1.5, 2, 1800);
                break;
            case 13:
                this.buy(player, 2.0, 1, 3000);
                break;
            case 14:
                this.buy(player, 2.0, 2, 5600);
                break;
            case 15:
                this.buy(player, 2.5, 1, 4000);
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            default:
                break;
            case 22:
                Shop.openShop(player);
        }

        return false;
    }
}