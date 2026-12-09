package logisticspipes.world.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import lombok.Getter;

import logisticspipes.world.level.block.entity.LogisticsCraftingTableBlockEntity;

public class AutoCraftingMenu extends DummyMenu {

    @Getter
    private final LogisticsCraftingTableBlockEntity blockEntity;

    public AutoCraftingMenu(int containerId, Inventory inventory, LogisticsCraftingTableBlockEntity blockEntity) {
        super(LPMenuTypes.AUTO_CRAFTING.get(), containerId, inventory.player, blockEntity);
        this.blockEntity = blockEntity;
        final boolean fuzzy = blockEntity.isFuzzy();
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                final int slot = y * 3 + x;
                if (fuzzy) {
                    addFuzzyDummySlot(blockEntity.matrix, slot, 35 + x * 18, 10 + y * 18,
                        Slot.Section.CONTAINER, blockEntity.inputFuzzy(slot));
                } else {
                    addDummySlot(blockEntity.matrix, slot, 35 + x * 18, 10 + y * 18, Slot.Section.CONTAINER);
                }
            }
        }
        if (fuzzy) {
            addFuzzyUnmodifiableSlot(blockEntity.resultInv, 0, 125, 28, Slot.Section.CONTAINER,
                blockEntity.outputFuzzy());
        } else {
            addUnmodifiableSlot(blockEntity.resultInv, 0, 125, 28, Slot.Section.CONTAINER);
        }
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 9; x++) {
                addNormalSlot(blockEntity.inv, y * 9 + x, 8 + x * 18, 80 + y * 18, Slot.Section.CONTAINER);
            }
        }
        addNormalSlotsForPlayerInventory(inventory, 9, 136);
    }
}
