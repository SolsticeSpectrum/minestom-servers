package cz.boxfight.prisonmine.area.nether;

import net.minestom.server.instance.Instance;

public class Nether {
    public Nether() {
    }

    public static void init(Instance instance) {
        Enemy1.init(instance);
        Enemy2.init(instance);
        Enemy3.init(instance);
        Enemy4.init(instance);
    }
}