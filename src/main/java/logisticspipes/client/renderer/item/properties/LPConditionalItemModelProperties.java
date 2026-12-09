package logisticspipes.client.renderer.item.properties;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.mojang.serialization.MapCodec;

import logisticspipes.LPConstants;

public class LPConditionalItemModelProperties {

    private static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> deferredRegister =
        DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, LPConstants.ID);

    private LPConditionalItemModelProperties() {
    }

    public static void register(IEventBus modEventBus) {
        // Whether the fluid container holds anything, picking the filled model.
        deferredRegister.register("has_fluid", () -> HasFluid.MAP_CODEC);

        deferredRegister.register(modEventBus);
    }
}
