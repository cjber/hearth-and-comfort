Makes a cosy home worth building. Decorate a roofed room to raise its comfort, then rest by the fire or
sleep through the night to become Rested: regeneration and a little speed, for longer the cosier it is.
For players who want Valheim's comfort system in Minecraft.

![A cosy room with the Well Rested advancement toast, the message You feel rested, the Rested timer and Comfort 12](https://raw.githubusercontent.com/cjber/hearth-and-comfort/main/docs/screenshots/well-rested-toast.png)

Resting at home beside a lit campfire: the Well Rested advancement toast, the message You feel rested,
the Rested timer and comfort 12.

## What it does

- **Comfort.** One point for each distinct kind of decoration within 8 blocks: bed, lit fire, seating
  (stairs), table, carpet, banner, potted plant, books and shelves, lighting, windows, and storage. One
  more point for a roof overhead, up to 12. Add furniture to your home and the score climbs. Data
  packs can add more kinds as `hearthcomfort:comfort/<name>` block tags.
- **At home.** Under a roof with a lit campfire or fire nearby. A "Comfort: N" readout appears beside
  the hotbar, with a countdown showing how long until Rested starts.
- **Rested.** Stay at home for 20 seconds while not already Rested, or sleep through the night.
  Regeneration and 10% speed for 8 minutes plus 1 minute per comfort point. A timer beside the hotbar
  and in the effect list shows how long is left.
- **Advancements.** Four advancements mark settling in at home, reaching comfort 8 and 12, and
  becoming Rested.

![A timber room with windows and storage, the Comfort 12 readout and the resting countdown](https://raw.githubusercontent.com/cjber/hearth-and-comfort/main/docs/screenshots/at-home-resting.png)

A timber room with windows, a bed, storage, a table and a lit campfire: comfort 12, and the resting
countdown beside the hotbar.

![The same room with the Rested icon in the top right and the Rested timer beside the hotbar](https://raw.githubusercontent.com/cjber/hearth-and-comfort/main/docs/screenshots/at-home-rested.png)

The same room with the Rested icon in the top right and the Rested timer and comfort 12 beside the
hotbar.

![The same room from outside, with no readout beside the hotbar](https://raw.githubusercontent.com/cjber/hearth-and-comfort/main/docs/screenshots/outside.png)

The same room from outside. The readout only appears when you are sheltered and near a lit fire.

![The inventory showing Rested with its time left](https://raw.githubusercontent.com/cjber/hearth-and-comfort/main/docs/screenshots/rested-effect.png)

Rested in the inventory, with its time left.

![Sleeping in the red bed at night in the lit room, with Leave Bed and comfort 12](https://raw.githubusercontent.com/cjber/hearth-and-comfort/main/docs/screenshots/sleeping.png)

Sleeping in the red bed at night in the lit room, with the Leave Bed button and comfort 12 beside the
hotbar.

## Configure

The mod works as soon as it is installed and writes `config/hearthcomfort.json` on first start. Restart
the game or server after editing. The file controls the comfort radius, rest time, Rested duration,
healing amount and interval, speed bonus and whether sleeping grants Rested. See the README for every
field and its default.

## Requirements

Minecraft 26.4, Fabric Loader, Fabric API and Java 25. Install on both the server and every client so
the server can track comfort and the client can draw the HUD. No other mods are required.

The source is on [GitHub](https://github.com/cjber/hearth-and-comfort), and the mod was requested on
[peon.gg](https://peon.gg/requests/20). It was written with help from AI coding agents and tested in the
game.
