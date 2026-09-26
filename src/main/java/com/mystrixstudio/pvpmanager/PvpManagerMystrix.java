package com.mystrixstudio.pvpmanager;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PvpManagerMystrix implements ModInitializer {
    public static final String MOD_ID = "pvpmanagermystrix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        GlobalPvpManager.reset();

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> PvpCommands.register(dispatcher)
        );

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(PvpDamageHandler::allowDamage);

        LOGGER.info("PvP Manager Mystrix inicializado. PvP global DESACTIVADO por defecto.");
    }
}
