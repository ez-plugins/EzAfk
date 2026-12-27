---
layout: home
title: AFK Plugin for Minecraft Servers
nav_order: 1
description: "Free AFK plugin for Paper, Spigot and Purpur: AFK pool rewards, AFK zones, auto-AFK, AFK kick and anti-AFK bypass."
permalink: /
---

# EzAfk

[![Modrinth Version](https://img.shields.io/modrinth/v/ezafk)](https://modrinth.com/plugin/ezafk)
[![Release](https://img.shields.io/github/v/release/ez-plugins/EzAfk)](https://github.com/ez-plugins/EzAfk/releases)
[![Modrinth Downloads](https://img.shields.io/modrinth/dt/ezafk)](https://modrinth.com/plugin/ezafk)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

**EzAfk** is a powerful and flexible AFK management plugin for Spigot, Bukkit, Paper, and Purpur servers.
It provides advanced AFK detection, player management, and deep integration with popular plugins and server systems.

**Start here:** [How to set up an AFK pool with rewards](guides/afk-pool-rewards)

---

## Features

- **Automatic AFK detection**: idle timeout with configurable thresholds
- **AFK kick warnings**: multi-stage countdown messages before kicking inactive players
- **GUI overview**: in-game panel to view and manage AFK players
- **AFK zones**: region-based AFK rules and rewards
- **Multi-language support**: `EN`, `ES`, `NL`, `RU`, `ZH`, `DE` out of the box
- **Storage backends**: YAML, SQLite, and MySQL supported
- **Anti-bypass detection**: catches water flow, vehicle, and bubble column tricks
- **Developer API**: cancellable `PlayerAfkStatusChangeEvent` and `AfkReason` enum
- **Integrations**: Economy/Vault, PlaceholderAPI, Tab, WorldGuard, Simple Voice Chat

---

## Quick start

**1. Download and install:**

Download the latest EzAfk `.jar` from [Modrinth](https://modrinth.com/plugin/ezafk)
and place it in your server's `plugins/` folder. Restart the server.

**2. Configure:**

Edit the files generated in `plugins/EzAfk/`:

```text
config.yml    main settings (AFK timeout, kick, zones)
gui.yml       GUI layout and item settings
mysql.yml     database connection (only needed for MySQL)
messages/     per-language message files
```

**3. Set permissions:**

Grant `ezafk.*` to administrators, or assign individual nodes. See the
[Permissions](permissions) page for the full list.

---

## Documentation

| Page | What it covers |
|------|----------------|
| [Getting Started](getting-started) | Install, first config, verify it works |
| [Commands](commands) | All `/afk` commands, arguments, and permission nodes |
| [Configuration](configuration) | Every config option explained |
| [Features](features/) | AFK detection, anti-bypass, kick, GUI, zones, economy, leaderboard (each with config) |
| [Permissions](permissions) | Permission nodes and defaults |
| [Messages](messages) | Customising plugin messages and language files |
| [Storage](mysql) | YAML, SQLite, and MySQL storage backends |
| [Integrations](integrations) | Economy, PlaceholderAPI, Tab, WorldGuard, and more |
| [FAQ & Troubleshooting](faq) | Common questions and solutions |
| [Developer API](api/) | Events and enums for plugin developers |
