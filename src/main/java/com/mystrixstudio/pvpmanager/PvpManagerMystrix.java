package com.mystrixstudio.pvpmanager;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PvpManagerMystrix implements ModInitializer {
    public static final String MOD_ID = "pvpmanagermystrix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        boolean persistedState = PvpStateStorage.load();
        GlobalPvpManager.initialize(persistedState);

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> PvpCommands.register(dispatcher)
        );

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(PvpDamageHandler::allowDamage);

        // Guardado adicional en un apagado normal. Los cambios ya se persisten
        // inmediatamente, por lo que un crash también conserva el último estado
        // que haya llegado a escribirse correctamente.
        ServerLifecycleEvents.SERVER_STOPPING.register(
                server -> GlobalPvpManager.persistCurrentState()
        );

        LOGGER.info(
                "PvP Manager Mystrix inicializado. Estado global restaurado: {}. Archivo: {}",
                persistedState ? "ACTIVADO" : "DESACTIVADO",
                PvpStateStorage.stateFile()
        );
    }
}
