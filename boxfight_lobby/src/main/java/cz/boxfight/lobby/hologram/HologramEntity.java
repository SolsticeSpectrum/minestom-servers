package cz.boxfight.lobby.hologram;

import java.util.Objects;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;

public class HologramEntity extends LivingEntity {
    public HologramEntity(Instance instance, Point spawnPosition, Component displayName, Predicate<Player> viewCondition) {
        this(instance, spawnPosition, displayName);
        if (viewCondition != null) {
            this.updateViewableRule(viewCondition);
        }

    }

    public HologramEntity(Instance instance, Point spawnPosition, Component displayName) {
        super(EntityType.ARMOR_STAND);
        this.setNoGravity(true);
        this.setInvisible(true);
        this.setInstance(instance);
        this.teleport(new Pos(spawnPosition));
        if (displayName != null) {
            this.setCustomName(displayName);
        }

        this.setCustomNameVisible(displayName != null);
    }

    public void setContent(Component component) {
        if (component != null) {
            this.setCustomName(component);
        }

        this.setCustomNameVisible(component != null);
    }

    public void setViewCondition(Predicate<Player> viewCondition) {
        this.updateViewableRule((Predicate<Player>)Objects.requireNonNullElseGet(viewCondition, () -> {
            return (player) -> {
                return true;
            };
        }));
    }
}