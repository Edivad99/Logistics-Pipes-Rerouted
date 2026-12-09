package logisticspipes.client.renderer.blockentity;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

import org.jspecify.annotations.Nullable;

import logisticspipes.world.level.block.entity.LogisticsGenericPipeBlockEntity;

/**
 * Render state for {@link LogisticsRenderPipe}.
 *
 * <p><strong>Not a snapshot, on purpose.</strong> It carries the block entity and the partial
 * tick, and submission reads through to them: copying items, signs and fluids every frame would
 * be far heavier. This relies on extract and submit running back to back on the render
 * thread.</p>
 */
public class PipeRenderState extends BlockEntityRenderState {

    @Nullable
    public LogisticsGenericPipeBlockEntity blockEntity;

    public float partialTicks;

    /** Whether the camera is close enough to draw the items traveling inside the pipe. */
    public boolean renderContent;
}
