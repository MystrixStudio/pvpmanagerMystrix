package com.mystrixstudio.pvpmanager;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/**
 * Persistencia server-side del estado global de PvP.
 *
 * <p>El archivo se guarda en config/pvpmanagermystrix.json. Cada cambio se
 * escribe primero a un temporal, se fuerza a disco y después se reemplaza el
 * archivo final de forma atómica cuando el sistema de archivos lo permite.</p>
 */
public final class PvpStateStorage {
    private static final Path STATE_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pvpmanagermystrix.json");

    private static final Path TEMP_FILE = STATE_FILE.resolveSibling(
            STATE_FILE.getFileName() + ".tmp"
    );

    private PvpStateStorage() {
    }

    public static boolean load() {
        if (!Files.exists(STATE_FILE)) {
            PvpManagerMystrix.LOGGER.info(
                    "No existe estado previo de PvP. Se usará DESACTIVADO y se creará {}.",
                    STATE_FILE
            );
            save(false);
            return false;
        }

        try {
            String json = Files.readString(STATE_FILE, StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(json);

            if (!root.isJsonObject()) {
                throw new IllegalStateException("La raíz del archivo no es un objeto JSON");
            }

            JsonObject object = root.getAsJsonObject();
            JsonElement value = object.get("pvpEnabled");

            if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
                throw new IllegalStateException("Falta el booleano 'pvpEnabled'");
            }

            return value.getAsBoolean();
        } catch (Exception exception) {
            PvpManagerMystrix.LOGGER.error(
                    "No se pudo leer {}. Por seguridad, el PvP arrancará DESACTIVADO.",
                    STATE_FILE,
                    exception
            );

            // Repara el archivo con un estado seguro para evitar repetir el
            // mismo error en cada reinicio.
            save(false);
            return false;
        }
    }

    public static boolean save(boolean enabled) {
        String json = "{\n  \"pvpEnabled\": " + enabled + "\n}\n";
        byte[] data = json.getBytes(StandardCharsets.UTF_8);

        try {
            Files.createDirectories(STATE_FILE.getParent());

            try (FileChannel channel = FileChannel.open(
                    TEMP_FILE,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            )) {
                ByteBuffer buffer = ByteBuffer.wrap(data);
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
                channel.force(true);
            }

            try {
                Files.move(
                        TEMP_FILE,
                        STATE_FILE,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(
                        TEMP_FILE,
                        STATE_FILE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            return true;
        } catch (IOException exception) {
            PvpManagerMystrix.LOGGER.error(
                    "No se pudo guardar el estado global de PvP en {}.",
                    STATE_FILE,
                    exception
            );

            try {
                Files.deleteIfExists(TEMP_FILE);
            } catch (IOException cleanupException) {
                PvpManagerMystrix.LOGGER.warn(
                        "No se pudo eliminar el archivo temporal {}.",
                        TEMP_FILE,
                        cleanupException
                );
            }

            return false;
        }
    }

    public static Path stateFile() {
        return STATE_FILE;
    }
}
