# Changelog

All notable changes to EzAfk are documented here.

Format follows [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).
Versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
Release tags use the `v` prefix (e.g. `v3.0.0`).

---

## [3.4.0] - 2026-12-27

Better AFK pools: several chance-based rewards per zone, a per-IP limit and permission multipliers,
plus optional sleep ignore, holograms, a LuckPerms context and Discord messages. Existing
`config.yml` and `zones.yml` files are not rewritten, so add the new settings yourself.

### Added

- AFK zones can pay several rewards per interval, each with its own chance (`reward.rewards`).
- Per-IP reward limit per zone (`reward.max-per-ip`).
- Reward multipliers by permission (`reward.multipliers`).
- AFK players can be ignored for sleeping (`afk.ignore-sleeping`).
- Holograms above AFK players (`afk.hologram`, Minecraft 1.19.4+, not on Folia).
- LuckPerms context `ezafk:afk`.
- Discord webhook messages for AFK, return and kick (`discord.webhook`).
- bStats charts for storage type, language, zones, reward types and enabled features.

### Fixed

- The global `defaults.reward` section in `zones.yml` is now applied. It was previously ignored, so
  check your values there before updating.
- AFK zones are loaded when the server starts. Before, they did nothing until `/afk reload` or a zone
  command.
- Item rewards larger than one stack are no longer cut off at 64.
- The bStats TAB chart only counts servers that have TAB enabled. It counted every server before.

---

## [3.3.1]

### Fixed

- WorldEdit selections now include the full blocks at both corners of an AFK zone.
- Explicit zone coordinates take precedence over saved positions and WorldEdit selections.
- Zone creation rejects duplicate names, incomplete coordinates and positions in different worlds.
- WorldEdit selection is skipped when the integration is disabled or unavailable.
- Staff AFK toggle messages now display the target player's name correctly.
- Removed duplicate permission declarations.

### Changed

- EzAfk now targets Java 17 bytecode. Continue using the Java version required by your Minecraft server.
- Updated the Modrinth and Spigot listings with setup guidance and real in-game screenshots.

### Maintenance

- CI uses a pinned MockBukkit release and restores JaCoCo coverage collection.

## [3.3.0] - 2026-12-14

Stronger AFK bypass protection. Two new opt-in detectors catch the most common
"AFK machines" players use to dodge AFK detection, plus a few fixes to the
existing anti-bypass checks. The two new detectors are off until you enable them;
the fixes below apply automatically.

### Added

- **Repetitive movement detection** (`afk.anti.repetitive-movement`, default `false`).
  Stops players from staying "active" by walking back and forth, running in circles,
  bouncing in a small pen, or being shuffled around by a machine.
  - The world is divided into small areas (4x4x4 blocks) and EzAfk remembers the last
    32 areas each player was in.
  - Walking into an area the player has not been in recently always counts as activity.
  - Moving through areas the player already visited only counts for
    `afk.anti.repetitive-movement-grace` seconds (default `30`) after the last new area.
    After that the player is treated as inactive and can go AFK (or be kicked) as usual.
  - Chatting, commands, clicking and other activity still count on their own, so a
    player who is genuinely building or fighting in one spot is not affected.
- **Repetitive input detection** (`afk.anti.repetitive-input`, default `false`).
  Stops auto-clickers and macros. A real hand cannot repeat clicks with a perfectly
  identical view direction, so once a player has clicked
  `afk.anti.repetitive-input-threshold` times in a row (default `30`, minimum `5`)
  without moving their view at all, further clicks stop counting as activity. Moving
  the mouse even slightly resets the count.

New options in `config.yml` under `afk.anti`:

```yaml
afk:
  anti:
    repetitive-movement: false
    repetitive-movement-grace: 30    # seconds
    repetitive-input: false
    repetitive-input-threshold: 30   # identical clicks in a row
```

If your existing `config.yml` does not have these lines, add them. When they are
missing, both detectors stay off.

### Changed

- Stepping on pressure plates or trampling farmland no longer counts as player activity,
  since it can be triggered without the player doing anything.
- Anti-bypass settings are now read from a short-lived cache instead of on every
  movement event, which reduces work on busy servers. Config changes (for example after
  `/afk reload`) apply within about two seconds.

### Fixed

- **Bubble column bypass** (`afk.anti.bubble-column`): a player was only detected the
  first time. After that they could keep using bubble columns until they relogged.
  They are now detected every time.
- A small memory leak: some per-player anti-bypass tracking was never cleared when a
  player left the server.

### Notes for server owners

- Both new detectors are performance friendly: each player uses a small fixed amount of
  memory, and each movement or click costs only a few simple checks.
- Suggested starting point: enable both, keep the defaults, and raise
  `repetitive-movement-grace` if players in busy hubs or build areas report being
  marked AFK too early.
- Players with `ezafk.bypass` (or on the bypass whitelist) are never marked AFK, so
  these detectors do not affect them.

---

## [3.2.0] - 2026-12-14

