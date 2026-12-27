EzAfk is a free, open-source AFK plugin for Paper, Spigot, Purpur, Bukkit and Folia Minecraft servers (1.21 and 26.x). It runs AFK pools and AFK zones that pay money, items or command rewards, marks idle players as AFK, kicks them when you choose, and blocks common anti-AFK tricks.

**Guide:** [How to set up an AFK pool with rewards](https://ez-plugins.github.io/EzAfk/guides/afk-pool-rewards.html)

![EzAfk staff actions](https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/staff-actions.png)

![EzAfk particle selector](https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/particles.png)

## AFK plugin features

- **AFK zones**: Create cuboids from a WorldEdit selection, saved positions or coordinates. Configure economy, command or item rewards in `zones.yml`.
- **Better AFK pool rewards**: Several rewards per zone, each with its own chance, a per-IP limit against alt farming and multipliers for donor ranks.
- **Sleep and holograms**: Optionally skip the night without AFK players, and show text above them.
- **LuckPerms and Discord**: Use the `ezafk:afk` context and post AFK, return and kick messages to a webhook.
- **Anti-AFK bypass**: Optionally detect water and vehicle AFK machines, walking loops and auto-clickers.
- **AFK detection**: Set the inactivity timeout, announcements, titles and visual effects.
- **Staff tools**: Open `/afk gui` to review players and access configured actions.
- **Idle limits**: Enable kicks with countdown warnings, including an option to kick only when the server is full.
- **Player effects**: Let players choose permission-gated particles with `/afk particles`.
- **Tracking**: Review AFK sessions and cumulative time with `/afk info`, `/afk time` and `/afk top`.
- **Storage and language**: Choose YAML, SQLite or MySQL and customize the bundled message translations.

## How to make an AFK pool or AFK zone

1. Select opposite corners with WorldEdit, then run `/afk zone add lounge`.
2. Without WorldEdit, use `/afk zone pos1` and `/afk zone pos2` before adding the zone. You can also use `/afk zone add lounge x1 y1 z1 x2 y2 z2`.
3. Configure the zone's reward in `plugins/EzAfk/zones.yml`, then run `/afk reload`. Rewards require the player to be AFK inside the zone. See the [AFK pool setup guide](https://ez-plugins.github.io/EzAfk/guides/afk-pool-rewards.html).
4. Use `/afk zone list` and `/afk zone players` to inspect zones.

Zone management requires `ezafk.zone.manage`. Economy rewards require a Vault-compatible economy provider.

![WorldEdit zone workflow and reward messages](https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/zones.png)

## Installation

1. Install the EzAfk jar in your server's `plugins` folder.
2. Start the server to generate the configuration files.
3. Edit `config.yml`, `gui.yml`, `particles.yml` and `zones.yml` as needed, then run `/afk reload`.

The plugin targets Java 17 bytecode. Run the Java version required by your Minecraft server and check the release's supported platforms before installing.

## Useful integrations

- **WorldEdit**: Use your current selection to create a zone.
- **WorldGuard**: Configure the `afk-bypass` region flag.
- **PlaceholderAPI**: Display AFK status and time in other plugins.
- **Vault**: Enable economy charges and zone payouts with a compatible provider.
- **TAB**: Coordinate AFK tab-list formatting.
- [**EzCountdown**](https://modrinth.com/plugin/ezcountdown): Show a live countdown to zone rewards when installed.
- [**EzEconomy**](https://modrinth.com/plugin/ezeconomy): An optional economy plugin from the EzPlugins collection. Configure its Vault connection for economy features.

## Commands and permissions

| Command | Purpose |
| --- | --- |
| `/afk` | Toggle your AFK status |
| `/afk gui` | Open the staff overview |
| `/afk particles` | Choose an AFK effect |
| `/afk toggle <player>` | Toggle another player's status |
| `/afk zone list` | List zones |
| `/afk reload` | Reload configuration |

## Frequently asked questions

### How do I give rewards to AFK players?

Create a zone with `/afk zone add pool`, add a reward to it in `zones.yml` and run `/afk reload`. The setup guide walks through each step.

### Do I need Vault or WorldEdit?

No. Command and item rewards work on their own. Money rewards need Vault and an economy plugin. WorldEdit is only a shortcut for selecting zones.

### Can it kick AFK players only when the server is full?

Yes. Kicking can be limited to a full server, with countdown warnings first.

### Can players fake activity to avoid being AFK?

EzAfk can detect water flow, vehicle and bubble column machines, walking loops and auto-clickers. These checks are off until you enable them in `config.yml`.

### Which storage and languages are supported?

YAML, SQLite and MySQL. Messages come in English, Dutch, German, Spanish, Russian, Chinese and Japanese.

See the [documentation](https://ez-plugins.github.io/EzAfk/) for permissions and configuration examples.

[Source and issues](https://github.com/ez-plugins/EzAfk) · [Discord support](https://discord.gg/yWP95XfmBS) · [EzPlugins collection](https://modrinth.com/collection/Q98Ov6dA)
