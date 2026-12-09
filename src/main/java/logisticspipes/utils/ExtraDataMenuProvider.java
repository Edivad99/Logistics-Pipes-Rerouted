package logisticspipes.utils;

import java.util.function.Consumer;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;

import org.jspecify.annotations.Nullable;

/**
 * A menu provider that sends extra data along with the open packet.
 *
 * <p>Stands in for the {@code openMenu} overload that took a buffer writer, which NeoForge removed:
 * the data now has to come from the provider itself.
 */
public record ExtraDataMenuProvider(MenuProvider delegate, Consumer<RegistryFriendlyByteBuf> extraData)
    implements MenuProvider {

    /**
     * A nameless menu built by the given constructor.
     */
    public static ExtraDataMenuProvider of(MenuConstructor constructor, Consumer<RegistryFriendlyByteBuf> extraData) {
        return new ExtraDataMenuProvider(new SimpleMenuProvider(constructor, Component.empty()), extraData);
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return delegate.createMenu(containerId, inventory, player);
    }

    @Override
    public Component getDisplayName() {
        return delegate.getDisplayName();
    }

    @Override
    public boolean shouldTriggerClientSideContainerClosingOnOpen() {
        return delegate.shouldTriggerClientSideContainerClosingOnOpen();
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        extraData.accept(buffer);
    }
}
