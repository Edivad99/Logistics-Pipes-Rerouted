package logisticspipes.client.particle;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

import logisticspipes.LPConstants;
import logisticspipes.particle.LPParticleTypes;

public class LPParticleProviders {

    private static final DependentDeferredRegister.ParticleProviders deferredRegister =
        DependentDeferredRegister.createParticleProviders(LPConstants.ID);

    private LPParticleProviders() {
    }

    public static void register(IEventBus modEventBus) {
        deferredRegister.registerSpriteRegistration(LPParticleTypes.SPARKLE, SparkParticle.Provider::new);

        deferredRegister.register(modEventBus);
    }
}
