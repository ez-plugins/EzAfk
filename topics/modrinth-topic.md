# EzAfk

Manage idle players on your Minecraft server with configurable AFK detection, staff tools and reward zones.

![EzAfk staff actions](https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/staff-actions.png)

![EzAfk particle selector](https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/particles.png)

## What server owners can configure

- **AFK detection** — Set the inactivity timeout, announcements, titles and visual effects.
- **Staff tools** — Open `/afk gui` to review players and access configured actions.
- **Idle limits** — Enable kicks with countdown warnings, including an option to kick only when the server is full.
- **AFK zones** — Create cuboids from a WorldEdit selection, saved positions or coordinates. Configure economy, command or item rewards in `zones.yml`.
- **Player effects** — Let players choose permission-gated particles with `/afk particles`.
- **Tracking** — Review AFK sessions and cumulative time with `/afk info`, `/afk time` and `/afk top`.
- **Storage and language** — Choose YAML, SQLite or MySQL and customize the bundled message translations.

## Create an AFK zone

1. Select opposite corners with WorldEdit, then run `/afk zone add lounge`.
2. Without WorldEdit, use `/afk zone pos1` and `/afk zone pos2` before adding the zone. You can also use `/afk zone add lounge x1 y1 z1 x2 y2 z2`.
3. Configure the zone's reward in `plugins/EzAfk/zones.yml`, then run `/afk reload`. Rewards require the player to be AFK inside the zone.
4. Use `/afk zone list` and `/afk zone players` to inspect zones.

Zone management requires `ezafk.zone.manage`. Economy rewards require a Vault-compatible economy provider.

![WorldEdit zone workflow and reward messages](https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/zones.png)

## Installation

1. Install the EzAfk jar in your server's `plugins` folder.
2. Start the server to generate the configuration files.
3. Edit `config.yml`, `gui.yml`, `particles.yml` and `zones.yml` as needed, then run `/afk reload`.

The plugin targets Java 17 bytecode. Run the Java version required by your Minecraft server and check the release's supported platforms before installing.

## Useful integrations

- **WorldEdit** — Use your current selection to create a zone.
- **WorldGuard** — Configure the `afk-bypass` region flag.
- **PlaceholderAPI** — Display AFK status and time in other plugins.
- **Vault** — Enable economy charges and zone payouts with a compatible provider.
- **TAB** — Coordinate AFK tab-list formatting.
- [**EzCountdown**](https://modrinth.com/plugin/ezcountdown) — Show a live countdown to zone rewards when installed.
- [**EzEconomy**](https://modrinth.com/plugin/ezeconomy) — An optional economy plugin from the EzPlugins collection. Configure its Vault connection for economy features.

## Commands and permissions

| Command | Purpose |
| --- | --- |
| `/afk` | Toggle your AFK status |
| `/afk gui` | Open the staff overview |
| `/afk particles` | Choose an AFK effect |
| `/afk toggle <player>` | Toggle another player's status |
| `/afk zone list` | List zones |
| `/afk reload` | Reload configuration |

See the [documentation](https://ez-plugins.github.io/EzAfk/) for permissions and configuration examples.

[Source and issues](https://github.com/ez-plugins/EzAfk) · [Discord support](https://discord.gg/yWP95XfmBS) · [EzPlugins collection](https://modrinth.com/collection/Q98Ov6dA)
