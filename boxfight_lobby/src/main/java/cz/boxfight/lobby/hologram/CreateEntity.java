package cz.boxfight.lobby.hologram;

import java.util.function.Predicate;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CreateEntity extends Entity {
    private final Predicate<Player> canViewCondition;

    public CreateEntity(@NotNull EntityType entityType, Entity owner) {
        this(entityType, (player) -> {
            if (owner instanceof Player pOwner) {
                return !pOwner.equals(player);
            } else {
                return true;
            }
        });
    }

    public CreateEntity(@NotNull EntityType entityType, Predicate<Player> canViewCondition) {
        super(entityType);
        this.canViewCondition = canViewCondition;
    }

    public void updateNewViewer(@NotNull Player player) {
        if (this.canViewCondition.test(player)) {
            super.updateNewViewer(player);
        }

    }
}
