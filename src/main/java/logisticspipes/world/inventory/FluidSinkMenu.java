package logisticspipes.world.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import lombok.Getter;

import logisticspipes.pipes.basic.fluid.FluidSinkPipe;

/**
 * One fluid filter slot, for the basic fluid pipe.
 */
public class FluidSinkMenu extends DummyMenu {

    @Getter
    private final FluidSinkPipe pipe;

    public FluidSinkMenu(int containerId, Inventory inventory, FluidSinkPipe pipe) {
        super(LPMenuTypes.FLUID_SINK.get(), containerId, inventory.player, pipe.getContainer());
        this.pipe = pipe;
        addFluidSlot(pipe.getSinkInv(), 0, 28, 13, Slot.Section.CONTAINER);
        addNormalSlotsForPlayerInventory(inventory, 10, 45);
    }
}
