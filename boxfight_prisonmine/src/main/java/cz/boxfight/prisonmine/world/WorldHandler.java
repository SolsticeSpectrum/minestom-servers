package cz.boxfight.prisonmine.world;

import cz.boxfight.prisonmine.area.nether.Nether;
import net.minestom.server.MinecraftServer;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.player.PlayerLoginEvent;
import net.minestom.server.event.trait.PlayerEvent;
import net.minestom.server.instance.AnvilLoader;
import net.minestom.server.instance.Instance;
import net.minestom.server.utils.NamespaceID;
import net.minestom.server.world.DimensionType;

public class WorldHandler {
    private final Instance instance;

    public WorldHandler(String path, EventNode<PlayerEvent> node) {
        DimensionType dimensionType = DimensionType.builder(NamespaceID.from("prisonmine", "world")).ultrawarm(true).piglinSafe(true).skylightEnabled(true).fixedTime(6000L).ambientLight(1.0F).build();
        MinecraftServer.getDimensionTypeManager().addDimension(dimensionType);
        this.instance = MinecraftServer.getInstanceManager().createInstanceContainer(dimensionType, new AnvilLoader(path));
        Nether.init(this.instance);
        node.addListener(PlayerLoginEvent.class, this::onJoin);
    }

    private void onJoin(PlayerLoginEvent event) {
        event.setSpawningInstance(this.instance);
    }

    public Instance getInstance() {
        return this.instance;
    }
}