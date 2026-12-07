# tkChat

tkChat is a Velocity-led chat system for Paper, Purpur, Fabric, and Forge networks. It provides global and
server-local chat, groups, direct messages, configurable formatting, LuckPerms permissions, and
LibertyBans mute enforcement from one proxy plugin.

## Features

- Configurable global and server-local channels, plus one-off sends without changing channel
- Persistent public/private groups, group invitations, direct messages, replies, ignores, and social spy
- MiniMessage formats, LuckPerms prefixes/suffixes, clickable links, mentions, item links, and coordinates
- Network broadcasts, channel-aware chat clearing, `/me`, and configurable player notifications
- MariaDB-backed social state and optional RabbitMQ fan-out for multi-proxy networks

Messages are rendered as server-authored chat. They look like normal chat but cannot be reported through
Mojang's signed-chat reporting interface.

## Requirements

- Velocity 4.1 running Java 25 or newer; Minecraft 26.3 requires Velocity 4.2.0 or newer
- SignedVelocity on Velocity and every Paper/Purpur or Fabric backend
- LuckPerms and LibertyBans on Velocity; neither is required on the backends
- MariaDB 10.6 or newer by default
- Correct Velocity player-info forwarding for production networks
- RabbitMQ only when chat must fan out across multiple Velocity processes

Fabric backends also need Fabric API and FabricProxy-Lite. Forge backends need Proxy Compatible Forge.
Configure the forwarding mod with the same Velocity modern-forwarding secret. The Forge tkChat bridge
suppresses native chat itself, so SignedVelocity is not required on Forge backends; this does not make it
a general SignedVelocity replacement for other proxy-integrated mods.

| Backend | tkChat artifact | Java | Additional requirement |
| --- | --- | --- | --- |
| Paper/Purpur 1.21-1.21.11 | `tkChat-Paper-1.21.x-<version>.jar` | 21+ | Paper-compatible server |
| Paper/Purpur 26.1.1-26.1.2 | `tkChat-Paper-26.1.x-<version>.jar` | 25+ | There was no upstream Paper 26.1 build |
| Paper/Purpur 26.2 | `tkChat-Paper-26.2-<version>.jar` | 25+ | Paper-compatible server |
| Paper/Purpur 26.3 | `tkChat-Paper-26.3-<version>.jar` | 25+ | Paper-compatible server; upstream Paper builds are currently alpha |
| Fabric 1.21-1.21.11 | `tkChat-Fabric-1.21.x-<version>.jar` | 21+ | Fabric Loader 0.15.11+ and a matching Fabric API |
| Fabric 26.1-26.1.2 | `tkChat-Fabric-26.1.x-<version>.jar` | 25+ | Fabric Loader 0.19.0+ and a matching Fabric API |
| Fabric 26.2 | `tkChat-Fabric-26.2-<version>.jar` | 25+ | Fabric Loader 0.19.0+ and a matching Fabric API |
| Fabric 26.3 | `tkChat-Fabric-26.3-<version>.jar` | 25+ | Fabric Loader 0.19.5+ and Fabric API 0.161.0+26.3 or newer for 26.3 |
| Forge 1.20-1.20.1 | `tkChat-Forge-1.20-1.20.1-<version>.jar` | 17+ | Forge 46-47 and Proxy Compatible Forge |
| Forge 1.20.2-1.20.4 | `tkChat-Forge-1.20.2-1.20.4-<version>.jar` | 17+ | Forge 48-49 and Proxy Compatible Forge |
| Forge 1.20.6 | `tkChat-Forge-1.20.6-<version>.jar` | 21+ | Forge 50 and Proxy Compatible Forge |
| Forge 1.21, 1.21.1, 1.21.3-1.21.5 | `tkChat-Forge-1.21-1.21.5-<version>.jar` | 21+ | Forge 51-55 and Proxy Compatible Forge; Forge did not publish 1.21.2 |
| Forge 1.21.6-1.21.10 | `tkChat-Forge-1.21.6-1.21.10-<version>.jar` | 21+ | Forge 56-60 and Proxy Compatible Forge |
| Forge 1.21.11 | `tkChat-Forge-1.21.11-<version>.jar` | 21+ | Forge 61 and Proxy Compatible Forge |
| Forge 26.1-26.1.2 | `tkChat-Forge-26.1.x-<version>.jar` | 25+ | Forge 62-64 and Proxy Compatible Forge |
| Forge 26.2 | `tkChat-Forge-26.2-<version>.jar` | 25+ | Forge 65 and Proxy Compatible Forge |
| Forge 26.3 | `tkChat-Forge-26.3-<version>.jar` | 25+ | Forge 66 and Proxy Compatible Forge |

Forge did not publish a build for Minecraft 1.20.5.

