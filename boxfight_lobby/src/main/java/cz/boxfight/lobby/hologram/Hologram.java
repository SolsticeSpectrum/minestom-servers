package cz.boxfight.lobby.hologram;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import org.jetbrains.annotations.Nullable;

public class Hologram {
    public static final double DEFAULT_OFFSET = 0.27;
    private Instance instance;
    private Point basePosition;
    private final List<HologramEntity> lines;
    private Predicate<Player> viewCondition;
    private double offset;
    private HologramFormat hologramFormat;

    public Hologram(Instance instance, Point basePosition, double offset, HologramFormat hologramFormat, List<Component> lines) {
        this(instance, basePosition, offset, hologramFormat, (Predicate)null, lines);
    }

    public Hologram(Instance instance, Point basePosition, double offset, HologramFormat hologramFormat, Predicate<Player> viewCondition, List<Component> lines) {
        this.lines = new ArrayList();
        this.instance = instance;
        this.basePosition = basePosition;
        this.offset = offset;
        this.viewCondition = viewCondition;
        this.hologramFormat = hologramFormat;
        double base = hologramFormat == HologramFormat.FROM_BOTTOM ? this.getHeight(lines.size()) : 0.0;

        for(int i = 0; i < lines.size(); ++i) {
            this.lines.add(new HologramEntity(instance, new Pos(basePosition.add(0.0, base - (hologramFormat == HologramFormat.FROM_BOTTOM ? (double)(i + 1) * offset : (double)i * offset), 0.0)), (Component)lines.get(i), viewCondition));
        }

    }

    public void recalculate() {
        double base = this.hologramFormat == HologramFormat.FROM_BOTTOM ? this.getHeight(this.lines.size()) : 0.0;

        for(int i = 0; i < this.lines.size(); ++i) {
            ((HologramEntity)this.lines.get(i)).teleport(new Pos(this.basePosition.add(0.0, base - (this.hologramFormat == HologramFormat.FROM_BOTTOM ? (double)(i + 1) * this.offset : (double)i * this.offset), 0.0)));
        }

    }

    public HologramEntity addLine(Component component) {
        HologramEntity hologram = new HologramEntity(this.instance, this.basePosition, component, this.viewCondition);
        this.lines.add(hologram);
        this.recalculate();
        return hologram;
    }

    public @Nullable HologramEntity getLine(int line) {
        return line < this.lines.size() ? (HologramEntity)this.lines.get(line) : null;
    }

    public void setLine(int line, Component component) {
        if (line < this.lines.size()) {
            ((HologramEntity)this.lines.get(line)).setContent(component);
        } else {
            for(int i = this.lines.size() - 1; i <= line; ++i) {
                if (i == line) {
                    this.addLine(component);
                } else {
                    this.addLine((Component)null);
                }
            }
        }

    }

    public void setInstance(Instance instance) {
        this.instance = instance;
        Iterator var2 = this.lines.iterator();

        while(var2.hasNext()) {
            HologramEntity line = (HologramEntity)var2.next();
            line.setInstance(instance);
        }

    }

    public void setBasePosition(Point basePosition) {
        this.basePosition = basePosition;
        this.recalculate();
    }

    public void setViewCondition(Predicate<Player> viewCondition) {
        this.viewCondition = viewCondition;
        Iterator var2 = this.lines.iterator();

        while(var2.hasNext()) {
            HologramEntity line = (HologramEntity)var2.next();
            line.setViewCondition(viewCondition);
        }

    }

    public void setOffset(double offset) {
        this.offset = offset;
        this.recalculate();
    }

    private double getHeight(int lines) {
        return this.offset * (double)lines;
    }

    public double getHeight() {
        return this.getHeight(this.lines.size());
    }

    public void setHologramFormat(HologramFormat hologramFormat) {
        this.hologramFormat = hologramFormat;
        this.recalculate();
    }

    public Instance getInstance() {
        return this.instance;
    }

    public Point getBasePosition() {
        return this.basePosition;
    }

    public List<HologramEntity> getLines() {
        return this.lines;
    }

    public Predicate<Player> getViewCondition() {
        return this.viewCondition;
    }

    public double getOffset() {
        return this.offset;
    }

    public HologramFormat getHologramFormat() {
        return this.hologramFormat;
    }
}