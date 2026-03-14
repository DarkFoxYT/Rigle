package net.itg.rigle;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.itg.rigle.command.RigleCommand;
import net.itg.rigle.network.RigleNetworking;
import net.itg.rigle.runtime.RigleBuiltInContent;
import net.itg.rigle.runtime.RigleServerRuntime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RigleMod implements ModInitializer {
    public static final String MOD_ID = "rigle";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        RigleNetworking.registerCommon();
        RigleServerRuntime.register();
        CommandRegistrationCallback.EVENT.register(RigleCommand::register);
        RigleBuiltInContent.registerBuiltInAnimations();
    }
}
