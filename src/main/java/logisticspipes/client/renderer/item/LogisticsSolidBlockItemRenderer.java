package logisticspipes.client.renderer.item;

import java.util.function.Consumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import logisticspipes.client.renderer.blockentity.LogisticsSolidBlockRenderer;
import logisticspipes.world.item.LogisticsSolidBlockItem;
import logisticspipes.world.level.block.LogisticsSolidBlock;

/**
 * Draws an LP solid block item using the same OBJ geometry as
 * {@link LogisticsSolidBlockRenderer}.
 *
 * <p>Referenced by id from the item's model definition, see {@code LPModelProvider}. The render
 * state applies {@code translate(-0.5, -0.5, -0.5)} before handing over, so the shared draw path
 * lands in the unit cube it expects. {@link #extractArgument} pulls out the block type.</p>
 */
public class LogisticsSolidBlockItemRenderer implements SpecialModelRenderer<LogisticsSolidBlock> {

    public static final LogisticsSolidBlockItemRenderer INSTANCE = new LogisticsSolidBlockItemRenderer();

    private LogisticsSolidBlockItemRenderer() {
    }

    @Override
    public @Nullable LogisticsSolidBlock extractArgument(ItemStack stack) {
        return stack.getItem() instanceof LogisticsSolidBlockItem item ? item.getSolidBlock() : null;
    }

    /**
     * Corners of the volume the model occupies, in the item's own space: the unit block the render
     * state has already centred on the origin.
     */
    @Override
    public void getExtents(Consumer<Vector3fc> extents) {
        extents.accept(new Vector3f(-0.5f, -0.5f, -0.5f));
        extents.accept(new Vector3f(0.5f, 0.5f, 0.5f));
    }

    @Override
    public void submit(@Nullable LogisticsSolidBlock block, PoseStack pose,
        SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor) {
        if (block == null) {
            return;
        }
        pose.pushPose();
        try {
            LogisticsSolidBlockRenderer.submitSolid(block, pose, collector, light, overlay);
        } finally {
            pose.popPose();
        }
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<LogisticsSolidBlock> {

        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public SpecialModelRenderer<LogisticsSolidBlock> bake(SpecialModelRenderer.BakingContext context) {
            return LogisticsSolidBlockItemRenderer.INSTANCE;
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
