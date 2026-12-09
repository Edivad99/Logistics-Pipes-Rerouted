package logisticspipes.inventory.tank;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import org.jspecify.annotations.Nullable;

import logisticspipes.api.util.ITankUtil;

/**
 * LP's view of a neighbouring fluid inventory.
 *
 * <p>Indexed tanks with a fill and a drain. Each method opens a root transaction: callers are LP
 * tick logic reaching out to a neighbour's tanks, so there is no outer transaction to join.</p>
 */
public class TankUtil implements ITankUtil {

    private final ResourceHandler<FluidResource> fluidHandler;

    public TankUtil(ResourceHandler<FluidResource> fluidHandler) {
        this.fluidHandler = fluidHandler;
    }

    @Override
    public boolean containsTanks() {
        return fluidHandler.size() > 0;
    }

    @Override
    public int fill(FluidStack toFill, boolean doFill) {
        if (toFill.isEmpty()) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int filled = fluidHandler.insert(FluidResource.of(toFill), toFill.getAmount(), transaction);
            if (doFill) {
                transaction.commit();
            }
            return filled;
        }
    }

    @Override
    public @Nullable FluidStack drain(FluidStack wanted, boolean doDrain) {
        if (wanted.isEmpty()) {
            return null;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int drained = fluidHandler.extract(FluidResource.of(wanted), wanted.getAmount(), transaction);
            if (doDrain) {
                transaction.commit();
            }
            return drained == 0 ? null : wanted.copyWithAmount(drained);
        }
    }

    @Override
    public @Nullable FluidStack drain(int amount, boolean doDrain) {
        // No fluid named, so drain the first thing there is.
        FluidResource first = IntStream.range(0, fluidHandler.size())
            .mapToObj(fluidHandler::getResource)
            .filter(resource -> !resource.isEmpty())
            .findFirst()
            .orElse(FluidResource.EMPTY);
        if (first.isEmpty() || amount <= 0) {
            return null;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int drained = fluidHandler.extract(first, amount, transaction);
            if (doDrain) {
                transaction.commit();
            }
            return drained == 0 ? null : first.toStack(drained);
        }
    }

    @Override
    public Stream<FluidStack> tanks() {
        return IntStream.range(0, fluidHandler.size())
            .mapToObj(index -> FluidUtil.getStack(fluidHandler, index))
            .filter(stack -> !stack.isEmpty());
    }

    @Override
    public boolean canDrain(FluidResource fluid) {
        // The transaction is the simulation: extract one unit and drop it.
        try (Transaction transaction = Transaction.openRoot()) {
            return fluidHandler.extract(fluid, 1, transaction) > 0;
        }
    }

    @Override
    public int getFreeSpaceInsideTank(FluidResource type) {
        int free = 0;
        for (int i = 0; i < fluidHandler.size(); i++) {
            FluidResource content = fluidHandler.getResource(i);
            if (content.isEmpty()) {
                free += fluidHandler.getCapacityAsInt(i, type);
            } else if (content.equals(type)) {
                free += fluidHandler.getCapacityAsInt(i, content) - fluidHandler.getAmountAsInt(i);
            }
        }
        return free;
    }
}
