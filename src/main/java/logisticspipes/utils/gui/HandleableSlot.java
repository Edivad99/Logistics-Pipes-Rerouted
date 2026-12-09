package logisticspipes.utils.gui;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import logisticspipes.interfaces.ISlotClick;

public class HandleableSlot extends Slot {

    private final ISlotClick handler;

    public HandleableSlot(Container container, int slot, int x, int y, Section section, ISlotClick handler) {
        super(container, slot, x, y, section);
        this.handler = handler;
    }

    @Override
    public boolean mayPlace(ItemStack par1ItemStack) {
        return par1ItemStack.isEmpty();
    }

    public ItemStack getProvidedStack() {
        return handler.getResultForClick();
    }

    @Override
    public boolean mayPickup(Player p_82869_1_) {
        return false;
    }

}
