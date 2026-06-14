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

public class Enemy2 extends Enemy {
    private static final List<Pos> SPAWN = List.of(new Pos(-34.5D, 66.0D, -46.5D), new Pos(-27.5D, 66.0D, -49.5D), new Pos(-21.5D, 65.0D, -51.5D), new Pos(-18.5D, 64.0D, -54.5D), new Pos(-32.5D, 64.0D, -57.5D));

    public static void init(Instance instance) {
        for (Pos pos : SPAWN) {
            Enemy2 enemy2 = new Enemy2(pos);
            enemy2.setInstance(instance);
        }
    }

    public Enemy2(Pos spawn) {
        super(Area.NETHER, EntityType.PIGLIN, MineDown.parse("&#a62140&Piglin", new String[0]), spawn, 500, 2, 40, 2.0D);
        setItemInHand(Player.Hand.MAIN, ItemStack.of(Material.GOLDEN_SWORD));
    }

    protected void onDeath() {
        MinecraftServer.getSchedulerManager().buildTask(() -> (new Enemy2(getSpawn())).setInstance(getInstance())).delay(5L, ChronoUnit.SECONDS).schedule();
    }
}
