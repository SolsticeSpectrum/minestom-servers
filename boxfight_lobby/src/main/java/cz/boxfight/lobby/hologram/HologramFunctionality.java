package cz.boxfight.lobby.hologram;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.Player;
import net.minestom.server.event.Event;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;

public class HologramFunctionality {
    List<HologramEntity> holograms = new ArrayList();

    public HologramFunctionality() {
    }

    public void enable(EventNode<Event> eventNode) {
        eventNode.addListener(PlayerDisconnectEvent.class, (e) -> {
            Entity entity;
            for(Iterator var1 = ((List)EntityNames.map.getOrDefault(e.getEntity(), List.of())).iterator(); var1.hasNext(); entity.remove()) {
                entity = (Entity)var1.next();
                if (entity.getVehicle() != null) {
                    entity.getVehicle().removePassenger(entity);
                }
            }

            EntityNames.map.remove(e.getPlayer());
        });
        eventNode.addListener(PlayerSpawnEvent.class, (e) -> {
            Player player = e.getPlayer();
            Iterator var3 = ((List)EntityNames.map.getOrDefault(e.getEntity(), List.of())).iterator();

            while(var3.hasNext()) {
                Entity entity = (Entity)var3.next();
                entity.remove();
            }

            var3 = this.holograms.iterator();

            while(var3.hasNext()) {
                HologramEntity hologram = (HologramEntity)var3.next();
                hologram.addViewer(player);
            }

            EntityNames.setNameTag(e.getEntity(), Component.text(player.getUsername(), Style.style().build()), e.getPlayer().getInstance());
        });
    }
}