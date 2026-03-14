package net.itg.rigle.network;

import java.util.Optional;
import java.util.UUID;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RigleFirstPersonTarget;
import net.itg.rigle.api.animation.RigleLoopMode;
import net.itg.rigle.api.animation.RiglePlaySettings;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.util.Identifier;

public final class RigleNetworkCodecs {
    private RigleNetworkCodecs() {
    }

    public static void writeUuid(RegistryByteBuf buf, UUID value) {
        buf.writeUuid(value);
    }

    public static UUID readUuid(RegistryByteBuf buf) {
        return buf.readUuid();
    }

    public static void writeIdentifier(RegistryByteBuf buf, Identifier value) {
        buf.writeIdentifier(value);
    }

    public static Identifier readIdentifier(RegistryByteBuf buf) {
        return buf.readIdentifier();
    }

    public static void writeOptionalIdentifier(RegistryByteBuf buf, Optional<Identifier> value) {
        buf.writeBoolean(value.isPresent());
        value.ifPresent(buf::writeIdentifier);
    }

    public static Optional<Identifier> readOptionalIdentifier(RegistryByteBuf buf) {
        return buf.readBoolean() ? Optional.of(buf.readIdentifier()) : Optional.empty();
    }

    public static void writePlaySettings(RegistryByteBuf buf, RiglePlaySettings settings) {
        buf.writeEnumConstant(settings.category());
        buf.writeEnumConstant(settings.loopMode());
        buf.writeFloat(settings.speedMultiplier());
        buf.writeFloat(settings.blendInSeconds());
        buf.writeFloat(settings.blendOutSeconds());
        buf.writeVarInt(settings.priority());
        buf.writeBoolean(settings.canInterrupt());
        buf.writeBoolean(settings.overrideVanillaMovement());
        buf.writeBoolean(settings.queueIfBlocked());
        buf.writeEnumConstant(settings.firstPersonTarget());
    }

    public static RiglePlaySettings readPlaySettings(RegistryByteBuf buf) {
        return new RiglePlaySettings(
            buf.readEnumConstant(RigleAnimationCategory.class),
            buf.readEnumConstant(RigleLoopMode.class),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readVarInt(),
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readEnumConstant(RigleFirstPersonTarget.class)
        );
    }
}
