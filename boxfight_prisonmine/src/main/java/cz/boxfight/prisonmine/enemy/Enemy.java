package cz.boxfight.prisonmine.enemy;

import cz.boxfight.prisonmine.PrisonMine;
import cz.boxfight.prisonmine.area.Area;
import cz.boxfight.prisonmine.boost.Boost;
import cz.boxfight.prisonmine.boost.BoostType;
import cz.boxfight.prisonmine.itemhandler.ItemHandler;
import cz.boxfight.prisonmine.playerdata.PlayerData;
import cz.boxfight.prisonmine.weapon.Weapon;
import de.themoep.minedown.adventure.MineDown;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.MinecraftServer;
import net.minestom.server.attribute.Attribute;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.ai.EntityAIGroup;
import net.minestom.server.entity.ai.EntityAIGroupBuilder;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.goal.MeleeAttackGoal;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.event.EventNode;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.event.trait.EntityEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class Enemy extends EntityCreature {
    private final Area area;
    private Component name;
    private final Pos spawn;
    private final int attackDelay;
    private final int level;
    private final double damage;
    private final TargetSelector targetSelector = new TargetSelector(this) {
        @Nullable
        public Entity findTarget() {
            Pos pos = Enemy.this.getPosition();
            Objects.requireNonNull(Player.class);
            return ((Instance)Objects.<Instance>requireNonNull(Enemy.this.getInstance())).getNearbyEntities((Point)pos, 10.0D).stream().filter(Player.class::isInstance)
                    .filter(player -> Enemy.this.area.equals(PrisonMine.getInstance().getItemHandler().getLastArea(player.getUuid())))
                    .min(Comparator.comparingDouble(value -> pos.distance((Point)value.getPosition())))
                    .orElse(null);
        }
    };
    private final EntityAIGroup aiGroup;

    public static void events(EventNode<EntityEvent> eventNode) {
        eventNode.addListener(EntityAttackEvent.class, new Consumer<EntityAttackEvent>() {
            private final Set<UUID> blocked = new HashSet();

            public void accept(EntityAttackEvent e) {
                Entity var4 = e.getEntity();
                if (var4 instanceof Player player) {
                    var4 = e.getTarget();
                    if (var4 instanceof Enemy enemy) {
                        if (this.blocked.contains(player.getUuid())) {
                            return;
                        }

                        this.blocked.add(player.getUuid());
                        MinecraftServer.getSchedulerManager().buildTask(() -> {
                            this.blocked.remove(player.getUuid());
                        }).delay(500L, ChronoUnit.MILLIS).schedule();
                        ItemStack itemStack = player.getInventory().getItemInMainHand();
                        Area areaType = Weapon.getAreaType(itemStack);
                        if (!enemy.getArea().equals(areaType)) {
                            return;
                        }

                        int level = Weapon.getLevel(itemStack);
                        if (level == 0) {
                            return;
                        }

                        PlayerData playerData = (PlayerData)PrisonMine.getInstance().getItemHandler().getPlayerDataMap().get(player.getUuid());
                        float damage = (float)(Math.pow((double)level, 2.0) / Math.sqrt((double)level));
                        if (playerData != null) {
                            Iterator var9 = playerData.getBoostList().iterator();

                            while(var9.hasNext()) {
                                Boost boost = (Boost)var9.next();
                                if (boost.type() == BoostType.DAMAGE) {
                                    damage = (float)((double)damage * boost.multiplier());
                                }
                            }
                        }

                        enemy.damage(player, damage);
                    }
                }

            }
        });
    }

    public Enemy(Area area, @NotNull EntityType entityType, Component name, final Pos spawn, int attackDelay, int level, int health, double damage) {
        super(entityType);
        this.area = area;
        this.name = name;
        this.spawn = spawn;
        this.attackDelay = attackDelay;
        this.level = level;
        this.damage = damage;
        this.getAttribute(Attribute.MAX_HEALTH).setBaseValue((float)health);
        this.setHealth((float)health);
        this.aiGroup = (new EntityAIGroupBuilder()).addTargetSelector(this.targetSelector).addGoalSelector(new GoalSelector(this) {
            public boolean shouldStart() {
                return Enemy.this.targetSelector.findTarget() == null;
            }

            public void start() {
                this.getEntityCreature().getNavigator().setPathTo(spawn);
            }

            public void tick(long time) {
            }

            public boolean shouldEnd() {
                return Enemy.this.targetSelector.findTarget() != null;
            }

            public void end() {
                this.getEntityCreature().getNavigator().setPathTo((Point)null);
            }
        }).addGoalSelector(new MeleeAttackGoal(this, 1.0, this.attackDelay, ChronoUnit.MILLIS)).build();
        this.updateName();
    }

    public CompletableFuture<Void> setInstance(@NotNull Instance instance, @NotNull Pos spawnPosition) {
        CompletableFuture<Void> future = super.setInstance(instance, this.spawn);
        future.thenAccept((unused) -> {
            this.addAIGroup(this.aiGroup);
        });
        return future;
    }

    public void damage(Player player, float damage) {
        if (this.getHealth() - damage <= 0.0F) {
            this.kill(player);
        } else {
            this.setVelocity(player.getPosition().asVec().sub(this.getPosition()).normalize().mul(-2.5));
            this.damage(DamageType.fromPlayer(player), damage);
            this.updateName();
        }
    }

    public void kill(Player player) {
        this.isDead = true;
        this.kill();
        this.onDeath();
        player.setHealth(player.getHealth() + this.getAttributeValue(Attribute.MAX_HEALTH) / 4.0F);
        ItemHandler itemHandler = PrisonMine.getInstance().getItemHandler();
        PlayerData playerData = (PlayerData)itemHandler.getPlayerDataMap().get(player.getUuid());
        if (playerData != null) {
            int xp = ThreadLocalRandom.current().nextInt(5, 20) * this.level;
            int money = ThreadLocalRandom.current().nextInt(2, 10) * this.level;
            Iterator var6 = playerData.getBoostList().iterator();

            while(var6.hasNext()) {
                Boost boost = (Boost)var6.next();
                if (boost.type() == BoostType.XP) {
                    xp = (int)((double)xp * boost.multiplier());
                }
            }

            player.sendMessage(MineDown.parse("&#d63c31&☠ &#ba9997&You got &#66bd55&" + xp + " XP&#ba9997& and &#c7c748&" + money + " coins &#ba9997&for killing the enemy!", new String[0]));
            playerData.getXp().addAndGet((long)xp);
            playerData.getMoney().addAndGet((long)money);
            playerData.getLevel(this.area).addXp(xp, player);
            itemHandler.refresh(player);
        }

    }

    public Area getArea() {
        return this.area;
    }

    public Component getName() {
        return this.name;
    }

    public void setName(Component name) {
        this.name = name;
    }

    public void updateName() {
        Component component = this.name.append((Component)MineDown.parse(" &#d43939&" + (int)this.getHealth() + "❤ &7(Level: " + this.level + ")", new String[0]).decorations(Set.of(TextDecoration.values()), false));
        this.setCustomNameVisible(true);
        this.setCustomName(component);
    }

    public void attack(@NotNull Entity target, boolean swingHand) {
        if (!this.isDead) {
            if (target instanceof Player) {
                Player player = (Player)target;
                player.damage(DamageType.fromEntity(this), (float)this.damage);
                player.setVelocity(this.getPosition().asVec().sub(player.getPosition()).normalize().mul(-2.5).withY(7.0));
                player.setSprinting(false);
                this.swingMainHand();
                this.addViewer(player);
            }

        }
    }

    public Pos getSpawn() {
        return this.spawn;
    }

    protected abstract void onDeath();
}