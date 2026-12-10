package logisticspipes.client.gui.screen;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

import logisticspipes.LPConstants;
import logisticspipes.world.inventory.LPMenuTypes;
import logisticspipes.world.inventory.OrdererMenu;

public class LPMenuScreens {

    private static final DependentDeferredRegister.MenuScreen deferredRegister =
        DependentDeferredRegister.createMenuScreens(LPConstants.ID);

    private LPMenuScreens() {
    }

    public static void register(IEventBus modEventBus) {
        deferredRegister.registerScreen(LPMenuTypes.PROGRAM_COMPILER, ProgramCompilerScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.POWER_JUNCTION, PowerJunctionScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.POWER_PROVIDER, PowerProviderScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.SECURITY_STATION, SecurityStationScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.AUTO_CRAFTING, LogisticsCraftingTableScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.STATISTICS, StatisticsScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.FLUID_SINK, FluidBasicScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.FLUID_TERMINUS, FluidTerminusScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.SATELLITE, SatellitePipeScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.FIREWALL, FirewallScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.FREQ_CARD, FreqCardContentScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.SIMPLE_FILTER, SimpleFilterScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.FLUID_SUPPLIER_MODULE, FluidSupplierModuleScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.CRAFTING_MODULE, CraftingPipeScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.SNEAKY_DIRECTION, SneakyConfiguratorScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.ACTIVE_SUPPLIER, SupplierPipeScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.INV_SYS_CON, InvSysConnectorScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.PIPE_CONTROLLER, PipeControllerScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.ITEM_AMOUNT_SIGN, ItemAmountSignCreationScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.REQUEST_TABLE, RequestTableScreen::new);
        // The screen is generic in its menu -- the MK2 subclass narrows it -- so the plain
        // orderer has to name the type argument that a bare reference cannot infer.
        deferredRegister.registerScreen(LPMenuTypes.ORDERER, NormalOrdererScreen<OrdererMenu>::new);
        deferredRegister.registerScreen(LPMenuTypes.ORDERER_MK2, NormalMk2OrdererScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.FLUID_ORDERER, FluidOrdererScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.CHASSIS, ChassisPipeScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.ITEM_SINK, ItemSinkScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.PROVIDER, ProviderScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.ORE_DICT_ITEM_SINK, OreDictItemSinkScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.STRING_BASED_ITEM_SINK, StringBasedItemSinkScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.ADVANCED_EXTRACTOR, AdvancedExtractorScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.HUD_SETTINGS, HUDSettingsScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.FLUID_SUPPLIER, FluidSupplierPipeScreen::new);
        deferredRegister.registerScreen(LPMenuTypes.FLUID_SUPPLIER_MK2, FluidSupplierMk2PipeScreen::new);

        deferredRegister.register(modEventBus);
    }
}
