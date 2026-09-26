package com.mystrixstudio.pvpmanager;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Estado autoritativo del PvP global del servidor.
 *
 * <p>El valor se mantiene en memoria durante la ejecución y se persiste
 * inmediatamente en disco cada vez que cambia. No modifica server.properties.</p>
 */
public final class GlobalPvpManager {
    private static final AtomicBoolean ENABLED = new AtomicBoolean(false);

    private GlobalPvpManager() {
    }

    public static boolean isEnabled() {
        return ENABLED.get();
    }

    /**
     * Inicializa el estado desde almacenamiento sin volver a escribir el archivo.
     */
    static void initialize(boolean enabled) {
        ENABLED.set(enabled);
    }

    public static boolean setEnabled(boolean enabled) {
        boolean previous = ENABLED.getAndSet(enabled);
        boolean changed = previous != enabled;

        if (changed) {
            persist(enabled);
        }

        return changed;
    }

    public static boolean enable() {
        return setEnabled(true);
    }

    public static boolean disable() {
        return setEnabled(false);
    }

    public static boolean toggle() {
        while (true) {
            boolean current = ENABLED.get();
            boolean next = !current;

            if (ENABLED.compareAndSet(current, next)) {
                persist(next);
                return next;
            }
        }
    }

    public static boolean persistCurrentState() {
        return PvpStateStorage.save(ENABLED.get());
    }

    private static void persist(boolean enabled) {
        if (!PvpStateStorage.save(enabled)) {
            PvpManagerMystrix.LOGGER.error(
                    "El estado de PvP cambió en memoria a {}, pero no pudo persistirse en disco.",
                    enabled ? "ACTIVADO" : "DESACTIVADO"
            );
        }
    }
}
