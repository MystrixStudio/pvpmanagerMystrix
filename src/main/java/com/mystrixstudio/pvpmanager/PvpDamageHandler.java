package com.mystrixstudio.pvpmanager;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Filtro server-side para impedir daño PvP cuando el estado global está apagado.
 *
 * <p>Además de golpes directos, resuelve propietarios de entidades trazables
 * (proyectiles, TNT, nubes de efecto, etc.) y entidades domesticables.</p>
 */
public final class PvpDamageHandler {
    private static final int MAX_OWNER_DEPTH = 8;

    private PvpDamageHandler() {
    }

    public static boolean allowDamage(LivingEntity victim, DamageSource source, float amount) {
        if (GlobalPvpManager.isEnabled()) {
            return true;
        }

        if (!(victim instanceof ServerPlayer)) {
            return true;
        }

        return !isPlayerCaused(source);
    }

    static boolean isPlayerCaused(DamageSource source) {
        Set<Entity> visited = Collections.newSetFromMap(new IdentityHashMap<>());

        return isControlledByPlayer(source.getEntity(), visited, 0)
                || isControlledByPlayer(source.getDirectEntity(), visited, 0);
    }

    private static boolean isControlledByPlayer(
            @Nullable Entity entity,
            Set<Entity> visited,
            int depth
    ) {
        if (entity == null || depth > MAX_OWNER_DEPTH || !visited.add(entity)) {
            return false;
        }

        if (entity instanceof Player) {
            return true;
        }

        if (entity instanceof TraceableEntity traceable) {
            Entity owner = traceable.getOwner();
            if (owner != entity && isControlledByPlayer(owner, visited, depth + 1)) {
                return true;
            }
        }

        if (entity instanceof OwnableEntity ownable) {
            LivingEntity owner = ownable.getOwner();
            if (owner != entity && isControlledByPlayer(owner, visited, depth + 1)) {
                return true;
            }
        }

        return false;
    }
}
