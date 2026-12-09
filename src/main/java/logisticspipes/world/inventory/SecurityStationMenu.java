package logisticspipes.world.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;

import lombok.Getter;

import logisticspipes.world.level.block.entity.LogisticsSecurityBlockEntity;

public class SecurityStationMenu extends DummyMenu {

    @Getter
    private final LogisticsSecurityBlockEntity blockEntity;

    public SecurityStationMenu(int containerId, Inventory inventory, LogisticsSecurityBlockEntity blockEntity) {
        super(LPMenuTypes.SECURITY_STATION.get(), containerId, inventory.player, blockEntity);
        this.blockEntity = blockEntity;
        addRestrictedSlot(blockEntity.inv, 0, 82, 141, Slot.Section.CONTAINER, (Item) null);
        addNormalSlotsForPlayerInventory(inventory, 11, 176);
    }
}
