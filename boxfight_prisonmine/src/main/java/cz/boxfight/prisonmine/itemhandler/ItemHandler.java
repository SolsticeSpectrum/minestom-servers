package cz.boxfight.prisonmine.itemhandler;

import cz.boxfight.prisonmine.area.Area;
import cz.boxfight.prisonmine.playerdata.PlayerData;
import cz.boxfight.prisonmine.shop.Shop;
import cz.boxfight.prisonmine.storage.UserStorage;
import cz.boxfight.prisonmine.weapon.Weapon;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.event.item.ItemDropEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerHandAnimationEvent;
import net.minestom.server.event.player.PlayerLoginEvent;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.event.player.PlayerSwapItemEvent;
import net.minestom.server.event.player.PlayerUseItemEvent;
import net.minestom.server.event.trait.PlayerEvent;
import net.minestom.server.item.ItemStack;

public class ItemHandler {
    public static final Pos SPAWN = new Pos(0.5D, 62.0D, 0.5D);

    private final Map<UUID, PlayerData> playerDataMap = new HashMap<>();

    private final Map<UUID, Area> lastArea = new HashMap<>();

    public ItemHandler(EventNode<PlayerEvent> node) {
        node.addListener(PlayerSwapItemEvent.class, this::onSwapItem);
        node.addListener(ItemDropEvent.class, this::onDrop);
        node.addListener(InventoryPreClickEvent.class, this::onInventoryClick);
        node.addListener(PlayerMoveEvent.class, this::onMove);
        node.addListener(PlayerLoginEvent.class, this::onJoin);
        node.addListener(PlayerDisconnectEvent.class, this::onQuit);
        node.addListener(PlayerSpawnEvent.class, this::onInstanceSwitch);
        node.addListener(PlayerUseItemEvent.class, this::onInteract);
        node.addListener(PlayerHandAnimationEvent.class, this::onInteract);
    }

    private void setItem(Player player, ItemStack itemStack) {
        player.getInventory().setItemStack(4, itemStack);
    }

    private void trySetArea(Player player, Area area) {
        if (!area.equals(this.lastArea.get(player.getUuid()))) {
            PlayerData.LevelData levelData = ((PlayerData)this.playerDataMap.get(player.getUuid())).getLevel(area);
            setItem(player, Weapon.createWeapon(area, levelData.getLevel(), levelData.getXpToLevelUp()));
            this.lastArea.put(player.getUuid(), area);
        }
    }

    public void refresh(Player player) {
        if (this.playerDataMap.containsKey(player.getUuid())) {
            PlayerData playerData = this.playerDataMap.get(player.getUuid());
            Area area = this.lastArea.get(player.getUuid());
            if (area == null) {
                setItem(player, Shop.createShopItem(playerData.getMoney().get()));
                return;
            }
            PlayerData.LevelData levelData = playerData.getLevel(area);
            setItem(player, Weapon.createWeapon(area, levelData.getLevel(), levelData.getXpToLevelUp()));
            this.lastArea.put(player.getUuid(), area);
        }
    }

    private void onSwapItem(PlayerSwapItemEvent event) {
        event.setCancelled(true);
    }

    private void onDrop(ItemDropEvent event) {
        event.setCancelled(true);
    }

    private void onInventoryClick(InventoryPreClickEvent event) {
        event.setCancelled(true);
    }

    private double distance2D(Pos pos1, Pos pos2) {
        return pos1.withY(0.0D).distance((Point)pos2.withY(0.0D));
    }

    private void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Pos pos = event.getNewPosition();
        if (distance2D(pos, SPAWN) > 10.0D) {
            if (pos.x() > 0.0D) {
                if (pos.z() > 0.0D) {
                    trySetArea(player, Area.DESERT);
                } else {
                    trySetArea(player, Area.OVERWORLD);
                }
            } else if (pos.z() > 0.0D) {
                trySetArea(player, Area.END);
            } else {
                trySetArea(player, Area.NETHER);
            }
        } else {
            setItem(player, Shop.createShopItem(this.playerDataMap.containsKey(player.getUuid()) ? ((PlayerData)this.playerDataMap.get(player.getUuid())).getMoney().get() : 0L));
            this.lastArea.put(player.getUuid(), null);
        }
    }

    private void onJoin(PlayerLoginEvent event) {
        try {
            event.getPlayer().setRespawnPoint(SPAWN);
            PlayerData playerData = UserStorage.loadData(event.getPlayer().getUuid());
            this.playerDataMap.put(event.getPlayer().getUuid(), playerData);
        } catch (IOException e) {
            event.getPlayer().kick("Error while loading data");
            e.printStackTrace();
        }
    }

    private void onQuit(PlayerDisconnectEvent event) {
        if (this.playerDataMap.containsKey(event.getPlayer().getUuid()))
            try {
                UserStorage.saveData(event.getPlayer().getUuid(), this.playerDataMap.get(event.getPlayer().getUuid()));
            } catch (IOException e) {
                e.printStackTrace();
            }
    }

    private void onInstanceSwitch(PlayerSpawnEvent event) {
        event.getPlayer().setHeldItemSlot((byte)4);
    }

    private void onInteract(PlayerUseItemEvent event) {
        if (this.lastArea.containsKey(event.getPlayer().getUuid()) && this.lastArea.get(event.getPlayer().getUuid()) == null && event.getPlayer().getHeldSlot() == 4)
            Shop.openShop(event.getPlayer());
    }

    private void onInteract(PlayerHandAnimationEvent event) {
        if (this.lastArea.containsKey(event.getPlayer().getUuid()) && this.lastArea.get(event.getPlayer().getUuid()) == null && event.getPlayer().getHeldSlot() == 4)
            Shop.openShop(event.getPlayer());
    }

    public Map<UUID, PlayerData> getPlayerDataMap() {
        return this.playerDataMap;
    }

    public boolean hasWeapon(UUID uuid) {
        return (this.lastArea.get(uuid) != null);
    }

    public Area getLastArea(UUID uuid) {
        return this.lastArea.get(uuid);
    }
}
