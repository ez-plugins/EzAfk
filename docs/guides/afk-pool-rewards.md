---
title: AFK Pool with Rewards
nav_order: 3
description: "How to set up an AFK pool with money, item or command rewards on a Paper, Spigot or Purpur Minecraft server."
---

# How to set up an AFK pool with rewards

An AFK pool is an area where players earn a reward every few minutes while they are AFK. This guide
builds one with [EzAfk](https://modrinth.com/plugin/ezafk) in about five steps.

## What you need

- A Paper, Spigot or Purpur server with EzAfk installed
- Optional: WorldEdit, to select the area with a wand
- Only for money rewards: Vault and an economy plugin

## 1. Build the pool

Build the area where players will wait. Use still water or a dry floor: a player who is moving is
not AFK.

## 2. Create the zone

With WorldEdit, select the two opposite corners and run:

```text
/afk zone add pool
```

Without WorldEdit, stand at one corner and run `/afk zone pos1`, stand at the opposite corner and run
`/afk zone pos2`, then run `/afk zone add pool`. Make the second position a few blocks higher, so the
zone covers players who jump or swim.

Creating zones needs the `ezafk.zone.manage` permission.

## 3. Add the reward

Open `plugins/EzAfk/zones.yml`. Keep the coordinates that are already there and add a `reward` block
to your zone. This example gives one gold nugget every five minutes and needs no other plugins:

```yaml
enabled: true
regions:
  - name: pool
    world: world
    x1: 100
    y1: 64
    z1: 100
    x2: 110
    y2: 68
    z2: 110
    reward:
      enabled: true
      interval-seconds: 300
      type: command
      command: "give %player% minecraft:gold_nugget 1"
      max-stack: 0
```

`max-stack: 0` keeps the rewards coming. A higher number stops them after that many payouts until the
player leaves the zone or stops being AFK.

### Item rewards

```yaml
    reward:
      enabled: true
      interval-seconds: 300
      type: item
      item:
        material: EMERALD
        amount: 1
```

### Money rewards

```yaml
    reward:
      enabled: true
      interval-seconds: 300
      type: economy
      amount: 5.0
```

Money rewards also need this in `config.yml`:

```yaml
economy:
  enabled: true
  cost:
    enter:
      enabled: false
```

Turning the economy on also turns on a charge of 25 for going AFK, unless you set
`economy.cost.enter.enabled` to `false`.

## 4. Reload

```text
/afk reload
```

On EzAfk 3.3.1 and earlier, run this again after every server restart, or zones stay inactive.

## 5. Test it

1. Stand in the pool and type `/afk`.
2. Stand still and wait for one interval. Set `interval-seconds: 10` while testing.
3. Run `/afk zone players` to check that EzAfk sees you in the zone.

Players who do not type `/afk` are marked AFK after `afk.timeout` seconds (300 by default), and the
reward timer starts then.

## Troubleshooting

**No reward arrives.** Check that `enabled: true` is at the top of `zones.yml`, that the zone has
`reward.enabled: true`, and that you ran `/afk reload`.

**Operators are never marked AFK automatically.** They have `ezafk.bypass` by default. Test with a
normal player, or use `/afk`.

**Players are kicked from the pool.** If `kick.enabled` is `true`, the kick timer also applies in
reward zones. Give trusted ranks `ezafk.bypass` and let them use `/afk`, or turn the kick off.

**Alt accounts farm the pool.** Turn on the checks under [anti-bypass](../features/anti-bypass.html)
to stop auto-clickers and walking machines.

## More

- [All zone settings](../features/afk-zones.html)
- [Download EzAfk on Modrinth](https://modrinth.com/plugin/ezafk)
- [Ask for help on Discord](https://discord.gg/yWP95XfmBS)
