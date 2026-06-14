package cz.boxfight.prisonmine.playerdata;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import cz.boxfight.prisonmine.area.Area;
import cz.boxfight.prisonmine.boost.Boost;
import de.themoep.minedown.adventure.MineDown;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import net.minestom.server.advancements.FrameType;
import net.minestom.server.advancements.notifications.Notification;
import net.minestom.server.advancements.notifications.NotificationCenter;
import net.minestom.server.entity.Player;
import net.minestom.server.item.Material;

public class PlayerData {
    private final AtomicLong money;
    private final AtomicLong xp;
    private final Map<Area, LevelData> weaponLevels = new HashMap();
    private final AtomicReference<List<Boost>> boosts = new AtomicReference(new LinkedList());

    public PlayerData(JsonObject jsonObject) {
        JsonObject levels = jsonObject.get("levels").getAsJsonObject();
        for (String s : levels.keySet())
            this.weaponLevels.put(Area.getById(Byte.parseByte(s)), new LevelData(levels.get(s).getAsJsonObject()));
        this.money = new AtomicLong(jsonObject.get("money").getAsLong());
        this.xp = new AtomicLong(jsonObject.get("xp").getAsLong());
        this.boosts.updateAndGet(b -> {
            JsonArray jsonArray = jsonObject.get("boosts").getAsJsonArray();
            for (JsonElement jsonElement : jsonArray)
                b.add(new Boost(jsonElement.getAsJsonObject()));
            return b;
        });
    }

    public PlayerData() {
        this.money = new AtomicLong(0L);
        this.xp = new AtomicLong(0L);
    }

    public LevelData getLevel(Area area) {
        return (LevelData)this.weaponLevels.computeIfAbsent(area, (a) -> {
            return new LevelData();
        });
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        JsonObject levels = new JsonObject();
        Iterator var3 = this.weaponLevels.entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<Area, LevelData> entry = (Map.Entry)var3.next();
            levels.add(String.valueOf(((Area)entry.getKey()).getId()), ((LevelData)entry.getValue()).toJson());
        }

        jsonObject.add("levels", levels);
        jsonObject.addProperty("money", this.money.get());
        jsonObject.addProperty("xp", this.xp.get());
        JsonArray jsonBoosts = new JsonArray();
        Iterator var7 = ((List)this.boosts.get()).iterator();

        while(var7.hasNext()) {
            Boost boost = (Boost)var7.next();
            jsonBoosts.add(boost.toJson());
        }

        jsonObject.add("boosts", jsonBoosts);
        return jsonObject;
    }

    public AtomicLong getMoney() {
        return this.money;
    }

    public AtomicLong getXp() {
        return this.xp;
    }

    public AtomicReference<List<Boost>> getBoosts() {
        return this.boosts;
    }

    public List<Boost> getBoostList() {
        return (List)this.boosts.updateAndGet((boosts) -> {
            boosts.removeIf((b) -> {
                return !b.isActive();
            });
            return boosts;
        });
    }

    public static class LevelData {
        private int level;
        private int xpToLevelUp;

        public static int killsToLevelUpForLevel(int level) {
            return (int)(Math.pow((double)level, 2.0) + (double)(level * 2)) * 10;
        }

        public LevelData(int level, int xpToLevelUp) {
            this.level = level;
            this.xpToLevelUp = xpToLevelUp;
        }

        public LevelData(int level) {
            this(level, killsToLevelUpForLevel(level));
        }

        public LevelData() {
            this(1);
        }

        public LevelData(JsonObject jsonObject) {
            this(jsonObject.get("level").getAsInt(), jsonObject.get("xpToLevelUp").getAsInt());
        }

        public int getLevel() {
            return this.level;
        }

        public void setLevel(int level) {
            this.level = level;
            this.xpToLevelUp = killsToLevelUpForLevel(level);
        }

        public int getXpToLevelUp() {
            return this.xpToLevelUp;
        }

        public void setXpToLevelUp(int xpToLevelUp) {
            this.xpToLevelUp = xpToLevelUp;
        }

        public void addXp(int xp, Player player) {
            if (this.xpToLevelUp - xp <= 0) {
                ++this.level;
                this.xpToLevelUp = killsToLevelUpForLevel(this.level) + (this.xpToLevelUp - xp);
                NotificationCenter.send(new Notification(MineDown.parse("&#53b85b&Sword upgraded to level " + this.level, new String[0]), FrameType.GOAL, Material.GOLD_INGOT), player);
            } else {
                this.xpToLevelUp -= xp;
            }

        }

        public JsonObject toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("level", this.level);
            jsonObject.addProperty("xpToLevelUp", this.xpToLevelUp);
            return jsonObject;
        }
    }
}