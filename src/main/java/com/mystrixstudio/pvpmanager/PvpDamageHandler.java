package com.mystrixstudio.pvpmanager;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;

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

        if (!(victim instanceof ServerPlayer victimPlayer)) {
            return true;
        }

        Player responsiblePlayer = findResponsiblePlayer(source);
        if (responsiblePlayer == null) {
            return true;
        }

        // PvP desactivado bloquea únicamente daño causado por OTRO jugador.
        // El daño auto-infligido sigue siendo válido.
        return responsiblePlayer.getUUID().equals(victimPlayer.getUUID());
    }

    static Player findResponsiblePlayer(DamageSource source) {
        Player causingPlayer = findResponsiblePlayer(
                source.getEntity(),
                Collections.newSetFromMap(new IdentityHashMap<>()),
                0
        );

        if (causingPlayer != null) {
            return causingPlayer;
        }

        return findResponsiblePlayer(
                source.getDirectEntity(),
                Collections.newSetFromMap(new IdentityHashMap<>()),
                0
        );
    }

    private static Player findResponsiblePlayer(
            Entity entity,
            Set<Entity> visited,
            int depth
    ) {
        if (entity == null || depth > MAX_OWNER_DEPTH || !visited.add(entity)) {
            return null;
        }

        if (entity instanceof Player player) {
            return player;
        }

        if (entity instanceof TraceableEntity traceable) {
            Entity owner = traceable.getOwner();
            if (owner != entity) {
                Player player = findResponsiblePlayer(owner, visited, depth + 1);
                if (player != null) {
                    return player;
                }
            }
        }

        if (entity instanceof OwnableEntity ownable) {
            LivingEntity owner = ownable.getOwner();
            if (owner != entity) {
                Player player = findResponsiblePlayer(owner, visited, depth + 1);
                if (player != null) {
                    return player;
                }
            }
        }

        return null;
    }
}
