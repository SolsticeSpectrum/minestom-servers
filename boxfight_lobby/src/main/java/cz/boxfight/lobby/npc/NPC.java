package cz.boxfight.lobby.npc;

import cz.boxfight.lobby.hologram.Hologram;
import cz.boxfight.lobby.hologram.HologramFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.PlayerSkin;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.PlayerInfoPacket;
import net.minestom.server.network.packet.server.play.TeamsPacket;
import net.minestom.server.network.packet.server.play.PlayerInfoPacket.Action;
import net.minestom.server.network.packet.server.play.TeamsPacket.CollisionRule;
import net.minestom.server.network.packet.server.play.TeamsPacket.NameTagVisibility;
import net.minestom.server.scoreboard.Team;
import net.minestom.server.scoreboard.TeamBuilder;
import org.jetbrains.annotations.NotNull;

public abstract class NPC extends LivingEntity {
    private static Team npcTeam;
    private static final List<UUID> hasTeamLoaded = new ArrayList();
    private final Set<UUID> cooldown;
    private PlayerSkin playerSkin;
    private final Hologram hologram;

    public static void init() {
        npcTeam = (new TeamBuilder("npc", MinecraftServer.getTeamManager())).nameTagVisibility(NameTagVisibility.NEVER).collisionRule(CollisionRule.NEVER).build();
        MinecraftServer.getGlobalEventHandler().addListener(PlayerDisconnectEvent.class, (e) -> {
            hasTeamLoaded.remove(e.getPlayer().getUuid());
        });
    }

    public NPC(Instance instance, Pos spawnPoint, List<Component> hologram, PlayerSkin skin) throws NullPointerException {
        this(instance, spawnPoint, hologram);
        this.playerSkin = skin;
    }

    public NPC(Instance instance, Pos spawnPoint, List<Component> hologram) throws NullPointerException {
        super(EntityType.PLAYER, UUID.randomUUID());
        this.cooldown = new HashSet();
        if (npcTeam == null) {
            init();
        }

        this.setInstance(instance);

        try {
            instance.loadChunk(spawnPoint).get();
        } catch (ExecutionException | InterruptedException var5) {
            var5.printStackTrace();
        }

        this.teleport(spawnPoint);
        this.hologram = new Hologram(this.getInstance(), this.getPosition().add(0.0, -0.27, 0.0), 0.27, HologramFormat.FROM_BOTTOM, hologram);
    }

    public void updateNewViewer(@NotNull Player player) {
        PlayerInfoPacket.AddPlayer.Property prop = new PlayerInfoPacket.AddPlayer.Property("textures", this.playerSkin.textures(), this.playerSkin.signature());
        PlayerInfoPacket.AddPlayer addPlayerData = new PlayerInfoPacket.AddPlayer(this.getUuid(), this.getUuid().toString().substring(0, 16), List.of(prop), GameMode.SURVIVAL, 0, Component.text("NPC", TextColor.color(82, 82, 82)));
        PlayerInfoPacket packet = new PlayerInfoPacket(Action.ADD_PLAYER, addPlayerData);
        player.sendPacket(packet);
        super.updateNewViewer(player);
        if (!hasTeamLoaded.contains(player.getUuid())) {
            player.sendPacket(npcTeam.createTeamsCreationPacket());
            hasTeamLoaded.add(player.getUuid());
        }

        TeamsPacket.AddEntitiesToTeamAction teamsPacket = new TeamsPacket.AddEntitiesToTeamAction(List.of(this.getUuid().toString().substring(0, 16)));
        player.sendPacket(new TeamsPacket(npcTeam.getTeamName(), teamsPacket));
        MinecraftServer.getSchedulerManager().buildTask(() -> {
            PlayerInfoPacket packet1 = new PlayerInfoPacket(Action.REMOVE_PLAYER, List.of(new PlayerInfoPacket.RemovePlayer(this.getUuid())));
            player.sendPacket(packet1);
        }).delay(5L, TimeUnit.SECONDS.toChronoUnit()).schedule();
    }

    public PlayerSkin getSkin() {
        return this.playerSkin;
    }

    public Hologram getHologram() {
        return this.hologram;
    }

    public void createInteraction(Player player) {
        if (!this.cooldown.contains(player.getUuid())) {
            this.cooldown.add(player.getUuid());
            MinecraftServer.getSchedulerManager().buildTask(() -> {
                this.cooldown.remove(player.getUuid());
            }).delay(1L, TimeUnit.SECONDS.toChronoUnit()).schedule();
            this.onInteract(player);
        }
    }

    protected abstract void onInteract(Player var1);
}