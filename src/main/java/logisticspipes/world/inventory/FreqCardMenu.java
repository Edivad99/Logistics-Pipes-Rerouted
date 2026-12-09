package logisticspipes.world.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import lombok.Getter;

import logisticspipes.interfaces.IFreqCardHolder;
import logisticspipes.pipes.basic.CoreUnroutedPipe;
import logisticspipes.world.item.LPItems;

/**
 * The single frequency card slot of an inventory system pipe.
 */
public class FreqCardMenu extends DummyMenu {

    @Getter
    private final IFreqCardHolder pipe;

    public FreqCardMenu(int containerId, Inventory inventory, IFreqCardHolder pipe) {
        super(LPMenuTypes.FREQ_CARD.get(), containerId, inventory.player, ((CoreUnroutedPipe) pipe).getContainer());
        this.pipe = pipe;
        addRestrictedSlot(pipe.getFreqCardInventory(), 0, 82, 15, Slot.Section.CONTAINER, LPItems.ITEM_CARD.get());
        addNormalSlotsForPlayerInventory(inventory, 10, 45);
    }
}
