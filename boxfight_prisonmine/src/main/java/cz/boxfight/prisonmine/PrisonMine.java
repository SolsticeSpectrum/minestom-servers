package cz.boxfight.prisonmine;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import cz.boxfight.prisonmine.enemy.Enemy;
import cz.boxfight.prisonmine.itemhandler.ItemHandler;
import cz.boxfight.prisonmine.playerdata.PlayerData;
import cz.boxfight.prisonmine.storage.UserStorage;
import cz.boxfight.prisonmine.world.WorldHandler;
import de.themoep.minedown.adventure.MineDown;
import java.io.IOException;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.minestom.server.MinecraftServer;
import net.minestom.server.command.ConsoleSender;
import net.minestom.server.command.builder.Command;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.Player;
import net.minestom.server.event.EventFilter;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.event.player.PlayerChatEvent;
import net.minestom.server.event.player.PlayerDeathEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerLoginEvent;
import net.minestom.server.event.trait.EntityEvent;
import net.minestom.server.event.trait.PlayerEvent;
import net.minestom.server.extras.velocity.VelocityProxy;
import net.minestom.server.network.packet.client.play.ClientPluginMessagePacket;
import net.minestom.server.network.packet.server.play.PlayerListHeaderAndFooterPacket;

public class PrisonMine {
    private static PrisonMine instance;
    private final ItemHandler itemHandler;
    private final WorldHandler worldHandler;
    private final Map<String, LPData> luckPermsData = new HashMap();

    public static PrisonMine getInstance() {
        return instance;
    }

    public static void main(String[] args) {
        new PrisonMine();
    }

    private PrisonMine() {
        instance = this;
        MinecraftServer minecraftServer = MinecraftServer.init();
        minecraftServer.start("0.0.0.0", 44510);
        VelocityProxy.enable("HHstFH6erGng");
        MinecraftServer.getCommandManager().register(new StopCommand());
        GlobalEventHandler globalEventHandler = MinecraftServer.getGlobalEventHandler();
        EventNode<PlayerEvent> itemHandlerNode = EventNode.type("itemhandler", EventFilter.PLAYER);
        this.itemHandler = new ItemHandler(itemHandlerNode);
        globalEventHandler.addChild(itemHandlerNode);
        EventNode<PlayerEvent> worldHandlerNode = EventNode.type("worldhandler", EventFilter.PLAYER);
        this.worldHandler = new WorldHandler("world", worldHandlerNode);
        globalEventHandler.addChild(worldHandlerNode);
        EventNode<EntityEvent> attackHandlerNode = EventNode.type("attackhandler", EventFilter.ENTITY);
        Enemy.events(attackHandlerNode);
        globalEventHandler.addChild(attackHandlerNode);
        MinecraftServer.getPacketListenerManager().setListener(ClientPluginMessagePacket.class, (packet, player) -> {
            if (packet.channel().equals("luckperms:simple")) {
                System.out.println(packet.data());
                JsonObject jsonObject = JsonParser.parseString(new String(packet.data())).getAsJsonObject();
                String name = jsonObject.get("name").getAsString();
                LPData lpData = new LPData(jsonObject.get("prefix").getAsString(), jsonObject.get("messageColor").getAsString(), jsonObject.get("isAdmin").getAsBoolean());
                this.luckPermsData.put(name, lpData);
                Player p = MinecraftServer.getConnectionManager().getPlayer(name);
                if (p != null) {
                    p.setDisplayName(MineDown.parse(lpData.prefix + p.getUsername(), new String[0]));
                }

                if (!lpData.isAdmin()) {
                    MinecraftServer.getConnectionManager().getPlayer(name).kick("Server je v přípravě!");
                }

            }
        });
        globalEventHandler.addListener(PlayerChatEvent.class, (e) -> {
            if (!this.luckPermsData.containsKey(e.getPlayer().getUsername())) {
                e.setCancelled(true);
            } else {
                LPData lpData = (LPData)this.luckPermsData.get(e.getPlayer().getUsername());
                e.setChatFormat((playerChatEvent) -> {
                    String var10000 = lpData.prefix();
                    return MineDown.parse(var10000 + playerChatEvent.getPlayer().getUsername() + "&f: &7" + lpData.messageColor() + playerChatEvent.getMessage(), new String[0]);
                });
            }
        });
        globalEventHandler.addListener(PlayerLoginEvent.class, (e) -> {
            MinecraftServer.getSchedulerManager().buildTask(() -> {
                Iterator var2 = this.worldHandler.getInstance().getEntities().iterator();

                while(var2.hasNext()) {
                    Entity entity = (Entity)var2.next();
                    entity.addViewer(e.getPlayer());
                }

            }).delay(1L, ChronoUnit.SECONDS).schedule();
        });
        globalEventHandler.addListener(PlayerDisconnectEvent.class, (e) -> {
            this.luckPermsData.remove(e.getPlayer().getUsername());
        });
        globalEventHandler.addListener(PlayerBlockBreakEvent.class, (e) -> {
            e.setCancelled(true);
        });
        globalEventHandler.addListener(PlayerBlockPlaceEvent.class, (e) -> {
            e.setCancelled(true);
        });
        globalEventHandler.addListener(PlayerDisconnectEvent.class, (e) -> {
            this.updateTabList();
        });
        globalEventHandler.addListener(PlayerLoginEvent.class, (e) -> {
            this.updateTabList();
        });
        globalEventHandler.addListener(PlayerDeathEvent.class, (e) -> {
            e.getPlayer().respawn();
            PlayerData playerData = (PlayerData)this.itemHandler.getPlayerDataMap().get(e.getPlayer().getUuid());
            if (playerData != null) {
                playerData.getXp().updateAndGet((operand) -> {
                    e.getPlayer().sendMessage(MineDown.parse("&#eb4034&You lost &#66bd55&" + operand / 10L + " XP&#eb4034&!", new String[0]));
                    return operand - operand / 10L;
                });
            }

            e.setChatMessage((Component)null);
        });
        globalEventHandler.addListener(PlayerLoginEvent.class, (e) -> {
            e.getPlayer().setEnableRespawnScreen(false);
        });
        MinecraftServer.getSchedulerManager().buildTask(() -> {
            Iterator var1 = MinecraftServer.getConnectionManager().getOnlinePlayers().iterator();

            while(var1.hasNext()) {
                Player onlinePlayer = (Player)var1.next();
                if (this.itemHandler.getPlayerDataMap().containsKey(onlinePlayer.getUuid())) {
                    PlayerData playerData = (PlayerData)this.itemHandler.getPlayerDataMap().get(onlinePlayer.getUuid());
                    long coins = playerData.getMoney().get();
                    onlinePlayer.sendActionBar(MineDown.parse("&#d6d678&Coins: &#c7c748&" + coins, new String[0]));
                    onlinePlayer.setLevel((int)playerData.getXp().get() / 1000);
                    onlinePlayer.setExp((float)(playerData.getXp().get() % 1000L) / 1000.0F);
                }
            }

        }).repeat(Duration.ofMillis(500L)).schedule();
    }

