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

public class Enemy4 extends Enemy {
    private static final List<Pos> SPAWN = List.of(new Pos(-55.0D, 59.0D, -55.0D), new Pos(-66.0D, 59.0D, -50.0D), new Pos(-60.0D, 59.0D, -42.0D), new Pos(-70.0D, 59.0D, -36.0D), new Pos(-67.0D, 59.0D, -26.0D), new Pos(-68.0D, 59.0D, -22.0D), new Pos(-79.0D, 59.0D, -18.0D));

    public static void init(Instance instance) {
        for (Pos pos : SPAWN) {
            Enemy4 enemy4 = new Enemy4(pos);
            enemy4.setInstance(instance);
        }
    }

    public Enemy4(Pos spawn) {
        super(Area.NETHER, EntityType.PIGLIN_BRUTE, MineDown.parse("&#a62140&Piglin Brute", new String[0]), spawn, 500, 4, 160, 6.0D);
        setItemInHand(Player.Hand.MAIN, ItemStack.of(Material.NETHERITE_SWORD));
    }

    protected void onDeath() {
        MinecraftServer.getSchedulerManager().buildTask(() -> (new Enemy4(getSpawn())).setInstance(getInstance())).delay(5L, ChronoUnit.SECONDS).schedule();
    }
}
