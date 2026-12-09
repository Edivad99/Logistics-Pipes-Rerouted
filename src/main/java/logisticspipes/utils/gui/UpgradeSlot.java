package logisticspipes.utils.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;

import lombok.Getter;
import org.jspecify.annotations.Nullable;

import logisticspipes.Translations;
import logisticspipes.interfaces.ISlotCheck;
import logisticspipes.interfaces.ISlotUpgradeManager;
import logisticspipes.pipes.upgrades.IPipeUpgrade;

public class UpgradeSlot extends RestrictedSlot {

    @Getter
    protected final ISlotUpgradeManager manager;
    protected final int upgradeSlotId;

    protected UpgradeSlot(Container container, int slot, int x, int y, Section section, ISlotUpgradeManager manager,
        int upgradeSlotId, ISlotCheck slotCheck) {
        super(container, slot, x, y, section, slotCheck);
        this.manager = manager;
        this.upgradeSlotId = upgradeSlotId;
    }

    public UpgradeSlot(ISlotUpgradeManager manager, int slot, int x, int y, Section section, int upgradeSlotId, ISlotCheck slotCheck) {
        this(manager.getInv(), slot, x, y, section, manager, upgradeSlotId, slotCheck);
    }

    @Nullable
    public IPipeUpgrade getUpgrade() {
        return manager.getUpgrade(upgradeSlotId);
    }

    @Override
    public Component getNarrationName() {
        return Component.translatable(Translations.Narration.UPGRADE_SLOT);
    }
}
