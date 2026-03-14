package net.itg.rigle.network.payload;

import java.util.Optional;
import java.util.UUID;
import net.itg.rigle.RigleMod;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.network.RigleNetworkCodecs;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record RigleAnimationStopPayload(UUID playerUuid, Optional<Identifier> animationId, RigleAnimationCategory category) implements CustomPayload {
    public static final Id<RigleAnimationStopPayload> ID = new Id<>(Identifier.of(RigleMod.MOD_ID, "animation_stop"));
    public static final PacketCodec<RegistryByteBuf, RigleAnimationStopPayload> CODEC = PacketCodec.ofStatic(
        RigleAnimationStopPayload::write,
        RigleAnimationStopPayload::read
    );

    private static RigleAnimationStopPayload read(RegistryByteBuf buf) {
        return new RigleAnimationStopPayload(
            RigleNetworkCodecs.readUuid(buf),
            RigleNetworkCodecs.readOptionalIdentifier(buf),
            buf.readEnumConstant(RigleAnimationCategory.class)
        );
    }

    private static void write(RegistryByteBuf buf, RigleAnimationStopPayload payload) {
        RigleNetworkCodecs.writeUuid(buf, payload.playerUuid());
        RigleNetworkCodecs.writeOptionalIdentifier(buf, payload.animationId());
        buf.writeEnumConstant(payload.category());
    }

    @Override
    public Id<RigleAnimationStopPayload> getId() {
        return ID;
    }
}
