package logisticspipes.client.particle;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DeferredClientRegister;

import logisticspipes.LPConstants;
import logisticspipes.particle.LPParticleTypes;

public class LPParticleProviders {

    private static final DeferredClientRegister.ParticleProviders deferredRegister =
        new DeferredClientRegister.ParticleProviders(LPConstants.ID);

    private LPParticleProviders() {
    }

    public static void register(IEventBus modEventBus) {
        deferredRegister.registerSpriteRegistration(LPParticleTypes.SPARKLE, () -> SparkParticle.Provider::new);

        deferredRegister.register(modEventBus);
    }
}
