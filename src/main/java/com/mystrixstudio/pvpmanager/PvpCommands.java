package com.mystrixstudio.pvpmanager;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public final class PvpCommands {
    private static final int ADMIN_PERMISSION_LEVEL = 2;

    private PvpCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("pvp")
                        .requires(source -> source.hasPermission(ADMIN_PERMISSION_LEVEL))
                        .executes(context -> sendStatus(context.getSource()))
                        .then(Commands.literal("activar")
                                .executes(context -> setState(context.getSource(), true)))
                        .then(Commands.literal("desactivar")
                                .executes(context -> setState(context.getSource(), false)))
                        .then(Commands.literal("alternar")
                                .executes(context -> toggle(context.getSource())))
                        .then(Commands.literal("estado")
                                .executes(context -> sendStatus(context.getSource())))
                        .then(Commands.literal("on")
                                .executes(context -> setState(context.getSource(), true)))
                        .then(Commands.literal("off")
                                .executes(context -> setState(context.getSource(), false)))
        );
    }

    private static int setState(CommandSourceStack source, boolean enabled) {
        boolean changed = GlobalPvpManager.setEnabled(enabled);

        if (!changed) {
            source.sendSystemMessage(statusMessage());
            return Command.SINGLE_SUCCESS;
        }

        broadcastStateChange(source, enabled);
        return Command.SINGLE_SUCCESS;
    }

    private static int toggle(CommandSourceStack source) {
        boolean enabled = GlobalPvpManager.toggle();
        broadcastStateChange(source, enabled);
        return Command.SINGLE_SUCCESS;
    }

    private static int sendStatus(CommandSourceStack source) {
        source.sendSystemMessage(statusMessage());
        return Command.SINGLE_SUCCESS;
    }

    private static void broadcastStateChange(CommandSourceStack source, boolean enabled) {
        Component message = stateChangedMessage(enabled);
        source.getServer().getPlayerList().broadcastSystemMessage(message, false);

        if (!(source.getEntity() instanceof ServerPlayer)) {
            source.sendSystemMessage(message);
        }
    }

    private static Component statusMessage() {
        boolean enabled = GlobalPvpManager.isEnabled();

        return prefix()
                .append(Component.literal("Estado global: ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(enabled ? "ACTIVADO" : "DESACTIVADO")
                        .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    private static Component stateChangedMessage(boolean enabled) {
        return prefix()
                .append(Component.literal("PvP global ")
                        .withStyle(ChatFormatting.GRAY))
                .append(Component.literal(enabled ? "ACTIVADO" : "DESACTIVADO")
                        .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED))
                .append(Component.literal(".").withStyle(ChatFormatting.GRAY));
    }

    private static MutableComponent prefix() {
        return Component.literal("[PvP] ").withStyle(ChatFormatting.GOLD);
    }
}
