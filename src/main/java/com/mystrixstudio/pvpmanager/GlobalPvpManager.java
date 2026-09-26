package com.mystrixstudio.pvpmanager;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Estado autoritativo del PvP global del servidor.
 *
 * <p>El valor se mantiene únicamente en memoria y arranca desactivado
 * en cada inicio del servidor. No modifica server.properties.</p>
 */
public final class GlobalPvpManager {
    private static final AtomicBoolean ENABLED = new AtomicBoolean(false);

    private GlobalPvpManager() {
    }

    public static boolean isEnabled() {
        return ENABLED.get();
    }

    public static boolean setEnabled(boolean enabled) {
        return ENABLED.getAndSet(enabled) != enabled;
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
                return next;
            }
        }
    }

    public static void reset() {
        ENABLED.set(false);
    }
}
