# PvP Manager Mystrix

Gestor **global** de PvP para servidor Fabric 1.21.1.

## Características

- Solo servidor: los clientes no necesitan instalar el mod.
- PvP global para todas las dimensiones.
- Estado runtime controlado manualmente.
- Conserva el último estado tras reinicios, apagados y crashes.
- Persistencia inmediata en `config/pvpmanagermystrix.json`.
- Escritura mediante archivo temporal + reemplazo atómico cuando el sistema de archivos lo permite.
- Si no existe configuración previa, el primer arranque usa PvP desactivado.
- Si el archivo es ilegible o inválido, arranca con PvP desactivado por seguridad.
- No modifica `server.properties`.
- Bloquea daño directo e indirecto atribuible a otros jugadores mediante Fabric API.
- Las comprobaciones vanilla de `MinecraftServer#isPvpAllowed()` usan el estado del mod.

## Persistencia

El archivo generado tiene esta forma:

```json
{
  "pvpEnabled": true
}
```

Cada vez que se ejecuta un comando que cambia el estado, el nuevo valor se guarda
inmediatamente. También se realiza un guardado adicional durante un apagado normal.

## Comandos

Requieren nivel de permiso 2 (operador):

- `/pvp activar`
- `/pvp desactivar`
- `/pvp alternar`
- `/pvp estado`
- `/pvp on`
- `/pvp off`

Ejecutar `/pvp` sin argumentos también muestra el estado.

## Compatibilidad

- Minecraft: 1.21.1
- Fabric Loader: >= 0.19.5
- Fabric API: >= 0.116.17+1.21.1
- Java: 21

## Nota sobre atribución de daño

El filtro reconoce golpes de jugador y entidades cuyo propietario puede resolverse
server-side, incluyendo proyectiles, TNT, nubes de efecto y entidades domesticadas.
Daños ambientales que ya no conservan una referencia fiable al jugador que los originó
(por ejemplo, fuego persistente después de perderse la atribución) se consideran daño
ambiental y no se cancelan.
