package cz.boxfight.prisonmine.boost;

import com.google.gson.JsonObject;
import java.time.Instant;

public record Boost(BoostType type, double multiplier, Instant end) {
    public Boost(JsonObject jsonObject) {
        this(BoostType.getById(jsonObject.get("type").getAsByte()), jsonObject.get("multiplier").getAsDouble(), Instant.parse(jsonObject.get("end").getAsString()));
    }

    public Boost(BoostType type, double multiplier, Instant end) {
        this.type = type;
        this.multiplier = multiplier;
        this.end = end;
    }

    public boolean isActive() {
        return Instant.now().isBefore(this.end);
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", this.type.getId());
        jsonObject.addProperty("multiplier", this.multiplier());
        jsonObject.addProperty("end", this.end.toString());
        return jsonObject;
    }

    public BoostType type() {
        return this.type;
    }

    public double multiplier() {
        return this.multiplier;
    }

    public Instant end() {
        return this.end;
    }
}