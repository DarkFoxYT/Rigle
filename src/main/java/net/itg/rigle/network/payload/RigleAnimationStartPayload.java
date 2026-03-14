package net.itg.rigle.network.payload;

import java.util.UUID;
import net.itg.rigle.RigleMod;
import net.itg.rigle.api.animation.RiglePlayRequest;
import net.itg.rigle.api.animation.RiglePlaySettings;
import net.itg.rigle.network.RigleNetworkCodecs;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record RigleAnimationStartPayload(UUID playerUuid, Identifier animationId, RiglePlaySettings settings) implements CustomPayload {
    public static final Id<RigleAnimationStartPayload> ID = new Id<>(Identifier.of(RigleMod.MOD_ID, "animation_start"));
    public static final PacketCodec<RegistryByteBuf, RigleAnimationStartPayload> CODEC = PacketCodec.ofStatic(
        RigleAnimationStartPayload::write,
        RigleAnimationStartPayload::read
    );

    private static RigleAnimationStartPayload read(RegistryByteBuf buf) {
        return new RigleAnimationStartPayload(
            RigleNetworkCodecs.readUuid(buf),
            RigleNetworkCodecs.readIdentifier(buf),
            RigleNetworkCodecs.readPlaySettings(buf)
        );
    }

    private static void write(RegistryByteBuf buf, RigleAnimationStartPayload payload) {
        RigleNetworkCodecs.writeUuid(buf, payload.playerUuid());
        RigleNetworkCodecs.writeIdentifier(buf, payload.animationId());
        RigleNetworkCodecs.writePlaySettings(buf, payload.settings());
    }

    @Override
    public Id<RigleAnimationStartPayload> getId() {
        return ID;
    }

    public RiglePlayRequest toPlayRequest() {
        return new RiglePlayRequest(this.animationId, this.settings);
    }
}
