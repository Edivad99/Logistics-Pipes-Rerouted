package logisticspipes.world.inventory;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import lombok.Getter;

import logisticspipes.modules.ModuleCrafter;
import logisticspipes.network.ModuleTarget;

/**
 * The crafting module's recipe grid, with whatever its upgrades have added around it.
 */
public class CraftingModuleMenu extends ModuleMenu {

    /**
     * What the upgrades on the module make of its screen: how many fluid slots, whether the grid
     * matches loosely, how tall the cleanup area is. The screen is laid out differently for each.
     */
    public record Layout(
            boolean advancedSatellite,
            int fluidSlots,
            boolean byproductExtractor,
            boolean fuzzy,
            int cleanupSize,
            boolean cleanupExcludes,
            int[] fluidAmounts
    ) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Layout> STREAM_CODEC =
                StreamCodec.of((buffer, layout) -> {
                    buffer.writeBoolean(layout.advancedSatellite);
                    buffer.writeVarInt(layout.fluidSlots);
                    buffer.writeBoolean(layout.byproductExtractor);
                    buffer.writeBoolean(layout.fuzzy);
                    buffer.writeVarInt(layout.cleanupSize);
                    buffer.writeBoolean(layout.cleanupExcludes);
                    buffer.writeVarIntArray(layout.fluidAmounts);
                }, buffer -> new Layout(
                        buffer.readBoolean(),
                        buffer.readVarInt(),
                        buffer.readBoolean(),
                        buffer.readBoolean(),
                        buffer.readVarInt(),
                        buffer.readBoolean(),
                        buffer.readVarIntArray()));
    }

    @Getter
    private final ModuleCrafter crafter;

    @Getter
    private final Layout layout;

    public CraftingModuleMenu(int containerId, Inventory inventory, ModuleTarget target, ModuleCrafter crafter,
        Layout layout) {
        super(LPMenuTypes.CRAFTING_MODULE.get(), containerId, inventory, target, crafter);
        this.crafter = crafter;
        this.layout = layout;
        final int panelHeight = layout.advancedSatellite() ? 217 : 187;
        addNormalSlotsForPlayerInventory(inventory, 9, panelHeight - 81);

        for (int slot = 0; slot < 9; slot++) {
            if (layout.fuzzy()) {
                addFuzzyDummySlot(crafter.dummyInventory, slot, 8 + slot * 18, 18, Slot.Section.CONTAINER, crafter.inputFuzzy(slot));
            } else {
                addDummySlot(crafter.dummyInventory, slot, 8 + slot * 18, 18, Slot.Section.CONTAINER);
            }
        }

        final int outputY = layout.advancedSatellite() ? 105 : 55;
        if (layout.fuzzy()) {
            addFuzzyDummySlot(crafter.dummyInventory, 9, 85, outputY, Slot.Section.CONTAINER, crafter.outputFuzzy());
        } else {
            addDummySlot(crafter.dummyInventory, 9, 85, outputY, Slot.Section.CONTAINER);
        }

        for (int slot = 0; slot < layout.fluidSlots(); slot++) {
            final int left = layout.advancedSatellite() ? -40 : -(layout.fluidSlots() * 40) + (slot * 40);
            addFluidSlot(crafter.liquidInventory, slot, left + 11, 24, Slot.Section.CONTAINER);
        }

        if (layout.byproductExtractor()) {
            addDummySlot(crafter.dummyInventory, 10, -26, 29, Slot.Section.CONTAINER);
        }

        for (int row = 0; row < layout.cleanupSize(); row++) {
            for (int column = 0; column < 3; column++) {
                addDummySlot(crafter.cleanupInventory, row * 3 + column, column * 18 - 57, row * 18 + 13, Slot.Section.CONTAINER);
            }
        }
    }
}
