package logisticspipes.client.renderer.blockentity;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

import logisticspipes.LPConstants;
import logisticspipes.world.level.block.entity.LPBlockEntityTypes;

public class LPBlockEntityRenderers {

    private static final DependentDeferredRegister.BlockEntityRenderers deferredRegister =
        DependentDeferredRegister.createBlockEntityRenderers(LPConstants.ID);

    private LPBlockEntityRenderers() {
    }

    public static void register(IEventBus modEventBus) {
        deferredRegister.registerRenderer(LPBlockEntityTypes.PIPE, LogisticsRenderPipe::new);
        // LP solid blocks: shared BER draws the OBJ body + cover plates with the per-type sprite.
        deferredRegister.registerRenderer(LPBlockEntityTypes.POWER_JUNCTION, LogisticsSolidBlockRenderer::new);
        deferredRegister.registerRenderer(LPBlockEntityTypes.POWER_PROVIDER_FE, LogisticsSolidBlockRenderer::new);
        deferredRegister.registerRenderer(LPBlockEntityTypes.SECURITY_STATION, LogisticsSolidBlockRenderer::new);
        deferredRegister.registerRenderer(LPBlockEntityTypes.CRAFTING_TABLE, LogisticsSolidBlockRenderer::new);
        deferredRegister.registerRenderer(LPBlockEntityTypes.STATISTICS_TABLE, LogisticsSolidBlockRenderer::new);
        deferredRegister.registerRenderer(LPBlockEntityTypes.PROGRAM_COMPILER, LogisticsSolidBlockRenderer::new);
        deferredRegister.registerRenderer(LPBlockEntityTypes.FRAME, LogisticsSolidBlockRenderer::new);

        deferredRegister.register(modEventBus);
    }
}
