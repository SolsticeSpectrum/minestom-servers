package cz.boxfight.prisonmine.area;

import java.util.HashMap;
import java.util.Map;

public enum Area {
    OVERWORLD(0),
    DESERT(1),
    NETHER(2),
    END(3);

    private static final Map<Byte, Area> MAP;

    private final byte id;

    static {
        MAP = new HashMap<>();
        for (Area value : values())
            MAP.put(Byte.valueOf(value.getId()), value);
    }

    public static Area getById(byte id) {
        return MAP.get(Byte.valueOf(id));
    }

    Area(int id) {
        this.id = (byte)id;
    }

    public byte getId() {
        return this.id;
    }
}
