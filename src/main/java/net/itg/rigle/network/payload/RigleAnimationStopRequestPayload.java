package net.itg.rigle.network.payload;

import java.util.Optional;
import net.itg.rigle.RigleMod;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.network.RigleNetworkCodecs;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record RigleAnimationStopRequestPayload(Optional<Identifier> animationId, RigleAnimationCategory category) implements CustomPayload {
    public static final Id<RigleAnimationStopRequestPayload> ID = new Id<>(Identifier.of(RigleMod.MOD_ID, "animation_stop_request"));
    public static final PacketCodec<RegistryByteBuf, RigleAnimationStopRequestPayload> CODEC = PacketCodec.ofStatic(
        RigleAnimationStopRequestPayload::write,
        RigleAnimationStopRequestPayload::read
    );

    private static RigleAnimationStopRequestPayload read(RegistryByteBuf buf) {
        return new RigleAnimationStopRequestPayload(
            RigleNetworkCodecs.readOptionalIdentifier(buf),
            buf.readEnumConstant(RigleAnimationCategory.class)
        );
    }

    private static void write(RegistryByteBuf buf, RigleAnimationStopRequestPayload payload) {
        RigleNetworkCodecs.writeOptionalIdentifier(buf, payload.animationId());
        buf.writeEnumConstant(payload.category());
    }

    @Override
    public Id<RigleAnimationStopRequestPayload> getId() {
        return ID;
    }
}
