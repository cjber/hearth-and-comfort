# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form.

## [Unreleased]

### Added

- Windows (glass, glass panes and stained glass) and storage (chests, barrels, copper chests and shulker boxes) now count as decoration kinds, raising the maximum comfort to 12. Torches, more work tables and wooden shelves count for their kinds.
- The HUD shows a resting countdown beside the Comfort readout and a Rested timer while the effect is active.
- Four advancements: Home, Warm Home (stand under a roof by a lit fire), Cosy (comfort 8), Fully Furnished (comfort 12) and Well Rested.
- `regenAmount` and `grantRestedOnSleep` options in `config/hearthcomfort.json`.
- A `/comfort` command that shows your comfort out of the maximum, whether the roof and a lit fire count, which kinds of decoration are counted and which are still missing.
- A build for Minecraft 26.1.2, beside the 26.4 one.
- A message and sound when Rested is granted, and a scripted capture pipeline that rebuilds the README and store screenshots on Xvfb, including the Well Rested toast and sleeping in bed.

### Changed

- The mod icon is Minecraft's campfire sprite on a flat background, replacing the generated fireplace image.
- Resting now only counts down while you are not already Rested, and sleeping uses the comfort score at the bed.
- Server gametests cover the comfort scan, decorations, roof and fire rules, and the Rested effect. Client gametests also check the HUD countdown, advancements, sleeping through the night and regeneration.

## [0.1.0] - 2026-12-15

### Added

- Comfort: nearby decoration raises your home's comfort, one point per distinct kind (bed, fire, seating, table, carpet, banner, plants, books, lighting) plus one for a roof overhead. Data packs can add kinds as `hearthcomfort:comfort/*` block tags.
- Rested: rest 20 seconds at home (sheltered, near a lit fire) or sleep through the night to gain regeneration and 10% speed for 8 minutes plus 1 minute per comfort point.
- A "Comfort: N" readout beside the hotbar while you are at home.
- `config/hearthcomfort.json` for radius, timings and buff strength.
- A mod icon, a stone fireplace with a sleeping cat, in the mod list and the README.
