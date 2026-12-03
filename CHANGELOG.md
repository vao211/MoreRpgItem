# Changelog

## [1.0.0-weapons] - 2026-12-03

### Added
- **3D Shields (`shields_v1.json`)**: Added *Radiant* (`radiant_shield`), *WildFire Genesis* (`wildfire_genesis_shield`), and *Celestial Guard* (`celestial_guard_shield`) with Arsenal-style 3D models, blocking predicates, and on-block passives.
- **Magic Staves**: Added *BlackFire Torch*, *Seraph's Embrace*, *Blizzard Rod*, and *Gaia's Power* with 32x32 textures, `medium_staff` display models, and school-specific passives.
- **Bard Instruments**: Added *Lyre of Burning Sun*, *Lyre of Chaos*, *Lute of Destruction* (flying wind charge projectile), *Lute of Heaven* (falling magma block meteor), *Inferno Harp Crossbow*, and *Venominaga Harp Crossbow* with 3D models and Bards RPG animations/tags.
- **Witcher Swords**: Added *Anubis* (`anubis_sword`) and *Osiris* (`osiris_sword`) with `witcher_rpg:defensive_witcher_mechanics` and `witcher_rpg:witcher_sword_attack`.
- **Collapsible Passive Tooltips**: Added RPG Series-style `Passives:` section below `Spells:` using Spell Engine's `Tooltip Details` / `Bypass Spell Hotbar` keybind.
- **Localization & Mod Icon**: Added 256x256 mod icon (`assets/morerpgitem/icon.png`) and full `en_us` / `vi_vn` translations for all items, passive names/descriptions, status effects, and attributes.

### Fixed
- Prevented `NullPointerException` in `onRangedProjectileSpawn` / `onRangedProjectileHit` when external mod projectiles return a `null` weapon stack.
- Fixed chunk-load arrow respawn loop on *Dominik's Regards* arrows and set all bonus/scatter arrows to `PickupPermission.DISALLOWED`.
- Added `ServerLifecycleEvents.SERVER_STOPPED` cleanup for runtime cooldowns, tracked projectiles, and active shields to prevent cross-world lockouts in singleplayer.
- Standardized item class names (`ModMeleeWeaponItem`, `ModStaffItem`, `ModShieldItem`).
