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

public class Enemy3 extends Enemy {
    private static final List<Pos> SPAWN = List.of(new Pos(-30.0D, 59.0D, -72.0D), new Pos(-42.5D, 59.0D, -70.5D), new Pos(-48.0D, 59.0D, -68.0D), new Pos(-51.0D, 59.0D, -61.0D), new Pos(-22.0D, 59.0D, -77.0D));

    public static void init(Instance instance) {
        for (Pos pos : SPAWN) {
            Enemy3 enemy3 = new Enemy3(pos);
            enemy3.setInstance(instance);
        }
    }

    public Enemy3(Pos spawn) {
        super(Area.NETHER, EntityType.PIGLIN, MineDown.parse("&#a62140&Piglin", new String[0]), spawn, 500, 3, 80, 4.0D);
        setItemInHand(Player.Hand.MAIN, ItemStack.of(Material.GOLDEN_SWORD));
    }

    protected void onDeath() {
        MinecraftServer.getSchedulerManager().buildTask(() -> (new Enemy3(getSpawn())).setInstance(getInstance())).delay(5L, ChronoUnit.SECONDS).schedule();
    }
}
