package net.itg.rigle.network.payload;

import net.itg.rigle.RigleMod;
import net.itg.rigle.api.animation.RiglePlayRequest;
import net.itg.rigle.api.animation.RiglePlaySettings;
import net.itg.rigle.network.RigleNetworkCodecs;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record RigleAnimationRequestPayload(Identifier animationId, RiglePlaySettings settings) implements CustomPayload {
    public static final Id<RigleAnimationRequestPayload> ID = new Id<>(Identifier.of(RigleMod.MOD_ID, "animation_request"));
    public static final PacketCodec<RegistryByteBuf, RigleAnimationRequestPayload> CODEC = PacketCodec.ofStatic(
        RigleAnimationRequestPayload::write,
        RigleAnimationRequestPayload::read
    );

    private static RigleAnimationRequestPayload read(RegistryByteBuf buf) {
        return new RigleAnimationRequestPayload(
            RigleNetworkCodecs.readIdentifier(buf),
            RigleNetworkCodecs.readPlaySettings(buf)
        );
    }

    private static void write(RegistryByteBuf buf, RigleAnimationRequestPayload payload) {
        RigleNetworkCodecs.writeIdentifier(buf, payload.animationId());
        RigleNetworkCodecs.writePlaySettings(buf, payload.settings());
    }

    @Override
    public Id<RigleAnimationRequestPayload> getId() {
        return ID;
    }

    public RiglePlayRequest toPlayRequest() {
        return new RiglePlayRequest(this.animationId, this.settings);
    }
}
