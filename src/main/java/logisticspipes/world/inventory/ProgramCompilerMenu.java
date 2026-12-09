package logisticspipes.world.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import lombok.Getter;

import logisticspipes.world.item.LPItems;
import logisticspipes.world.level.block.entity.LogisticsProgramCompilerBlockEntity;

public class ProgramCompilerMenu extends DummyMenu {

    @Getter
    private final LogisticsProgramCompilerBlockEntity blockEntity;

    public ProgramCompilerMenu(int containerId, Inventory inventory, LogisticsProgramCompilerBlockEntity blockEntity) {
        super(LPMenuTypes.PROGRAM_COMPILER.get(), containerId, inventory.player, blockEntity);
        this.blockEntity = blockEntity;
        addRestrictedSlot(blockEntity.getInventory(), 0, 10, 10, Slot.Section.CONTAINER, LPItems.DISK.get());
        addRestrictedSlot(blockEntity.getInventory(), 1, 154, 10, Slot.Section.CONTAINER, LPItems.LOGISTICS_PROGRAMMER.get());
        addNormalSlotsForPlayerInventory(inventory, 11, 106);
    }
}
