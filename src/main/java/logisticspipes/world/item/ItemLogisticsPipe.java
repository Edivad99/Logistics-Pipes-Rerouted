package logisticspipes.world.item;

import java.util.Optional;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import logisticspipes.LogisticsPipes;
import logisticspipes.interfaces.ITubeOrientation;
import logisticspipes.pipes.basic.CoreMultiBlockPipe;
import logisticspipes.pipes.basic.CoreUnroutedPipe;
import logisticspipes.world.level.block.LPBlocks;
import logisticspipes.world.level.block.LogisticsGenericPipeBlock;

/**
 * A logistics pipe Item
 */
public class ItemLogisticsPipe extends LogisticsItem {

    @Setter
    @Getter
    @Nullable
    private CoreUnroutedPipe dummyPipe;

    public ItemLogisticsPipe(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        InteractionHand hand = context.getHand();
        Direction facing = context.getClickedFace();
        Block block = LPBlocks.PIPE.get();

        BlockState iblockstate = level.getBlockState(pos);

        if (!iblockstate.canBeReplaced()) {
            pos = pos.relative(facing);
        }

        ItemStack itemstack = player.getItemInHand(hand);

        if (itemstack.isEmpty()) {
            return InteractionResult.FAIL;
        }

        if (!dummyPipe.isMultiBlock()) {
            if (player.mayUseItemAt(pos, facing, itemstack) && level.isEmptyBlock(pos)) {
                CoreUnroutedPipe pipe = LogisticsGenericPipeBlock.createPipe(this);

                if (pipe == null) {
                    LogisticsPipes.LOG.warn("Pipe failed to create during placement at {},{},{}", pos.getX(),
                        pos.getY(), pos.getZ());
                    return InteractionResult.PASS;
                }

                if (LogisticsGenericPipeBlock.placePipe(pipe, level, pos, block, null)) {
                    BlockState state = level.getBlockState(pos);
                    if (state.is(block)) {
                        //setTileEntityNBT(world, player, pos, stack);
                        block.setPlacedBy(level, pos, state, player, itemstack);

                        if (player instanceof ServerPlayer) {
                            CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer) player, pos, itemstack);
                        }

                        BlockState newBlockState = level.getBlockState(pos);
                        BlockSoundSet sounds = newBlockState.getSounds(level, pos, player);
                        Optional<Holder<SoundEvent>> placeSound = sounds.placeSound();
                        if (placeSound.isPresent()) {
                            level.playSound(player, pos, placeSound.get(), SoundSource.BLOCKS,
                                (sounds.volume() + 1.0F) / 2.0F,
                                sounds.pitch() * 0.8F);
                        }

                        itemstack.shrink(1);
                    }
                }

                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.FAIL;
            }
        } else {
            CoreMultiBlockPipe multiPipe = (CoreMultiBlockPipe) dummyPipe;
            ITubeOrientation orientation = multiPipe.getTubeOrientation(player, pos.getX(), pos.getZ());
            if (orientation == null) {
                return InteractionResult.FAIL;
            }
            BlockPos placeAt = pos.offset(orientation.getOffset());
            boolean isFreeSpace = multiPipe.fitsAt(level, placeAt, orientation,
                target -> player.mayUseItemAt(target, facing, itemstack));
            if (isFreeSpace) {
                CoreUnroutedPipe pipe = LogisticsGenericPipeBlock.createPipe(this);

                if (pipe == null) {
                    LogisticsPipes.LOG.warn("Pipe failed to create during placement at {},{},{}", pos.getX(),
                        pos.getY(), pos.getZ());
                    return InteractionResult.SUCCESS;
                }

                if (LogisticsGenericPipeBlock.placePipe(pipe, level, placeAt, block, orientation)) {
                    BlockState state = level.getBlockState(placeAt);
                    if (state.getBlock() == block) {
                        //setTileEntityNBT(world, player, pos, stack);
                        block.setPlacedBy(level, pos, state, player, itemstack);

                        if (player instanceof ServerPlayer) {
                            CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer) player, placeAt,
                                itemstack);
                        }

                        BlockState newBlockState = level.getBlockState(placeAt);
                        BlockSoundSet sounds = newBlockState.getSounds(level, placeAt, player);
                        Optional<Holder<SoundEvent>> placeSound = sounds.placeSound();
                        if (placeSound.isPresent()) {
                            level.playSound(player, placeAt, placeSound.get(), SoundSource.BLOCKS,
                                (sounds.volume() + 1.0F) / 2.0F,
                                sounds.pitch() * 0.8F);
                        }

                        itemstack.shrink(1);
                    }
                }

                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.FAIL;
            }
        }
    }
}