Some SignedVelocity 26.x builds require Fabric Loader 0.19.3, which then becomes the effective minimum.

Forge 26.3 startup has been checked with Proxy Compatible Forge 1.3.1. Its
[upstream support list](https://github.com/adde0109/Proxy-Compatible-Forge#supported-versionsplatforms)
currently ends at 26.2; authenticated forwarding on 26.3 has not yet been verified end to end.

### Minecraft 26.4 Release Candidate 1

Build and test the Fabric preview with Java 25. The server needs Fabric Loader 0.20.1 or newer and
Fabric API 0.169.1+26.4 or newer for RC 1.

```sh
./gradlew :fabric-26-4-rc-1:test :fabric-26-4-rc-1:jar
```

The jar is `fabric-targets/fabric-26-4-rc-1/build/libs/tkChat-Fabric-26.4-rc-1-<version>.jar`.
It targets RC 1 exactly and is available as a local build. The bridge starts with SignedVelocity 1.5.0.
FabricProxy-Lite 2.12.0 fails at startup on RC 1 because its login mixin targets a field that changed.
Use this preview for backend testing.

## Installation

1. Download the release from Modrinth or [GitHub Releases](https://github.com/thaddeuskkr/tkChat/releases).
2. Put `tkChat-Velocity-<version>.jar` and SignedVelocity in Velocity's `plugins` directory.
3. Put the matching tkChat backend artifact on every backend. Also install SignedVelocity on Paper/Purpur
   and Fabric backends.
4. On Fabric, also install Fabric API and FabricProxy-Lite and configure modern forwarding.
5. On Forge, also install Proxy Compatible Forge and configure modern forwarding. No client mod is needed.
6. Install LuckPerms and LibertyBans on Velocity.
7. Start Velocity once to generate `plugins/tkchat/config.yml` and `plugins/tkchat/messages.yml`.
8. Configure the `mariadb` section. Credentials can instead be supplied with
   `TKCHAT_MARIADB_URL`, `TKCHAT_MARIADB_USERNAME`, and `TKCHAT_MARIADB_PASSWORD`.
9. Restart Velocity. tkChat creates its InnoDB tables, keys, and indexes automatically.

RabbitMQ is disabled by default and is unnecessary for a single Velocity process. For multiple proxies,
enable it, set `TKCHAT_RABBITMQ_URI` or `rabbitmq.uri`, and give every proxy a unique `instance-id`.
Sharing an instance ID causes messages to be load-balanced instead of delivered to every proxy.

`/tkchat reload` reloads channels, aliases, formats, messages, chat limits, mentions, item links,
coordinates, notifications, and moderation settings. Changes to `instance-id`, `mariadb`, or `rabbitmq`
require a Velocity restart.

## Commands

Every command is also available below the stable `/tkchat` root. For example, `/msg Steve hello`
can be run as `/tkchat message Steve hello`. Configured short channel aliases such as `/g` remain
standalone commands and are not `/tkchat` subcommands.

| Command and arguments | Aliases | Purpose |
| --- | --- | --- |
| `/tkchat` | - | Show the running version |
| `/tkchat help [command]` | - | Show commands available to the sender or detailed command help |
| `/tkchat reload` | - | Reload the Velocity configuration |
| `/channel [channel] [player]` | `/ch` | View or change an active channel; `player` targets another online player |
| `/<channel> [message]` | Configured per channel, such as `/g` and `/l` | Switch channel, or send once when `message` is supplied |
| `/msg <player> <message>` | `/tell`, `/w`, `/message` | Send a direct message |
| `/reply <message>` | `/r` | Reply to the last direct-message conversation |
| `/me <action>` | - | Send an action to the active channel |
| `/group` | `/party` | Show the current group, members, owner, visibility, and pending invitations |
| `/groupchat [message]` | `/gc`, `/pc` | Switch to group chat, or send once when `message` is supplied |
| `/ignore <player>` | `/block` | Toggle ignoring a player |
| `/dmtoggle` | - | Toggle incoming direct messages |
| `/broadcast <message>` | `/bc` | Broadcast across the network |
| `/clearchat <channel>` | - | Clear chat for a channel; channel aliases are accepted |
| `/socialspy [on\|off]` | `/spy` | Toggle social spy or choose its state explicitly |

### Group commands

- `/group create <name> [password]` creates a public group without a password or a private group with one.
- `/group list` lists public groups. `tkchat.bypass.private_groups` also reveals private groups.
- `/group join <name> [password]` joins a group and notifies its online members.
- `/group invite <player>` invites an online player; any member can invite.
- `/group accept <name>` accepts an unexpired invitation without requiring the password.
- `/group leave` leaves the current group.
- `/group chat <message>` sends one group message.

Group names are case-insensitively unique and must match `[A-Za-z0-9_-]{1,32}`. Invitations expire
after five minutes. A member can also select their group by name with `/channel <group>`.

The proxy blocks `/minecraft:msg`, `/minecraft:tell`, `/minecraft:w`, and `/minecraft:me` so the
namespaced vanilla commands cannot bypass tkChat moderation.

## Permissions

tkChat denies access by default. Permission names are fixed, lowercase LuckPerms nodes.

### Commands and channels

| Permission | Purpose |
| --- | --- |
| `tkchat.command.<command>` | Use a command; canonical names are listed below |
| `tkchat.command.channel.others` | Change another online player's active channel |
| `tkchat.channel.<channel>.send` | Send to a configured channel |
| `tkchat.channel.<channel>.receive` | Receive a configured channel |
| `tkchat.socialspy.default` | Start each proxy session with social spy enabled when also granted `tkchat.command.socialspy` |

Canonical command names are `channel`, `message`, `reply`, `me`, `group`, `groupchat`, `ignore`,
`dmtoggle`, `broadcast`, `clearchat`, `socialspy`, and `reload`. Aliases and `/tkchat` subcommands use
the canonical command permission.

Social spy checks the default permission on the first backend connection of each proxy session.
Players can use `/spy off` for the rest of that session, including when switching backends.

Channel permissions are derived from the configured channel ID. For example, the default global
channel uses `tkchat.channel.global.send` and `tkchat.channel.global.receive`.

### Bypasses

| Permission | Purpose |
| --- | --- |
| `tkchat.bypass.ratelimit` | Ignore the chat rate limit |
| `tkchat.bypass.links` | Make URLs clickable |
| `tkchat.bypass.private_groups` | View and join private groups without an invitation or password |
| `tkchat.bypass.group_join_notifications` | Join groups without notifying members |
| `tkchat.bypass.global_player_notifications` | Always receive network join/leave and server-switch notices |
| `tkchat.bypass.channel_restrictions` | Ignore channel and group send/receive restrictions |
| `tkchat.bypass.chat_clear` | Keep chat history when `/clearchat` is used |

### Player formatting

`tkchat.format.<format>` allows a MiniMessage style in the player's own messages:

- Decorations: `bold`, `italic`, `underlined`, `strikethrough`, `obfuscated`
- Named colors: `black`, `dark_blue`, `dark_green`, `dark_aqua`, `dark_red`, `dark_purple`, `gold`,
  `gray`, `dark_gray`, `blue`, `green`, `aqua`, `red`, `light_purple`, `yellow`, `white`
- Other visual formats: `hex`, `gradient`, `transition`, `rainbow`, `pride`, `shadow`, `font`,
  `reset`, `newline`

`grey` and `dark_grey` use the corresponding `gray` permissions. Tag aliases such as `<b>`, `<i>`,
`<em>`, `<u>`, `<st>`, and `<obf>` use their canonical permission. Grant all player styles with
`tkchat.format.*`.

For example, `<red>`, `<color:red>`, and `<c:red>` require `tkchat.format.red`. Colors used inside
gradients, transitions, and shadows also require their named-color permission or `tkchat.format.hex`.

Player messages cannot use behavior/content tags such as click, hover, insertion, selector, score,
NBT, translation, keybind, sprite, or head. Disallowed tags are displayed literally.

Example starter permissions:

```text
/lp group default permission set tkchat.command.channel true
/lp group default permission set tkchat.command.message true
/lp group default permission set tkchat.command.reply true
/lp group default permission set tkchat.command.me true
/lp group default permission set tkchat.command.group true
/lp group default permission set tkchat.command.groupchat true
/lp group default permission set tkchat.command.ignore true
/lp group default permission set tkchat.command.dmtoggle true
/lp group default permission set tkchat.channel.global.send true
/lp group default permission set tkchat.channel.global.receive true
/lp group default permission set tkchat.channel.local.send true
/lp group default permission set tkchat.channel.local.receive true
/lp group default permission set tkchat.channel.group.send true
/lp group default permission set tkchat.channel.group.receive true
```

When upgrading from versions before 0.6.0, replace `tkchat.channels.<channel>.*` grants with
`tkchat.channel.<channel>.*`.

LuckPerms checks include the active backend as the `server` context. Backend-only contexts such as
world, dimension, gamemode, and region are not inferred by the proxy.

## Formatting and configuration

The main settings are in `plugins/tkchat/config.yml`. Command responses are MiniMessage templates in
`plugins/tkchat/messages.yml`. Missing settings and response keys use the bundled defaults without
overwriting existing files.

Configured channels live under `channels` and define an `id`, aliases, display name, `GLOBAL` or
`SERVER` scope, and MiniMessage format. Channel, group, direct-message, `/me`, broadcast, chat-clear,
social-spy, and player-notification formats are under `formats`.

| Format | Placeholders |
| --- | --- |
| Channel, group, and `/me` | `<prefix>`, `<name>`, `<user>`, `<suffix>`, `<target>`/`<channel>`, `<server>`, `<message>` |
| Direct incoming/outgoing | `<name>`, `<target>`, `<message>` |
| Broadcast | `<message>` |
| Chat clear | `<name>`, `<target>` |
| Social spy | `<prefix>`, `<name>`/`<user>`, `<suffix>`, `<target>`/`<channel>`, `<server>`, `<message>` |
| Local/global join and leave | `<name>`, `<server>` |
| Server switch | `<user>`/`<name>`, `<old_server>`, `<new_server>` |
| Item-link format | `<amount>`, `<item_name>` |
| Coordinate format | `<x>`, `<y>`, `<z>`, `<world>`, `<server>` |

In social spy, `<target>` is the channel display name, group name, or DM recipient. `<server>` is
the sender's backend name as registered in Velocity. The default shows both, for example
`SS [Local @ survival]`. On an existing proxy, replace `[<target>]` with `[<target> @ <server>]`
in `formats.social-spy` and run `/tkchat reload`.

Administrator-controlled formats and LuckPerms prefixes/suffixes may use MiniMessage. Player input,
names, group names, and other runtime values are inserted literally and cannot inject formatting.
Set `formats.response-prefix` to an empty string to remove the prefix from command responses.

### Mentions, items, and coordinates

- `@Username` mentions are case-insensitive, work across routed channels and broadcasts, and can
  highlight the recipient and play a configurable sound. Configure them under `mentions`.
- `<item>` and `[item]` show the sender's main-hand item with hover details. Configure placeholders,
  display format, and response timeout under `item-links`.
- `<coords>` and `[coords]` insert the sender's block coordinates. Configure placeholders, display
  format, and response timeout under `coordinates`.

Item and coordinate placeholders apply to channel, group, direct, `/me`, and broadcast messages.

### External chat placeholders

Install an optional provider on servers that need to resolve its placeholders.

| Provider | Install on | Example | Player permission |
| --- | --- | --- | --- |
| [PlaceholderAPI](https://modrinth.com/plugin/placeholderapi) | Paper or Purpur | `%player_name%` | `tkchat.placeholder.papi.player_name` |
| [Text Placeholder API](https://modrinth.com/mod/placeholder-api) | Fabric | `%player:displayname%` | `tkchat.placeholder.fabric.player.displayname` |
| [MiniPlaceholders](https://modrinth.com/plugin/miniplaceholders) | Paper, Purpur, Fabric, or Velocity | `<expansion_name>` | `tkchat.placeholder.mini.expansion_name` |

Use a provider release compatible with the installed server. MiniPlaceholders publishes compatible
Fabric releases from 1.21.4 through 26.2, and Paper/Purpur releases through 26.2.

- Put provider tokens directly in channel, group, direct, `/me`, broadcast, or social-spy formats.
  Format tokens expand for all senders. Tokens typed into chat require the corresponding permission.
- Grant all player tokens to administrators with `tkchat.placeholder.*`, or one provider with
  `tkchat.placeholder.papi.*`, `tkchat.placeholder.fabric.*`, or `tkchat.placeholder.mini.*`.
  Nodes are lowercase. In token names, punctuation other than `_` or `-` is encoded as
  `~hex~` (for example, a dot is `~2e~`). The Fabric namespace and path are separated by a dot.
  Fabric and MiniPlaceholders arguments use the permission for the named placeholder.
- Backend expansions use the sender on the server where the chat originated. The originating proxy
  can also supply MiniPlaceholders values. Everyone receives the same resolved data, including across
  RabbitMQ. Recipient-specific and relational expansions have no recipient context in chat.
- tkChat looks up up to 16 distinct tokens per message. Unknown, disallowed, or unavailable tokens
  stay visible as typed. The optional
  `external-placeholders` settings control enablement and how long tkChat waits for a response.

### Player notifications

`notifications.local-join`, `local-leave`, `global-join`, and `global-leave` explicitly enable or
disable their corresponding formats. Local notices reach the affected backend; global notices reach
the network when a player enters or leaves the proxy. If both are enabled, ordinary viewers on the
affected backend see only the local notice.

Viewers with `tkchat.bypass.global_player_notifications` receive the global notice even when its
toggle is disabled, and receive it instead of the local notice on the affected backend. They also
receive one `formats.server-switch` summary for server changes. Ordinary viewers never receive the
switch summary; if local notices are enabled, they see the usual leave on the old server and join on
the new server.

## Multi-proxy limitation

RabbitMQ fans out global and already-addressed group messages. `/msg` recipient lookup and
`/group invite` currently search only the sender's Velocity process, so they cannot target a player
connected through another proxy without a shared presence directory.
