package logisticspipes;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.DevUtil;

/**
 * Brings the game far enough up for tests that touch items, fluids or their components.
 *
 * <p>Shared because binding the components is easy to forget and fails far from its cause: every
 * {@code ItemStack} constructor throws {@code Components not bound yet} instead of anything that
 * points here.
 */
public final class TestBootstrap {

    private static boolean booted = false;

    private TestBootstrap() {
    }

    public static synchronized void boot() {
        if (booted) {
            return;
        }
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        bindDefaultComponents();
        booted = true;
    }

    /**
     * 26.1 made an item's default components registry-dependent: they are assembled from
     * {@link BuiltInRegistries#DATA_COMPONENT_INITIALIZERS} while a datapack loads and only then
     * bound onto the registry holders. There is no server here to run that load, so bind them
     * against the vanilla lookup -- the same thing {@code ReloadableServerResources} does.
     */
    private static void bindDefaultComponents() {
        // NeoForge asserts in dev that every default component value implements equals/hashCode. It
        // whitelists HolderSet.Named, but a lookup without loaded tags hands the initializers the
        // anonymous subclass from HolderSet.emptyNamed, whose class object is not the whitelisted
        // one, so the assert fires on vanilla's own data. Off for the duration of the build; the
        // components themselves are vanilla's and are not what these tests are checking.
        boolean runningInIde = DevUtil.IS_RUNNING_IN_IDE;
        DevUtil.IS_RUNNING_IN_IDE = false;
        try {
            BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
                .forEach(DataComponentInitializers.PendingComponents::apply);
        } finally {
            DevUtil.IS_RUNNING_IN_IDE = runningInIde;
        }
    }
}
