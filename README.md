# PvP Manager Mystrix

Gestor **global** de PvP para servidor Fabric 1.21.1.

## Características

- Solo servidor: los clientes no necesitan instalar el mod.
- PvP global para todas las dimensiones.
- Estado runtime controlado manualmente.
- Arranca con PvP desactivado en cada inicio.
- No modifica `server.properties`.
- Bloquea daño directo e indirecto atribuible a jugadores mediante Fabric API.
- Las comprobaciones vanilla de `MinecraftServer#isPvpAllowed()` usan el estado del mod.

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
