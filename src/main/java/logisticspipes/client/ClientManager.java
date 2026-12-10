package logisticspipes.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

import logisticspipes.LPConstants;
import logisticspipes.client.debug.LPDebugScreenEntries;
import logisticspipes.client.gui.screen.LPMenuScreens;
import logisticspipes.client.gui.tooltip.ClientModuleInventoryTooltip;
import logisticspipes.client.gui.tooltip.ModuleTooltipPlacement;
import logisticspipes.client.model.ObjModelManager;
import logisticspipes.client.model.pipe.PipeModelRegistration;
import logisticspipes.client.particle.GlowGeometryParticle;
import logisticspipes.client.particle.GlowParticleGroup;
import logisticspipes.client.particle.LPParticleProviders;
import logisticspipes.client.renderer.LPRenderTypes;
import logisticspipes.client.renderer.blockentity.LPBlockEntityRenderers;
import logisticspipes.client.renderer.item.LPSpecialModelRenderers;
import logisticspipes.client.renderer.item.properties.LPConditionalItemModelProperties;
import logisticspipes.client.renderer.item.properties.LPItemTintSources;
import logisticspipes.client.renderer.item.properties.LPRangeSelectItemModelProperties;
import logisticspipes.client.renderer.pip.SideConfigSceneRenderer;
import logisticspipes.client.renderer.pip.SideConfigSceneState;
import logisticspipes.textures.TextureRegistrar;
import logisticspipes.ticks.RenderTickHandler;
import logisticspipes.world.item.tooltip.ModuleInventoryTooltip;

public class ClientManager {

    private ClientManager() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ClientManager::handleRegisterParticleGroups);
        modEventBus.addListener(ClientManager::handleRegisterPictureInPictureRenderers);
        modEventBus.addListener(ClientManager::handleRegisterReloadListeners);
        modEventBus.addListener(ClientManager::handleRegisterTooltipComponents);
        modEventBus.addListener(LPRenderTypes::register);

        modEventBus.register(TextureRegistrar.class);
        modEventBus.register(PipeModelRegistration.class);

        LPMenuScreens.register(modEventBus);
        LPBlockEntityRenderers.register(modEventBus);
        LPParticleProviders.register(modEventBus);
        LPSpecialModelRenderers.register(modEventBus);
        LPRangeSelectItemModelProperties.register(modEventBus);
        LPConditionalItemModelProperties.register(modEventBus);
        LPItemTintSources.register(modEventBus);
        LPDebugScreenEntries.register(modEventBus);

        NeoForge.EVENT_BUS.register(new RenderTickHandler());
        NeoForge.EVENT_BUS.register(ModuleTooltipPlacement.class);
    }

    // Mod events
    private static void handleRegisterReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(LPConstants.rl("obj_models"), new ObjModelManager());
    }

    private static void handleRegisterPictureInPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(SideConfigSceneState.class, SideConfigSceneRenderer::new);
    }

    /**
     * LP's laser effects draw untextured geometry, which the textured-quad group an unregistered
     * render type falls back to cannot express; registering here also places them in the frame's
     * particle draw order.
     */
    private static void handleRegisterParticleGroups(RegisterParticleGroupsEvent event) {
        event.register(GlowGeometryParticle.GROUP, GlowParticleGroup::new);
    }

    private static void handleRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ModuleInventoryTooltip.class, ClientModuleInventoryTooltip::new);
    }

}
