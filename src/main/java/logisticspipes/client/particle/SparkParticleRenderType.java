package logisticspipes.client.particle;

import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;

import logisticspipes.client.renderer.LPRenderTypes;

/**
 * Additive draw state for the spark particle.
 *
 * <p>The {@link SingleQuadParticle.Layer} carries the atlas, the pipeline and the translucent
 * pass; the particle stays in {@code SINGLE_QUADS} and returns this layer.</p>
 *
 * @see LPRenderTypes#ADDITIVE_PARTICLE_PIPELINE
 */
public final class SparkParticleRenderType {

    /**
     * The layer is asked for a pipeline per OIT stage, with {@code null} for the normal pass. The
     * spark only has a pipeline for the normal pass.
     */
    public static final SingleQuadParticle.Layer SPARK_LAYER = new SingleQuadParticle.Layer(
        true, TextureAtlas.LOCATION_PARTICLES,
        stage -> stage == null ? LPRenderTypes.ADDITIVE_PARTICLE_PIPELINE : null);

    private SparkParticleRenderType() {
    }
}
