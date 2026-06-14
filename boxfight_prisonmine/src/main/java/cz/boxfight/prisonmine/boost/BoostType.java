package cz.boxfight.prisonmine.boost;

import java.util.HashMap;
import java.util.Map;

public enum BoostType {
    XP(0),
    DAMAGE(1);

    private static final Map<Byte, BoostType> MAP;

    private final byte id;

    static {
        MAP = new HashMap<>();
        for (BoostType value : values())
            MAP.put(Byte.valueOf(value.getId()), value);
    }

    public static BoostType getById(byte id) {
        return MAP.get(Byte.valueOf(id));
    }

    BoostType(int id) {
        this.id = (byte)id;
    }

    public byte getId() {
        return this.id;
    }
}
