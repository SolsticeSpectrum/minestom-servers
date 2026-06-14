package cz.boxfight.lobby;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import cz.boxfight.lobby.npc.NPC;
import de.themoep.minedown.adventure.MineDown;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.PlayerSkin;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.event.GlobalEventHandler;
import net.minestom.server.event.entity.EntityDamageEvent;
import net.minestom.server.event.player.*;
import net.minestom.server.extras.velocity.VelocityProxy;
import net.minestom.server.instance.AnvilLoader;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.client.play.ClientPluginMessagePacket;
import net.minestom.server.network.packet.server.play.PlayerListHeaderAndFooterPacket;
import net.minestom.server.network.packet.server.play.PluginMessagePacket;
import net.minestom.server.world.DimensionType;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class LobbyServer {

    public static void main(String[] args) {
        new LobbyServer();
    }

    private interface NPCCreator {
        NPC create(Instance instance);
    }

    private final List<NPCCreator> npcs = List.of(
            instance -> new NPC(instance, new Pos(39.5, 104, 124.5, 0f, 0f), List.of(
                    Component.text("PrisonMine", Style.style(TextColor.color(52, 131, 235), TextDecoration.BOLD))
            ), PlayerSkin.fromUsername("LixCisCZ")) {
                @Override
                public void onInteract(Player player) {
                    try {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        DataOutputStream dos = new DataOutputStream(baos);
                        dos.writeUTF("Connect");
                        dos.writeUTF("prisonmine");
                        player.sendPacket(new PluginMessagePacket("BungeeCord", baos.toByteArray()));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            },
            instance -> new NPC(instance, new Pos(35.5, 104, 124.5, 0f, 0f), List.of(
                    Component.text("BoxFight", Style.style(TextColor.color(52, 131, 235), TextDecoration.BOLD))
            ), PlayerSkin.fromUsername("Grds")) {
                @Override
                public void onInteract(Player player) {
                    try {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        DataOutputStream dos = new DataOutputStream(baos);
                        dos.writeUTF("Connect");
                        dos.writeUTF("boxfight");
                        player.sendPacket(new PluginMessagePacket("BungeeCord", baos.toByteArray()));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            },
            instance -> new NPC(instance, new Pos(37.5, 104, 124.5, 0f, 0f), List.of(
                    Component.text("CrystalPVP", Style.style(TextColor.color(52, 131, 235), TextDecoration.BOLD))
            ), PlayerSkin.fromUsername("Pucardo")) {
                @Override
                public void onInteract(Player player) {
                    try {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        DataOutputStream dos = new DataOutputStream(baos);
                        dos.writeUTF("Connect");
                        dos.writeUTF("crystalpvp");
                        player.sendPacket(new PluginMessagePacket("BungeeCord", baos.toByteArray()));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
    );

    private final Set<UUID> notLoggedInPlayers = new HashSet<>();
    private final Instance instance;
    private final Pos spawnPoint = new Pos(37.5, 104, 131.5, 180, 0);

    public LobbyServer() {
        MinecraftServer minecraftServer = MinecraftServer.init();
        minecraftServer.start("0.0.0.0", 44630);

        this.instance = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD, new AnvilLoader("world"));

        for (NPCCreator npc : npcs) {
            npc.create(instance);
        }

        GlobalEventHandler geh = MinecraftServer.getGlobalEventHandler();

        VelocityProxy.enable("HHstFH6erGng");

        geh.addListener(PlayerLoginEvent.class, e -> {
            notLoggedInPlayers.add(e.getPlayer().getUuid());
            e.setSpawningInstance(this.instance);
            Player player = e.getPlayer();
            player.setRespawnPoint(spawnPoint);
            updateTabList();
        });

        geh.addListener(PlayerDisconnectEvent.class, e -> {
            updateTabList();
        });

        geh.addListener(EntityDamageEvent.class, e -> {
            e.setCancelled(true);
            if (e.getDamageType().equals(DamageType.VOID)) {
                e.getEntity().teleport(spawnPoint);
            }
        });

        geh.addListener(PlayerMoveEvent.class, e -> {
            if (!notLoggedInPlayers.contains(e.getPlayer().getUuid())) return;
            e.setCancelled(true);
            e.setNewPosition(spawnPoint);
        });

        geh.addListener(PlayerEntityInteractEvent.class, e -> {
            if (e.getTarget() instanceof NPC npc) {
                npc.createInteraction(e.getPlayer());
            }
        });

        geh.addListener(PlayerBlockBreakEvent.class, e -> e.setCancelled(true));

        geh.addListener(PlayerBlockPlaceEvent.class, e -> e.setCancelled(true));

        geh.addListener(PlayerChatEvent.class, e -> e.setCancelled(true));

        MinecraftServer.getPacketListenerManager().setListener(ClientPluginMessagePacket.class, (packet, player) -> {
            if (!packet.channel().equals("librepremium:login")) return;
            JsonObject jsonObject = JsonParser.parseString(new String(packet.data())).getAsJsonObject();
            UUID uuid = UUID.fromString(jsonObject.get("uuid").getAsString());
            notLoggedInPlayers.remove(uuid);
        });
    }

    private void updateTabList() {
        MinecraftServer.getSchedulerManager().buildTask(() -> {
            for (Player player : instance.getPlayers()) {
                updateTabList(player);
            }
        }).delay(500, ChronoUnit.MILLIS).schedule();
    }

    private void updateTabList(Player player) {

        Component header = MineDown.parse("\n&#4ea9ed-#2e90d9&&lBoxFightCZ\n&#9bc1de&&nmc.boxfightcz.eu\n&7&n                                            \n");
        Component footer = MineDown.parse("&#5d9ecf&"+ instance.getPlayers().size() +"/500\n&7&n                                            \n\n&8❚ &#b9bfc4&Discord &f⇒ &#3b70a3&discord.gg/N4cfKzmZPb &8❚ &#b9bfc4&TikTok &f⇒ &#3b70a3&@BoxFightCZ &8❚\n");

        PlayerListHeaderAndFooterPacket packet = new PlayerListHeaderAndFooterPacket(header, footer);
        player.sendPacket(packet);

    }

}
