package logisticspipes.utils.gui;

import net.minecraft.network.chat.Component;

import logisticspipes.Translations;
import logisticspipes.interfaces.ISlotCheck;
import logisticspipes.pipes.upgrades.UpgradeManager;

public class SneakyUpgradeSlot extends UpgradeSlot {

    public SneakyUpgradeSlot(UpgradeManager manager, int upgradeSlotId, int slot, int x, int y, Section section, ISlotCheck slotCheck) {
        super(manager, slot, x, y, section, upgradeSlotId, slotCheck);
    }

    @Override
    public Component getNarrationName() {
        return Component.translatable(Translations.Narration.SNEAKY_UPGRADE_SLOT);
    }
}
