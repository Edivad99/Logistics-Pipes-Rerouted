package logisticspipes.client.renderer.item;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.mojang.serialization.MapCodec;

import logisticspipes.LPConstants;

public class LPSpecialModelRenderers {

    private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> deferredRegister =
        DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, LPConstants.ID);

    private LPSpecialModelRenderers() {
    }

    public static void register(IEventBus modEventBus) {
        deferredRegister.register("solid_block", () -> LogisticsSolidBlockItemRenderer.Unbaked.MAP_CODEC);
        deferredRegister.register("pipe", () -> LogisticsPipeItemRenderer.Unbaked.MAP_CODEC);

        deferredRegister.register(modEventBus);
    }
}