[Modrinth](https://modrinth.com/plugin/ezafk/version/3.2.0)

### Added

- Configurable, player-selectable AFK particles (#30). New `particles.yml` defines
  effects with a display name, particle type, permission and GUI priority; players pick
  an unlocked effect with `/afk particles` (permission `ezafk.particles`). Locked effects
  are shown as locked. Choices are persisted in the configured storage backend (YAML,
  SQLite or MySQL) and applied on `/afk reload`.
- `afk.animation.default-particle` and `afk.animation.player-selectable` in `config.yml`.
  The default is the `classic` effect, which keeps the previous animation unchanged.
- `particles.*` messages in all shipped languages.
- Pure-Java unit tests, runnable with `mvn test -Dunit.tests`.

### Changed

- Build against the Paper 26.4 API (`26.4.build.67-alpha`; 26.4 has no stable
  Paper build yet). No source changes were required.
- Smoke tests now also cover Paper 26.3, Paper 26.4 (alpha, non-blocking) and
  Folia 26.3.

### Fixed

- The AFK zone reward countdown (EzCountdown) now stops when the player leaves AFK or
  the zone, and reward state is cleared on `/ezafk reload` (#54).

---

## [3.1.1] - 2026-07-06

[Modrinth](https://modrinth.com/plugin/ezafk/version/3.1.1)

### Fixed

- AFK broadcast and return messages now resolve PlaceholderAPI placeholders
  with the AFK player's context, so integrations like LuckPerms prefixes work
  correctly in `messages.yml`.

---

## [3.1.0] - 2026-05-23

[Modrinth](https://modrinth.com/plugin/ezafk/version/3.1.0)

### Added

- **Bypass whitelist and blacklist** - Two persistent lists (stored in
  `bypass-lists.yml`) let admins fine-tune who bypasses AFK detection:
  - **Whitelist**: players that *always* bypass, regardless of the
    `afk.bypass.enabled` config flag or whether they hold the `ezafk.bypass`
    permission.
  - **Blacklist** - players that are *never* allowed to bypass, even when they
    hold `ezafk.bypass` (useful for ops/admins who want to be subject to AFK
    detection and zone rewards for testing or fairness).
  - Blacklist takes precedence over whitelist.
  - Managed in-game with `/afk bypass whitelist <add|remove|list> [player]`
    and `/afk bypass blacklist <add|remove|list> [player]`
    (requires `ezafk.bypass.manage`).
  - Tab completion is provided for all three argument depths.
  - Lists are reloaded on `/afk reload`.
- **AFK zone entry / exit messages** - Players now receive a chat message when
  they enter or leave an AFK zone (`afkzone.enter` / `afkzone.exit` message
  keys in `messages.yml`; both support the `%zone%` placeholder).

- **AFK zone reward countdowns via EzCountdown** - When
  [EzCountdown](https://github.com/ez-plugins/EzCountdown) is installed,
  players in AFK zones see a live countdown to their next reward (action bar,
  title, boss bar, scoreboard, or dialog, configurable per zone). The countdown
  resets automatically after each payout.
- **Global zone reward defaults** - A top-level `defaults.reward` block in
  `zones.yml` lets you configure economy reward amount, interval, and
  notification settings once for all zones. Individual zones can still override
  any value. When Vault is present and `defaults.reward.enabled: true`, all
  zones automatically grant small economy rewards without per-zone configuration.
- **Session reward stats per player per zone** - EzAfk now tracks how many
  rewards and how much currency each player has received in each zone for the
  current server session (resets on restart). Available via PlaceholderAPI:
  - `%ezafk_zone_rewards_grants%` - total grants across all zones
  - `%ezafk_zone_rewards_amount%` - total currency earned across all zones
  - `%ezafk_zone_reward_<zone>_grants%` - grants in a specific zone
  - `%ezafk_zone_reward_<zone>_amount%` - currency earned in a specific zone
- New notification config fields on zone rewards:
  `reward.notification.enabled`, `reward.notification.displays`,
  `reward.notification.message`, `reward.notification.duration`.

### Fixed

- Duplicate `reward:` YAML key under `afkzone:` in `messages.yml`; the second
  block (`failed:`) was silently overwriting the first (`granted.*`), making all
  reward granted messages fall back to their hardcoded defaults.


  [EzCountdown](https://github.com/ez-plugins/EzCountdown) plugin. Detected
  automatically when present (`integration.ezcountdown: auto`).
- **Configurable kick-warning display types**: `kick.warnings.displays` accepts
  a list of display types: `CHAT`, `TITLE`, `ACTION_BAR`, `BOSS_BAR`. Multiple
  types can be active at once (e.g. `[ACTION_BAR, BOSS_BAR]`). When the list is
  empty the legacy `kick.warnings.mode` value is used for backward compatibility.
- New message keys `kick.warning.action_bar` and `kick.warning.boss_bar` in
  `messages.yml` for the new display types.

### Changed

- `CompatibilityUtil` now handles `sendActionBar`, `showBossBarWarning`, and
  `removeWarningBossBar` via reflection - safe on servers without the BossBar
  API (pre-1.9) or without the action-bar method available.
- **Java 21+ is now required.** `maven.compiler.release` raised from `11` to
  `21`; the plugin JAR targets Java 21 bytecode (class file version 65).
  Servers running Minecraft 1.21+ already require Java 21, so this is a no-op
  for all supported server versions.
- Minimum supported Minecraft version is now **1.21** (was 1.19). Older
  versions are no longer tested or guaranteed to work.

### Removed

- Paper 1.20.4 / Java 17 legacy CI smoke test (not needed after dropping Java 17
  support).

---

## [3.0.0] - 2026-05-22

### Added

- Initial 3.x release.
