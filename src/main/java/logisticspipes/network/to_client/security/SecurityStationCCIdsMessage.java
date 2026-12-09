package logisticspipes.network.to_client.security;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import net.neoforged.neoforge.network.handling.IPayloadContext;

import logisticspipes.LPConstants;
import logisticspipes.network.TargetLookup;
import logisticspipes.world.level.block.entity.LogisticsSecurityBlockEntity;

/**
 * The computer ids a security station excludes.
 */
public record SecurityStationCCIdsMessage(BlockPos pos, List<Integer> excludedIds)
    implements CustomPacketPayload {

    public static final Type<SecurityStationCCIdsMessage> TYPE =
        new Type<>(LPConstants.rl("security_station_cc_ids"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SecurityStationCCIdsMessage> STREAM_CODEC =
        StreamCodec.composite(
            BlockPos.STREAM_CODEC, SecurityStationCCIdsMessage::pos,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), SecurityStationCCIdsMessage::excludedIds,
            SecurityStationCCIdsMessage::new);

    public static void handle(SecurityStationCCIdsMessage message, IPayloadContext context) {
        final LogisticsSecurityBlockEntity station =
            TargetLookup.blockEntityAt(context.player(), message.pos, LogisticsSecurityBlockEntity.class);
        if (station != null) {
            station.setExcludedCC(message.excludedIds);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
