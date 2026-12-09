package logisticspipes.utils.gui;

import logisticspipes.interfaces.ISlotCheck;
import logisticspipes.pipes.upgrades.UpgradeManager;

public class SneakyUpgradeSlot extends UpgradeSlot {

    public SneakyUpgradeSlot(UpgradeManager manager, int upgradeSlotId, int slot, int x, int y, Section section, ISlotCheck slotCheck) {
        super(manager, slot, x, y, section, upgradeSlotId, slotCheck);
    }
}
