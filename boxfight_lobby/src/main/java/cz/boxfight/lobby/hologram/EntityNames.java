package cz.boxfight.lobby.hologram;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.minestom.server.entity.metadata.other.SlimeMeta;
import net.minestom.server.instance.Instance;

public class EntityNames {
    public static Map<Entity, List<Entity>> map = new HashMap();

    public EntityNames() {
    }

    public static void setNameTag(Entity onto, Component displayName, Instance instance) {
        CreateEntity slime = new CreateEntity(EntityType.SLIME, onto);
        CreateEntity armorStand = new CreateEntity(EntityType.ARMOR_STAND, onto);
        SlimeMeta slimeMeta = (SlimeMeta)slime.getEntityMeta();
        ArmorStandMeta armorStandMeta = (ArmorStandMeta)armorStand.getEntityMeta();
        slimeMeta.setSize(1);
        slime.setInvisible(true);
        slime.setCustomNameVisible(false);
        armorStand.setInvisible(true);
        armorStand.setCustomNameVisible(true);
        armorStand.setCustomName(displayName);
        armorStandMeta.setSmall(true);
        armorStandMeta.setMarker(true);
        armorStand.setInstance(instance);
        slime.setInstance(instance);
        onto.addPassenger(slime);
        slime.addPassenger(armorStand);
        map.put(onto, List.of(armorStand, slime));
    }
}