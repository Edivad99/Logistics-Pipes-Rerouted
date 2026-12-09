package logisticspipes.client.renderer;

import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;

import logisticspipes.LPConstants;

/**
 * The render pipelines and render types LP's own geometry draws through.
 *
 * <p>A {@link RenderPipeline} declares the GPU state of a draw: shaders, bind groups, vertex
 * format, blending, depth test and culling. A {@link RenderType} pairs a pipeline with the
 * textures and the lightmap or overlay it samples, and is what geometry is submitted with.</p>
 *
 * <p>The pipelines start from the private snippets below, which set up the shader, its bind
 * groups and the vertex format; each pipeline then adds its own blending, depth and culling.
 * None of these render types takes part in order-independent transparency, so each one is built
 * with {@link RenderSetup#nonOitBuilder} and only has the pipeline for the normal pass.</p>
 */
public final class LPRenderTypes {

    private LPRenderTypes() {
    }

    /**
     * Flat coloured quads: {@code core/position_color}, translucent, depth-tested without writing
     * depth, drawn from both sides.
     */
    private static final RenderPipeline.Snippet DEBUG_FILLED_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withVertexShader("core/position_color")
        .withFragmentShader("core/position_color")
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
        .withCull(false)
        .buildSnippet();

    /** Textured particle quads: {@code core/particle}, sampling the texture and the lightmap, with fog. */
    private static final RenderPipeline.Snippet PARTICLE_SNIPPET = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/particle")
        .withFragmentShader("core/particle")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
        .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .buildSnippet();

    /**
     * Entity-format quads: {@code core/entity}, sampling the texture and the lightmap, with fog and
     * directional lighting.
     */
    private static final RenderPipeline.Snippet ENTITY_SNIPPET = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/entity")
        .withFragmentShader("core/entity")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .withBindGroupLayout(BindGroupLayouts.LIGHTING)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
        .buildSnippet();

    /** Textured, tinted quads: {@code core/position_tex_color}, translucent. */
    private static final RenderPipeline.Snippet GUI_TEXTURED_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withVertexShader("core/position_tex_color")
        .withFragmentShader("core/position_tex_color")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .buildSnippet();

    /**
     * Translucent and drawn from both sides, with the depth test off so the geometry draws over the
     * world. Used by the HUD's routing lasers.
     */
    public static final RenderPipeline OVERLAY_PIPELINE = RenderPipeline.builder(DEBUG_FILLED_SNIPPET)
        .withLocation(LPConstants.rl("pipeline/overlay"))
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
        .withCull(false)
        .build();

    /**
     * The power lasers' textured geometry: additive blending ({@code SRC_ALPHA, ONE}), no depth
     * writes, and no culling, since the beam's crossed quads are seen from either face.
     */
    public static final RenderPipeline POWER_LASER_PIPELINE = RenderPipeline.builder(PARTICLE_SNIPPET)
        .withLocation(LPConstants.rl("pipeline/power_laser"))
        .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
        .withCull(false)
        .build();

    /**
     * The spark particle: additive blending ({@code BlendFunction.LIGHTNING}, {@code SRC_ALPHA, ONE})
     * with the depth test on and depth writes off, so sparks glow over each other without hiding
     * what lies behind them.
     */
    public static final RenderPipeline ADDITIVE_PARTICLE_PIPELINE = RenderPipeline.builder(PARTICLE_SNIPPET)
        .withLocation(LPConstants.rl("pipeline/additive_particle"))
        .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
        .build();

    /**
     * The ghost pipe preview: translucent entity rendering with back-face culling on, so only the
     * faces turned towards the player are drawn and the preview's far side does not show through.
     */
    public static final RenderPipeline GHOST_ENTITY_PIPELINE = RenderPipeline.builder(ENTITY_SNIPPET)
        .withLocation(LPConstants.rl("pipeline/ghost_entity"))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .build();

    /**
     * The high-speed tubes: alpha-cutout entity rendering, drawn from both sides, with
     * {@code NO_CARDINAL_LIGHTING} instead of per-face lighting.
     *
     * <p>The tube OBJs do not wind their faces consistently — the same reason {@code PipeQuadBaker}
     * bakes the pipe frame with {@code shade = false} — so which of a quad's two sides counts as
     * the front is arbitrary. {@code PER_FACE_LIGHTING} lights the back side from {@code -Normal}
     * and picks between the two by {@code gl_FrontFacing}, so on a no-cull draw an arbitrary
     * winding decides the brightness and one side of a tube comes out dark. Giving every vertex
     * the same normal cannot help: the shader negates it for whatever it calls the back face.
     * {@code NO_CARDINAL_LIGHTING} drops the directional term altogether, giving the same flat,
     * unshaded result as the pipe frame's {@code shade = false}. The lightmap still applies, so
     * tubes still darken in the dark.</p>
     */
    public static final RenderPipeline TUBE_CUTOUT_PIPELINE = RenderPipeline.builder(ENTITY_SNIPPET)
        .withLocation(LPConstants.rl("pipeline/tube_cutout"))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("NO_CARDINAL_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withColorTargetState(ColorTargetState.DEFAULT)
        .withCull(false)
        .build();

    /**
     * Textured, translucent, with the depth test off so it draws over whatever is already there.
     * The side-config preview uses it to mark block faces in its 3D scene, which is drawn outside
     * a {@code GuiGraphicsExtractor}.
     */
    public static final RenderPipeline TEXTURED_OVERLAY_PIPELINE = RenderPipeline.builder(GUI_TEXTURED_SNIPPET)
        .withLocation(LPConstants.rl("pipeline/textured_overlay"))
        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
        .build();

    /**
     * Flat coloured geometry for the world-space HUD panels: translucent, depth-tested so the world
     * still occludes them, but not depth-writing. The panels stack many coplanar layers within a
     * fraction of a block, and letting each one write depth would make the next fail the depth
     * test and come out stippled.
     */
    public static final RenderPipeline HUD_FILL_PIPELINE = RenderPipeline.builder(DEBUG_FILLED_SNIPPET)
        .withLocation(LPConstants.rl("pipeline/hud_fill"))
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
        .withCull(false)
        .build();

    /** As {@link #HUD_FILL_PIPELINE}, textured. */
    public static final RenderPipeline HUD_TEXTURED_PIPELINE = RenderPipeline.builder(GUI_TEXTURED_SNIPPET)
        .withLocation(LPConstants.rl("pipeline/hud_textured"))
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
        .withCull(false)
        .build();

    /**
     * Culled alpha-cutout entity geometry on the block atlas, for pipe and block-entity parts drawn
     * with block textures.
     */
    public static final RenderType CUTOUT_BLOCK_SHEET = RenderTypes.entityCutoutCull(TextureAtlas.LOCATION_BLOCKS);

    /** As {@link #CUTOUT_BLOCK_SHEET}, translucent. */
    public static final RenderType TRANSLUCENT_BLOCK_SHEET =
        RenderTypes.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);