    public ItemHandler getItemHandler() {
        return this.itemHandler;
    }

    public WorldHandler getWorldHandler() {
        return this.worldHandler;
    }

    private void updateTabList() {
        MinecraftServer.getSchedulerManager().buildTask(() -> {
            Iterator var1 = MinecraftServer.getConnectionManager().getOnlinePlayers().iterator();

            while(var1.hasNext()) {
                Player player = (Player)var1.next();
                this.updateTabList(player);
            }

        }).delay(500L, ChronoUnit.MILLIS).schedule();
    }

    private void updateTabList(Player player) {
        Component header = MineDown.parse("\n&#4ea9ed-#2e90d9&&lBoxFightCZ\n&#9bc1de&&nmc.boxfightcz.eu\n&7&n                                            \n", new String[0]);
        Component footer = MineDown.parse("&#5d9ecf&" + MinecraftServer.getConnectionManager().getOnlinePlayers().size() + "/500\n&7&n                                            \n\n&8❚ &#b9bfc4&Discord &f⇒ &#3b70a3&discord.gg/N4cfKzmZPb &8❚ &#b9bfc4&TikTok &f⇒ &#3b70a3&@BoxFightCZ &8❚\n", new String[0]);
        PlayerListHeaderAndFooterPacket packet = new PlayerListHeaderAndFooterPacket(header, footer);
        player.sendPacket(packet);
    }

    public static class StopCommand extends Command {
        public StopCommand() {
            super("stop");
            this.setDefaultExecutor((sender, context) -> {
                if (sender instanceof ConsoleSender) {
                    Map<UUID, PlayerData> data = PrisonMine.getInstance().itemHandler.getPlayerDataMap();
                    Iterator var3 = MinecraftServer.getConnectionManager().getOnlinePlayers().iterator();

                    while(var3.hasNext()) {
                        Player onlinePlayer = (Player)var3.next();
                        UUID uuid = onlinePlayer.getUuid();
                        if (data.containsKey(uuid)) {
                            try {
                                UserStorage.saveData(uuid, (PlayerData)data.get(uuid));
                            } catch (IOException var7) {
                                throw new RuntimeException(var7);
                            }
                        }
                    }

                    MinecraftServer.stopCleanly();
                }

            });
        }
    }

    private static record LPData(String prefix, String messageColor, boolean isAdmin) {
        private LPData(String prefix, String messageColor, boolean isAdmin) {
            this.prefix = prefix;
            this.messageColor = messageColor;
            this.isAdmin = isAdmin;
        }

        public String prefix() {
            return this.prefix;
        }

        public String messageColor() {
            return this.messageColor;
        }

        public boolean isAdmin() {
            return this.isAdmin;
        }
    }
}
