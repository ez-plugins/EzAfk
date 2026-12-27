---
title: Configuration
nav_order: 4
---

# EzAfk Configuration Guide

This page lists every configuration option in EzAfk's main files.
For feature-level documentation, including explained config options, behaviour walkthroughs, and examples, see the **[Features](features/)** section.

---

## config.yml

### messages

- `language`: Default language for plugin messages. Supported: `en`, `es`, `nl`, `ru`, `zh`, `de`. Determines which file in `messages/` is loaded.

### afk

See [AFK Detection](features/afk-detection) for a full walkthrough of these options.

- `timeout`: (int, seconds) Time of inactivity before a player is marked AFK.
- `bypass.enabled`: (bool) If true, enables the `ezafk.bypass` permission (OPs by default).
- `broadcast.enabled`: (bool) Broadcasts a message to all players when someone goes AFK.
- `broadcast`:
  - `enabled`: (bool) Enable/disable AFK broadcast messages.
  - Placeholders: `%player%`, `%afk_count%`, `%active_count%`.
- `title.enabled`: (bool) Show a title message when a player goes AFK.
- `hide-screen.enabled`: (bool) Apply blindness effect to AFK players to hide their screen. Default: `false`.
- `animation.enabled`: (bool) Enable AFK animation effects (particles + sounds). Default: `true`.
- `animation.default-particle`: (string) Effect id from `particles.yml` played for players who have not chosen one. Default: `classic` (the original animation).
- `animation.player-selectable`: (bool) Let players choose their own effect with `/afk particles`. Default: `true`. See [AFK Particles](features/particles).
  > Cherry Leaves particles require MC 1.20+; they are silently skipped on 1.19.x.
- `storage.flush-interval-seconds`: (int) How often (in seconds) AFK time is saved to disk.
- `anti`:
  - `infinite-waterflow`: (bool) Prevents water flow AFK bypass.
  - `infinite-vehicle`: (bool) Prevents vehicle AFK bypass.
  - `bubble-column`: (bool) Prevents bubble column AFK bypass. Requires MC 1.13+ (`BUBBLE_COLUMN` material); always available on 1.19+.
  - `flag-only`: (bool) If true, bypass attempts silently mark as AFK instead of alerting.
- `tab-prefix`:
  - `enabled`: (bool) Enable AFK prefix in TAB list.
  - `mode`: (string) `auto`, `tab`, or `custom`. Controls integration with TAB plugin.
  - `prefix`: (string) Prefix for AFK players in TAB.
  - `suffix`: (string) Suffix for AFK players in TAB.
  - `format`: (string) Full format for TAB display name. Placeholders: `%prefix%`, `%player%`, `%suffix%`.
- `display-name`:
  - `enabled`: (bool) Change in-game display name for AFK players.
  - `prefix`, `suffix`, `format`: As above, but for chat/display name.
