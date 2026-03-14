package net.itg.rigle.network.payload;

import java.util.Optional;
import java.util.UUID;
import net.itg.rigle.RigleMod;
import net.itg.rigle.network.RigleNetworkCodecs;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record RigleAnimationSyncPayload(
    UUID playerUuid,
    Optional<Identifier> thirdPersonAnimationId,
    Optional<Identifier> firstPersonAnimationId
) implements CustomPayload {
    public static final Id<RigleAnimationSyncPayload> ID = new Id<>(Identifier.of(RigleMod.MOD_ID, "animation_sync"));
    public static final PacketCodec<RegistryByteBuf, RigleAnimationSyncPayload> CODEC = PacketCodec.ofStatic(
        RigleAnimationSyncPayload::write,
        RigleAnimationSyncPayload::read
    );

    private static RigleAnimationSyncPayload read(RegistryByteBuf buf) {
        return new RigleAnimationSyncPayload(
            RigleNetworkCodecs.readUuid(buf),
            RigleNetworkCodecs.readOptionalIdentifier(buf),
            RigleNetworkCodecs.readOptionalIdentifier(buf)
        );
    }

    private static void write(RegistryByteBuf buf, RigleAnimationSyncPayload payload) {
        RigleNetworkCodecs.writeUuid(buf, payload.playerUuid());
        RigleNetworkCodecs.writeOptionalIdentifier(buf, payload.thirdPersonAnimationId());
        RigleNetworkCodecs.writeOptionalIdentifier(buf, payload.firstPersonAnimationId());
    }

    @Override
    public Id<RigleAnimationSyncPayload> getId() {
        return ID;
    }
}