    /**
     * A power laser texture, repeated so the beam's texture can slide along it; memoized so each
     * texture keeps one type.
     */
    public static final Function<Identifier, RenderType> POWER_LASER = Util.memoize(
        texture -> RenderType.create(
            LPConstants.rl("power_laser").toString(),
            RenderSetup.nonOitBuilder(POWER_LASER_PIPELINE)
                .withTexture("Sampler0", texture, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST))
                .useLightmap()
                .createRenderSetup()));

    public static final RenderType OVERLAY = RenderType.create(
        LPConstants.rl("overlay").toString(),
        RenderSetup.nonOitBuilder(OVERLAY_PIPELINE)
            .createRenderSetup());

    /** Flat coloured geometry for the world-space HUD panels. */
    public static final RenderType HUD_FILL = RenderType.create(
        LPConstants.rl("hud_fill").toString(),
        RenderSetup.nonOitBuilder(HUD_FILL_PIPELINE)
            .createRenderSetup());

    /** Textured HUD geometry bound to a given texture; memoized so each texture keeps one type. */
    public static final Function<Identifier, RenderType> HUD_TEXTURED = Util.memoize(
        texture -> RenderType.create(
            LPConstants.rl("hud_textured").toString(),
            RenderSetup.nonOitBuilder(HUD_TEXTURED_PIPELINE)
                .withTexture("Sampler0", texture)
                .createRenderSetup()));

    /**
     * The tube body bound to its standalone PNG, with the lightmap, the overlay and the
     * block-breaking animation; memoized so each texture keeps one type.
     */
    public static final Function<Identifier, RenderType> TUBE_CUTOUT = Util.memoize(
        texture -> RenderType.create(
            LPConstants.rl("tube_cutout").toString(),
            RenderSetup.nonOitBuilder(TUBE_CUTOUT_PIPELINE)
                .withTexture("Sampler0", texture)
                .useLightmap()
                .useOverlay()
                .affectsCrumbling()
                .createRenderSetup()));

    /** Textured overlay bound to a given texture; memoized so each texture keeps one type. */
    public static final Function<Identifier, RenderType> TEXTURED_OVERLAY = Util.memoize(
        texture -> RenderType.create(
            LPConstants.rl("textured_overlay").toString(),
            RenderSetup.nonOitBuilder(TEXTURED_OVERLAY_PIPELINE)
                .withTexture("Sampler0", texture)
                .createRenderSetup()));

    /**
     * Draws everything submitted to {@code storage} onto the main render target, right now, and
     * leaves the storage empty. For geometry LP draws after the level, outside the level's own
     * frame.
     *
     * <p>The submitted geometry is prepared as a frame of the feature dispatcher, then drawn in a
     * render pass on the main target's colour and depth textures. The dispatcher only has one
     * frame, so this must not be called while the level's own frame is being rendered.</p>
     */
    public static void drawNow(SubmitNodeStorage storage) {
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget target = minecraft.gameRenderer.mainRenderTarget();
        try (FeatureRenderDispatcher.PreparedFrame frame = minecraft.gameRenderer.featureRenderDispatcher().prepareFrame(storage)) {
            if (frame.isEmpty()) {
                return;
            }
            try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "LogisticsPipes features", RenderPassLayouts.COLOR_DEPTH,
                    target.getColorTextureView(), target.getDepthTextureView())) {
                RenderSystem.bindDefaultUniforms(renderPass);
                FeatureRenderDispatcher.renderAllFeatures(renderPass, frame);
            }
        }
    }

    /**
     * Registers the pipelines so they are compiled ahead of time, for passes on a colour and
     * depth target. Wired up from {@code ClientManager}.
     */
    public static void register(RegisterRenderPipelinesEvent event) {
        event.registerStaticPipeline(POWER_LASER_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(OVERLAY_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(ADDITIVE_PARTICLE_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(GHOST_ENTITY_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(TUBE_CUTOUT_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(TEXTURED_OVERLAY_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(HUD_FILL_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(HUD_TEXTURED_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
    }
}