- `sound.enabled`: (bool) Enable playing an MP3 sound when going AFK. **Requires the [Simple Voice Chat](https://modrinth.com/plugin/simple-voice-chat) plugin** and `integration.voicechat: true/auto`. Default: `false`.
- `sound.file`: (string) Path to the MP3 file to play (relative to the EzAfk plugin folder). Example: `afk-sound.mp3` for `EzAfk/afk-sound.mp3`. Must be a valid MP3 file, 48kHz recommended.

### unafk

- `broadcast.enabled`: (bool) Broadcasts a message when a player is no longer AFK.
- `title.enabled`: (bool) Show a title message when a player returns from AFK.
- `animation.enabled`: (bool) Enable animation when returning from AFK.

### economy

See [Economy Costs](features/economy-costs) for a full walkthrough of these options.

- `enabled`: (bool) Enable economy-based AFK costs (requires Vault).
- `bypass-permission`: (string) Permission to bypass AFK costs.
- `cost.enter.enabled`: (bool) Charge when a player becomes AFK.
- `cost.enter.amount`: (double) Amount to charge on AFK.
- `cost.enter.require-funds`: (bool) If true, AFK toggle is cancelled if player can't pay.
- `cost.enter.retry-delay`: (int, seconds) Delay before retrying AFK toggle after failed charge.
- `cost.recurring.enabled`: (bool) Continuously charge AFK players.
- `cost.recurring.amount`: (double) Amount to charge per interval.
- `cost.recurring.interval`: (int, seconds) Time between recurring charges.
- `cost.recurring.require-funds`: (bool) If true, player is removed from AFK if they can't pay.
- `cost.recurring.kick-on-fail`: (bool) If true, removes AFK state on failed optional charge.

### Sleeping and holograms

- `afk.ignore-sleeping`: (bool) Skip the night without AFK players having to sleep.
- `afk.hologram.enabled`: (bool) Show text above AFK players. Needs Minecraft 1.19.4+ and is not
  available on Folia. Hidden players (spectator, invisible, vanished) get no hologram. A hologram is
  removed when the player teleports or dies.
- `afk.hologram.text`: (string) The text, with `&` colour codes.

### discord

- `discord.webhook.enabled`: (bool) Post AFK events to Discord.
- `discord.webhook.url`: (string) Webhook URL. Keep it private.
- `discord.webhook.messages.afk` / `return` / `kick`: (string) Message per event. `%player%` is the
  player name. An empty message skips the event. Mentions are always disabled.

Discord limits how fast a webhook can post, so messages can be dropped when many players change
state at once.

### kick

See [AFK Kick](features/afk-kick) and [AFK Kick Warnings](afk-kick-warnings) for full walkthroughs.

- `enabled`: (bool) Enable kicking after being AFK too long.
- `enabledWhenFull`: (bool) Enable kicking when server is full.
- `timeout`: (int, seconds) Time before kicking for AFK.
- `warnings.enabled`: (bool) Enable warnings before kick.
- `warnings.intervals`: (list[int]) Seconds before kick to warn.
- `warnings.mode`: (string) `chat`, `title`, or `both`.

> **Note:** The kick reason passed to `PlayerKickEvent.Cause` requires MC 1.19.2+.
> On MC 1.19.0–1.19.1 EzAfk automatically falls back to a plain kick message.

### integration

- `worldguard`: (bool) Enable WorldGuard integration.
- `tab`: (bool) Enable TAB plugin integration.
- `luckperms`: (bool) Add the LuckPerms context `ezafk:afk` with value `true` or `false`.
- `playtime.enabled`: (bool) Enable Playtime plugin integration.
- `playtime.placeholder`: (string) Placeholder for total playtime in seconds.
- `spigot.check-for-update`: (bool) Check for plugin updates on startup.

- `voicechat`: (string) Enable Simple Voice Chat integration. Options:
  - `true`: Always enable integration (requires Simple Voice Chat plugin)
  - `false`: Always disable integration
  - `auto`: Enable only if Simple Voice Chat plugin is detected

---

## particles.yml

Defines the selectable AFK particle effects (display name, particle type, permission, priority). See [AFK Particles](features/particles).

---

## gui.yml

See [In-Game GUI](features/gui) for a full walkthrough of these options.

### inventory-size

- (int) Number of slots in the GUI. Must be a multiple of 9, between 9 and 54.

### actions
Each action is a named section (e.g., `kick`, `alert`, `teleport`).

- `slot`: (int) Slot index in the GUI (0-based).
- `material`: (string) Minecraft material for the item icon.
- `display-name`: (string) Name shown in the GUI (supports color codes).
- `type`: (string) Action type. Supported: `KICK`, `MESSAGE`, `TELEPORT`, `COMMAND`.
- `target-message`: (string, optional) Message sent to the AFK player (for KICK/MESSAGE).
- `feedback-message`: (string, optional) Message sent to the staff member who used the action.
- Placeholders: `%player%` (AFK player), `%executor%` (staff member).

---

## mysql.yml

See [Storage / MySQL](mysql) for setup instructions.

- `enabled`: (bool) Enable MySQL storage for AFK data.
- `host`: (string) MySQL server address.
- `port`: (int) MySQL server port.
- `database`: (string) Database name.
- `username`: (string) Database user.
- `password`: (string) Database password. Leave blank for security; do not commit real credentials.

---

## messages/*.yml

Language files for all plugin messages. You can edit or add translations. Each key corresponds to a message or message group used by the plugin. Placeholders are documented in the config and code comments.

---
For more details, see the README.md or the docs/ folder.
