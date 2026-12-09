package logisticspipes.utils.gui;

import net.minecraft.world.Container;

import logisticspipes.api.property.IBitSet;
import logisticspipes.interfaces.IFuzzySlot;

public class FuzzyUnmodifiableSlot extends UnmodifiableSlot implements IFuzzySlot {

    private final IBitSet fuzzyFlags;

    public FuzzyUnmodifiableSlot(Container container, int slot, int x, int y, Section section, IBitSet fuzzyFlags) {
        super(container, slot, x, y, section);
        this.fuzzyFlags = fuzzyFlags;
    }

    @Override
    public IBitSet getFuzzyFlags() {
        return fuzzyFlags;
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    public int getSlotId() {
        return this.index;
    }
}
