[SIZE=6][B]EzAfk[/B][/SIZE]

Manage idle players on your Minecraft server with configurable AFK detection, staff tools and reward zones.

[IMG]https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/staff-actions.png[/IMG]

[IMG]https://raw.githubusercontent.com/ez-plugins/EzAfk/v3.x/topics/images/particles.png[/IMG]

[SIZE=5][B]Features for server owners[/B][/SIZE]
[LIST]
[*][B]AFK detection[/B] — Configure inactivity timeouts, announcements, titles and visual effects.
[*][B]Staff tools[/B] — Open /afk gui to review players and access configured actions.
[*][B]Idle limits[/B] — Enable kicks with countdown warnings, including an option to kick only when the server is full.
[*][B]AFK zones[/B] — Create cuboids from WorldEdit selections, saved positions or coordinates. Configure economy, command or item rewards in zones.yml.
[*][B]Player effects[/B] — Let players choose permission-gated particles with /afk particles.
[*][B]Tracking[/B] — Review AFK sessions and cumulative time with /afk info, /afk time and /afk top.
[*][B]Storage and language[/B] — Choose YAML, SQLite or MySQL and customize the bundled message translations.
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
[*][B]WorldEdit[/B] — Create zones from your current selection.
[*][B]WorldGuard[/B] — Configure the afk-bypass region flag.
[*][B]PlaceholderAPI[/B] — Display AFK status and time in other plugins.
[*][B]Vault[/B] — Enable economy charges and zone payouts with a compatible provider.
[*][B]TAB[/B] — Coordinate AFK tab-list formatting.
[*][B][URL=https://modrinth.com/plugin/ezcountdown]EzCountdown[/URL][/B] — Show a live countdown to zone rewards when installed.
[*][B][URL=https://modrinth.com/plugin/ezeconomy]EzEconomy[/URL][/B] — Optional economy provider for the EzPlugins collection. Configure its Vault connection for economy features.
[/LIST]

[SIZE=5][B]Common commands[/B][/SIZE]
[LIST]
[*]/afk — Toggle your AFK status
[*]/afk gui — Open the staff overview
[*]/afk particles — Choose an AFK effect
[*]/afk toggle <player> — Toggle another player's status
[*]/afk zone list — List zones
[*]/afk reload — Reload configuration
[/LIST]

[URL=https://ez-plugins.github.io/EzAfk/]Documentation and permissions[/URL] | [URL=https://github.com/ez-plugins/EzAfk]Source and issues[/URL] | [URL=https://discord.gg/yWP95XfmBS]Discord support[/URL] | [URL=https://modrinth.com/collection/Q98Ov6dA]EzPlugins collection[/URL]
