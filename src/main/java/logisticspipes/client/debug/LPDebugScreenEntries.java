package logisticspipes.client.debug;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import logisticspipes.LPConstants;

public class LPDebugScreenEntries {

    private static final DeferredRegister<DebugScreenEntry> deferredRegister =
        DeferredRegister.create(ClientRegistries.DEBUG_SCREEN_ENTRY, LPConstants.ID);

    private LPDebugScreenEntries() {
    }

    public static void register(IEventBus modEventBus) {
        deferredRegister.register("looking_at_pipe", PipeDebugEntry::new);

        deferredRegister.register(modEventBus);
    }
}
