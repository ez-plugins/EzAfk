---
title: AFK Particles
nav_order: 12
parent: Features
---

# AFK Particles

When a player goes AFK, EzAfk plays a particle effect. Players can pick their own effect from a GUI,
and server owners decide which effects exist and who may use them (for example via LuckPerms
permissions or a shop plugin).

With a fresh install nothing changes: everyone gets the **classic** effect, the original AFK animation.

## Choosing an effect

Players run `/afk particles` (permission `ezafk.particles`, granted to everyone by default) to open the
selector. Effects are listed by `priority` (highest first). Effects the player has not unlocked are
shown with a locked icon and cannot be selected. Clicking an unlocked effect selects it and plays a
short preview. The choice is saved per player in the configured storage backend (`yaml`, `sqlite` or
`mysql`) and survives restarts.

## config.yml

```yaml
afk:
  animation:
    enabled: true            # master switch for AFK particles + sounds
    default-particle: classic   # effect id used when a player has not chosen one
    player-selectable: true     # false = everyone always gets default-particle
```

The default effect only applies to players who have permission for it. If a player's chosen effect
is removed from `particles.yml` or they lose its permission, they fall back to the default effect.

## particles.yml

Generated on first start. Each key under `effects` is an effect id:

```yaml
gui:
  locked-material: BARRIER

effects:
  hearts:
    display-name: "&cHearts"
    description:
      - "&7A burst of floating hearts."
    particle: HEART
    permission: "ezafk.particle.hearts"
    priority: 80
    icon: RED_DYE
    count: 15
```

| Option | Description |
|--------|-------------|
| `display-name` | Name shown in the GUI. Supports color codes. |
| `description` | Optional lore lines. |
| `particle` | Bukkit particle name (legacy names such as `VILLAGER_HAPPY` also work). `CLASSIC` replays the original animation, `NONE` shows no particles. Particles that need extra data (`DUST`, `BLOCK`, ...) are not supported. |
| `permission` | Permission required to use it. Empty means everyone. |
| `priority` | Higher values are listed first in the GUI. Ties are sorted by id. |
| `icon` | Material shown in the GUI. |
| `count`, `spread`, `speed`, `y-offset` | Particle count (1-500), random spread in blocks, speed, and height above the player's feet. |

The GUI has room for 54 effects. Run `/afk reload` after editing `particles.yml`.

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `ezafk.particles` | Open the selector with `/afk particles` | `true` |
| Per-effect nodes | Whatever you set as `permission` in `particles.yml` | OP unless granted |

The bundled effects use `ezafk.particle.<id>` nodes, so with LuckPerms you can grant for example
`ezafk.particle.hearts` to a rank or sell it through a shop plugin.
