# More RPG Items (`morerpgitem`)

A **Minecraft 1.21.1 (Fabric)** expansion mod built for the **RPG Series** ecosystem, adding endgame Tier 4–5 Relics, Jewelry, Melee Weapons, Staves, Bard Instruments, Bows/Crossbows, and 3D Shields with custom passives, status effects, and full English & Vietnamese localization.

## Features

- **Relics & Jewelry (Trinkets)**: Elemental relics, class emblems, cloaks, gauntlets, hats/diadems, belts (including *Eternity Belt* fatal-damage revival), and attribute rings.
- **Melee Weapons**: 28 custom melee weapons (Swords, Claymores, Glaives, Hammers, Scythes, Rapiers, Axes, and 3D Gauntlets) with unique passive abilities and Better Combat integration.
- **Bard Instruments (3D Models)**:
  - *Lyre of Burning Sun* & *Lyre of Chaos*
  - *Lute of Destruction* (tracked exploding wind charges) & *Lute of Heaven* (falling Magma Block meteors)
  - *Inferno Harp Crossbow* & *Venominaga Harp Crossbow* (3-bolt scatter volleys)
- **Elemental & Hybrid Staves**: *BlackFire Torch*, *Seraph's Embrace*, *Blizzard Rod*, and *Gaia's Power*.
- **Ranged Weapons**: *Mortal Reminder*, *Dominik's Regards*, *Ecliping Bow*, and *Terminus*.
- **3D Shields**: *Radiant*, *WildFire Genesis*, and *Celestial Guard* with Arsenal-style 3D models and on-block team/counter passives.
- **RPG Series Collapsible Tooltips**: Passive names & descriptions integrate with Spell Engine's `Tooltip Details` / `Bypass Spell Hotbar` keybind.
- **Friendly Fire Gamerule**: Server-synced `friendlyFire` gamerule integrated with Spell Engine `EntityRelations` and FTB Teams.
- **Bilingual Support**: Complete `en_us` and `vi_vn` translations for items, passives, spells, status effects, and custom attributes (`Armor Penetration`, `Armor Penetration %`).

## Requirements

- **Minecraft**: `1.21.1`
- **Fabric Loader**: `>=0.16.14`
- **Fabric API**
- **Trinkets** (`>=3.10.0`)
- **Spell Engine** & **Spell Power**
- **More RPG Library** & **Extra RPG Attributes**

## Optional Integrations

- **Better Combat**, **Wizards**, **Paladins & Priests**, **Elemental Wizards**, **Bards (RPG Series Plus)**, **Witcher Class Mod**, **Berserker Class Mod**, **Dungeon Difficulty**

## Configuration

All item stats, passive ratios, cooldowns, and loot settings are configurable via JSON files in `config/morerpgitem/`:
- `tweaks.json`
- `equipment_v2.json`
- `ranged_v1.json`
- `shields_v1.json`
- `relics_v1.json`
- `jewelry_v1.json`
- `effects_v1.json`
- `loot_v1.json`
