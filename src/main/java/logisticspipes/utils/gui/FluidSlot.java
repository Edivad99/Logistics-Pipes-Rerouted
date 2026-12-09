package logisticspipes.utils.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

import logisticspipes.Translations;

public class FluidSlot extends Slot {

    public FluidSlot(Container container, int slot, int x, int y, Section section) {
        super(container, slot, x, y, section);
    }

    public FluidSlot(Slot slot) {
        super(slot.container, slot.getSlotIndex(), slot.x, slot.y, slot.getSection());
    }

    @Override
    public boolean mayPickup(Player par1Player) {
        return false;
    }

    @Override
    public Component getNarrationName() {
        return Component.translatable(Translations.Narration.FLUID_SLOT);
    }
}
