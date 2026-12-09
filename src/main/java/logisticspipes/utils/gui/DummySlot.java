package logisticspipes.utils.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

import lombok.Setter;
import org.jspecify.annotations.Nullable;

import logisticspipes.Translations;

public class DummySlot extends Slot {

    @Setter
    private boolean redirectCall = false;

    public DummySlot(Container container, int slot, int x, int y, Section section) {
        super(container, slot, x, y, section);
    }

    @Override
    public boolean mayPickup(Player par1Player) {
        return false;
    }

    @Override
    public int getMaxStackSize() {
        if (redirectCall) {
            return super.getMaxStackSize();
        }
        return 0;
    }

    @Override
    public @Nullable Component getNarrationName() {
        // Inputs and results already read as such from their group; only bare filters need a name.
        return getSection() == Section.CONTAINER ? Component.translatable(Translations.Narration.FILTER_SLOT) : null;
    }
}
