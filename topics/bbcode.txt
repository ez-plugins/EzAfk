EzAfk is a free, open-source AFK plugin for Paper, Spigot, Purpur, Bukkit and Folia Minecraft servers (1.21 and 26.x). It runs AFK pools and AFK zones that pay money, items or command rewards, marks idle players as AFK, kicks them when you choose, and blocks common anti-AFK tricks.

[B]Guide:[/B] [URL=https://ez-plugins.github.io/EzAfk/guides/afk-pool-rewards.html]How to set up an AFK pool with rewards[/URL]

[IMG]https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/staff-actions.png[/IMG]

[IMG]https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/particles.png[/IMG]

[SIZE=5][B]AFK plugin features[/B][/SIZE]
[LIST]
[*][B]AFK zones[/B]: Create cuboids from WorldEdit selections, saved positions or coordinates. Configure economy, command or item rewards in zones.yml.
[*][B]Better AFK pool rewards[/B]: Several rewards per zone, each with its own chance, a per-IP limit against alt farming and multipliers for donor ranks.
[*][B]Sleep and holograms[/B]: Optionally skip the night without AFK players, and show text above them.
[*][B]LuckPerms and Discord[/B]: Use the ezafk:afk context and post AFK, return and kick messages to a webhook.
[*][B]Anti-AFK bypass[/B]: Optionally detect water and vehicle AFK machines, walking loops and auto-clickers.
[*][B]AFK detection[/B]: Configure inactivity timeouts, announcements, titles and visual effects.
[*][B]Staff tools[/B]: Open /afk gui to review players and access configured actions.
[*][B]Idle limits[/B]: Enable kicks with countdown warnings, including an option to kick only when the server is full.
[*][B]Player effects[/B]: Let players choose permission-gated particles with /afk particles.
[*][B]Tracking[/B]: Review AFK sessions and cumulative time with /afk info, /afk time and /afk top.
[*][B]Storage and language[/B]: Choose YAML, SQLite or MySQL and customize the bundled message translations.
[/LIST]

[SIZE=5][B]Create an AFK zone[/B][/SIZE]
[LIST=1]
[*]Select opposite corners with WorldEdit, then run /afk zone add lounge.
[*]Without WorldEdit, use /afk zone pos1 and /afk zone pos2 before adding the zone. You can also use /afk zone add lounge x1 y1 z1 x2 y2 z2.
[*]Configure the reward in plugins/EzAfk/zones.yml, then run /afk reload. Rewards require the player to be AFK inside the zone.
[*]Inspect zones with /afk zone list and /afk zone players.
[/LIST]
Zone management requires [B]ezafk.zone.manage[/B]. Economy rewards require a Vault-compatible economy provider.

[IMG]https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/zones.png[/IMG]

[SIZE=5][B]Installation[/B][/SIZE]
[LIST=1]
[*]Place the EzAfk jar in your server's plugins folder.
[*]Start the server to generate configuration files.
[*]Edit config.yml, gui.yml, particles.yml and zones.yml as needed, then run /afk reload.
[/LIST]
The plugin targets Java 17 bytecode. Run the Java version required by your Minecraft server and check the release's supported platforms before installing.

[SIZE=5][B]Integrations[/B][/SIZE]
[LIST]
[*][B]WorldEdit[/B]: Create zones from your current selection.
[*][B]WorldGuard[/B]: Configure the afk-bypass region flag.
[*][B]PlaceholderAPI[/B]: Display AFK status and time in other plugins.
[*][B]Vault[/B]: Enable economy charges and zone payouts with a compatible provider.
[*][B]TAB[/B]: Coordinate AFK tab-list formatting.
[*][B][URL=https://modrinth.com/plugin/ezcountdown]EzCountdown[/URL][/B]: Show a live countdown to zone rewards when installed.
[*][B][URL=https://modrinth.com/plugin/ezeconomy]EzEconomy[/URL][/B]: Optional economy provider for the EzPlugins collection. Configure its Vault connection for economy features.
[/LIST]

[SIZE=5][B]Common commands[/B][/SIZE]
[LIST]
[*]/afk: Toggle your AFK status
[*]/afk gui: Open the staff overview
[*]/afk particles: Choose an AFK effect
[*]/afk toggle <player>: Toggle another player's status
[*]/afk zone list: List zones
[*]/afk reload: Reload configuration
[/LIST]

[SIZE=5][B]Frequently asked questions[/B][/SIZE]
[B]How do I give rewards to AFK players?[/B]
Create a zone with /afk zone add pool, add a reward to it in zones.yml and run /afk reload. The setup guide walks through each step.

[B]Do I need Vault or WorldEdit?[/B]
No. Command and item rewards work on their own. Money rewards need Vault and an economy plugin. WorldEdit is only a shortcut for selecting zones.

[B]Can it kick AFK players only when the server is full?[/B]
Yes. Kicking can be limited to a full server, with countdown warnings first.

[B]Can players fake activity to avoid being AFK?[/B]
EzAfk can detect water flow, vehicle and bubble column machines, walking loops and auto-clickers. These checks are off until you enable them in config.yml.

[B]Which storage and languages are supported?[/B]
YAML, SQLite and MySQL. Messages come in English, Dutch, German, Spanish, Russian, Chinese and Japanese.

[URL=https://ez-plugins.github.io/EzAfk/]Documentation and permissions[/URL] | [URL=https://github.com/ez-plugins/EzAfk]Source and issues[/URL] | [URL=https://discord.gg/yWP95XfmBS]Discord support[/URL] | [URL=https://modrinth.com/collection/Q98Ov6dA]EzPlugins collection[/URL]
