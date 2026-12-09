package logisticspipes.client.renderer.item.properties;

import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.mojang.serialization.MapCodec;

import logisticspipes.LPConstants;

public class LPItemTintSources {

    private static final DeferredRegister<MapCodec<? extends ItemTintSource>> deferredRegister =
        DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, LPConstants.ID);

    private LPItemTintSources() {
    }

    public static void register(IEventBus modEventBus) {
        deferredRegister.register("fluid", () -> FluidTint.MAP_CODEC);

        deferredRegister.register(modEventBus);
    }
}
