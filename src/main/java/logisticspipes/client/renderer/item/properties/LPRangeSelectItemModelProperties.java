package logisticspipes.client.renderer.item.properties;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.mojang.serialization.MapCodec;

import logisticspipes.LPConstants;

public class LPRangeSelectItemModelProperties {

    private static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> deferredRegister =
        DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, LPConstants.ID);

    private LPRangeSelectItemModelProperties() {
    }

    public static void register(IEventBus modEventBus) {
        deferredRegister.register("creator_mode", () -> CreatorMode.MAP_CODEC);

        deferredRegister.register(modEventBus);
    }
}
