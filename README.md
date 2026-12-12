# CobbleCruise

Piloto automático al montar Pokémon de **Cobblemon 1.7.3**, en Minecraft 1.21.1, para **Fabric** y **NeoForge**.

## Cómo se usa

1. Monta un Pokémon tuyo como conductor.
2. Pulsa **U**. El Pokémon **mantiene la dirección que llevas pulsada en ese momento**: adelante, atrás, a un lado o
   en diagonal. Si no pulsas nada, va hacia delante.
3. **Mueve el ratón para dirigirlo.** La dirección es relativa a donde miras.
4. Si con el modo activo pulsas otra dirección, esa pasa a ser la nueva dirección fija al soltarla. Por ejemplo, vas
   hacia delante, tocas la A y te quedas yendo a la izquierda.
5. Pulsa **U** otra vez para apagarlo.

Funciona **volando, nadando, buceando y en tierra**. Por seguridad también se apaga solo si te bajas, cambias de
dimensión o te desconectas. Al activarlo y al desactivarlo aparece un aviso corto encima de la barra de objetos.

Es **solo de cliente**: no hace falta instalarlo en el servidor.

La tecla se cambia en *Opciones → Controles → CobbleCruise*. La U viene por defecto porque está libre en los modpacks
de Cobblemon revisados; la R es la de sacar o guardar Pokémon de Cobblemon.

### Qué direcciones permite cada montura

El mod mantiene la dirección pulsada; lo que el Pokémon hace con ella lo decide Cobblemon, igual que si mantuvieras las
teclas a mano. Lo medido en las pruebas:

| Montura (comportamiento de Cobblemon) | Adelante | Atrás | De lado |
|---|---|---|---|
| Volar, p. ej. Charizard (`air/bird`) | ✅ | solo frena hasta pararse | ❌ |
| Tierra, p. ej. Charizard andando (`land/horse`) | ✅ | ✅ (despacio) | ❌ |
| Superficie del agua, p. ej. Lapras (`liquid/boat`) | ✅ | (no medido) | (no medido) |
| Buceo, p. ej. Blastoise (`liquid/submarine`) | ✅ | frena y luego retrocede | ✅ |

## Configuración: `config/sf_cobblecruise.json`

```json
{
  "allowOnLand": true
}
```

Con `allowOnLand` en `false`, en tierra el piloto **se pausa** sin apagarse y vuelve a funcionar al despegar o al
entrar al agua. El archivo se relee cada vez que activas el modo.

## Compilar y probar

```
./gradlew build                 # jars en fabric/build/libs y neoforge/build/libs
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```

| | Versión |
|---|---|
| Minecraft / Java | 1.21.1 / 21 |
| Fabric Loader / Fabric API | 0.19.3 / 0.116.17+1.21.1 |
| NeoForge | 21.1.265 (la última para 1.21.1 a 2026-10-28) |
| Cobblemon | 1.7.3+1.21.1 (dependencia, no va incluido) |
| Gradle / Architectury Loom | 8.14.3 / 1.11 |

## Estructura

- `common/`: todo el mod.
  - `CruiseController`: estado, dirección fijada y desactivación.
  - `CruiseKeys`: la tecla.
  - `CruiseConfig`: la configuración.
  - Mixins sobre `KeyboardInput` y `Minecraft`.
  - Traducciones `es_es` y `en_us`.
- `fabric/`: el punto de entrada, `fabric.mod.json` y el registro de la tecla (`KeyBindingHelper`).
- `neoforge/`: el punto de entrada, `neoforge.mods.toml` y el registro de la tecla (`RegisterKeyMappingsEvent`).

**Por qué Architectury Loom:** Cobblemon publica su código común como artefacto *common* de Architectury
(`com.cobblemon:mod`), contra el que `common` compila directamente. En `fabric/` se aplica el plugin de Kotlin para que
Loom remapee los metadatos Kotlin de Cobblemon y `runClient` funcione.

## Cómo funciona la montura en Cobblemon 1.7.3 (comprobado en el jar)

1. **Clases que controlan el movimiento:** `PokemonEntity` tiene un `RidingController` que elige un `RidingBehaviour`
   (de aire, líquido, tierra o `Composite`). Cada tick, `getRiddenInput` llama a
   `behaviour.velocity(settings, state, pokemon, driver, input)`. Los comportamientos leen `driver.zza` (adelante y
   atrás) y `driver.xxa` (lados), que Minecraft rellena a partir de `Input.forwardImpulse` y `Input.leftImpulse`.
2. **Volar, nadar y bucear:** cada comportamiento tiene un `RidingStyle` (`AIR`, `LIQUID` o `LAND`). `RidingController`
   cambia a `LIQUID` en el agua, a `LAND` al tocar el suelo y a `AIR` con un doble salto del conductor.
3. **Quién decide el movimiento:** **el cliente**, como en vanilla. El conductor simula el movimiento y manda la
   posición al servidor, así que el mod puede ir **solo en el cliente**. El conductor es el pasajero que es dueño del
   Pokémon.
4. **Dónde se aplica:** con un Mixin en common sobre `KeyboardInput.tick` (vanilla, idéntico en los dos loaders), al
   final del método. Escribe la dirección fijada en `up`, `down`, `left`, `right`, `forwardImpulse` y `leftImpulse`, y
   llega al movimiento y al paquete `ServerboundUpdateDriverInputPacket` de Cobblemon igual que las teclas reales.

## Pruebas realizadas

- Compila y arranca con Cobblemon 1.7.3 en Fabric y en NeoForge, con la tecla registrada en los dos.
- **Prueba en vivo en Fabric**: servidor de desarrollo con RCON y cliente que se conecta solo, con un Pokémon propio
  montado. Se midió la posición cada segundo con un guion: U para activar, mantener S, mantener A, U para apagar. La
  dirección se engancha y se mantiene en todos los casos (ver la tabla de arriba). También se comprobó que se apaga al
  bajarse.

## Limitaciones

- Atrás y de lado dependen de la montura, como se ve en la tabla de arriba.
- Para despegar sigue haciendo falta el doble salto de Cobblemon.
- En NeoForge se ha comprobado el arranque y el registro de la tecla, pero no la prueba montado. El código es el mismo
  common, sobre clases vanilla.

## Links

- Issues and suggestions: https://github.com/SkyFrameworkTeam/SkyFrameworkMods-Issues/issues
- Discord: TODO(Javi): add the SkyFramework Discord invite.
- How this mod was made (AI assistance): [AI_DISCLOSURE.md](AI_DISCLOSURE.md)
- Design notes: [DESIGN.md](DESIGN.md)
