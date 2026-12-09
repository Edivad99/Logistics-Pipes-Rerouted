package logisticspipes.utils.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import lombok.Getter;

import logisticspipes.Translations;
import logisticspipes.pipes.PipeLogisticsChassis;
import logisticspipes.world.item.ItemModule;

public class ModuleSlot extends RestrictedSlot {

    @Getter
    private final PipeLogisticsChassis pipe;
    @Getter
    private final int moduleIndex;

    public ModuleSlot(Container container, int slot, int x, int y, Section section, PipeLogisticsChassis pipe) {
        super(container, slot, x, y, section, ItemModule.class);
        this.pipe = pipe;
        moduleIndex = slot;
    }

    @Override
    public void onTake(Player player, ItemStack itemStack) {
        ItemModule.saveModuleData(player.level(), itemStack, pipe.getSubModule(moduleIndex), player.registryAccess());
        super.onTake(player, itemStack);
    }

    @Override
    public Component getNarrationName() {
        return Component.translatable(Translations.Narration.MODULE_SLOT);
    }
}
