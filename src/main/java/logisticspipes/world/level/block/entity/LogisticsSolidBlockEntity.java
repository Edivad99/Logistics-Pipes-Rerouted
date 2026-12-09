package logisticspipes.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import org.jspecify.annotations.Nullable;

import logisticspipes.interfaces.IRotationProvider;
import logisticspipes.network.to_server.block.RequestBlockRotationMessage;

public class LogisticsSolidBlockEntity extends BlockEntity implements IRotationProvider {

    public int rotation = 0;
    private boolean init = false;

    public LogisticsSolidBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        rotation = input.getIntOr("rotation", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("rotation", rotation);
    }

    public void clientTick() {
        if (!init) {
            ClientPacketDistributor.sendToServer(new RequestBlockRotationMessage(getBlockPos()));
            init = true;
        }
    }

    public void serverTick() {
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
    }

    public void onBlockBreak() {
    }

    /**
     * Runs while the block entity is still attached, unlike
     * {@code affectNeighborsAfterRemoval}, so anything that touches it on removal goes here.
     */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        onBlockBreak();
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public int getRotation() {
        return rotation;
    }

    @Override
    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    public boolean isActive() {
        return false;
    }

    public void notifyOfBlockChange() {
    }

    public BlockPos getPos() {
        return getBlockPos();
    }

    @Nullable
    public Level getLevelForHUD() {
        return level;
    }
}
