package logisticspipes.client.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import org.jspecify.annotations.Nullable;

import logisticspipes.modules.ChassisModule;
import logisticspipes.pipes.PipeLogisticsChassis;
import logisticspipes.pipes.basic.CoreRoutedPipe;
import logisticspipes.pipes.basic.CoreUnroutedPipe;
import logisticspipes.routing.IRouter;
import logisticspipes.routing.ServerRouter;
import logisticspipes.world.level.block.entity.LogisticsGenericPipeBlockEntity;

public class PipeDebugEntry implements DebugScreenEntry {

    private static final DebugGroup GROUP = DebugGroup.Builder.titled("Logistics Pipes")
        .withAccentColor(0xFA00B7)
        .build();
    private static final double RANGE = 20.0;

    @Override
    public void display(DebugScreenDisplayer displayer, @Nullable Level level, @Nullable LevelChunk clientChunk,
        @Nullable LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity camera = minecraft.getCameraEntity();
        if (camera == null || minecraft.level == null) {
            return;
        }
        HitResult hit = camera.pick(RANGE, 0.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        CoreUnroutedPipe serverPipe = level instanceof ServerLevel serverLevel
            ? pipeAt(serverLevel.getChunkSource().chunkMap.getVisibleChunkIfPresent(ChunkPos.pack(pos)), pos)
            : null;
        CoreUnroutedPipe pipe = serverPipe != null ? serverPipe : pipeAt(minecraft.level.getBlockEntity(pos));
        if (pipe == null) {
            return;
        }

        displayer.addFactToGroup(GROUP, "Pipe",
            fact -> fact.value(BuiltInRegistries.ITEM.getKey(pipe.item).toString()));
        displayer.addFactToGroup(GROUP, "Items in transit", fact -> fact.value(pipe.transport.items.size()));
        if (pipe instanceof PipeLogisticsChassis chassis) {
            ChassisModule modules = chassis.getModules();
            int size = chassis.getChassisSize();
            int installed = 0;
            for (int slot = 0; slot < size; slot++) {
                if (modules.hasModule(slot)) {
                    installed++;
                }
            }
            int count = installed;
            displayer.addFactToGroup(GROUP, "Modules", fact -> fact.value(count).text(" / ").value(size));
        }
        if (serverPipe instanceof CoreRoutedPipe routed) {
            IRouter router = routed.getRouterIfCreated();
            if (router != null) {
                displayer.addFactToGroup(GROUP, "Router ID", fact -> fact.value(router.getSimpleID()));
                displayer.addFactToGroup(GROUP, "Router UUID", fact -> fact.value(router.getId().toString()));
                if (router instanceof ServerRouter serverRouter) {
                    // A finished table replaces the list whole, so its size is safe to read here.
                    displayer.addFactToGroup(GROUP, "Reachable routers",
                        fact -> fact.value(serverRouter.routeCosts.size()));
                }
            }
        }
    }

    private static @Nullable CoreUnroutedPipe pipeAt(@Nullable ChunkHolder holder, BlockPos pos) {
        LevelChunk chunk = holder != null ? holder.getTickingChunk() : null;
        return chunk != null ? pipeAt(chunk.getBlockEntity(pos)) : null;
    }

    private static @Nullable CoreUnroutedPipe pipeAt(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof LogisticsGenericPipeBlockEntity pipeBlockEntity ? pipeBlockEntity.pipe : null;
    }
}
