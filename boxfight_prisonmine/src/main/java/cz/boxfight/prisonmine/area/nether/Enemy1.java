package cz.boxfight.prisonmine.area.nether;

import cz.boxfight.prisonmine.area.Area;
import cz.boxfight.prisonmine.enemy.Enemy;
import de.themoep.minedown.adventure.MineDown;
import java.time.temporal.ChronoUnit;
import java.util.List;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;

public class Enemy1 extends Enemy {
    private static final List<Pos> SPAWN = List.of(new Pos(-21.5D, 59.0D, -15.0D), new Pos(-12.5D, 59.0D, -18.0D), new Pos(-22.0D, 59.0D, -23.0D), new Pos(-20.0D, 59.0D, -30.5D), new Pos(-26.0D, 59.0D, -34.5D));

    public static void init(Instance instance) {
        for (Pos pos : SPAWN) {
            Enemy1 enemy1 = new Enemy1(pos);
            enemy1.setInstance(instance);
        }
    }

    public Enemy1(Pos spawn) {
        super(Area.NETHER, EntityType.PIGLIN, MineDown.parse("&#a62140&Piglin", new String[0]), spawn, 1000, 1, 20, 1.0D);
        setItemInHand(Player.Hand.MAIN, ItemStack.of(Material.GOLDEN_SWORD));
    }

    protected void onDeath() {
        MinecraftServer.getSchedulerManager().buildTask(() -> (new Enemy1(getSpawn())).setInstance(getInstance())).delay(5L, ChronoUnit.SECONDS).schedule();
    }
}
