# AGENTS.md

Hearth & Comfort is a Fabric mod for Minecraft 26.4 and 26.1.2 (Java 25) that adds a comfort score for
decorated, roofed homes, a `/comfort` command that explains it, a Rested effect from resting at home
or sleeping, and its own content: the Hearth fireplace and the Mug of Cocoa. It answers https://peon.gg/requests/20.

## Commands

```sh
./gradlew spotlessApply                    # format (google-java-format)
./gradlew spotlessCheck build runGametest  # gate: format, compile with -Xlint:all -Werror, unit tests, server gametests, jar in build/libs
./gradlew -Pminecraft_version=26.1.2 build runGametest   # the same for the other version
scripts/capture.sh                         # run the client gametest on Xvfb and rebuild docs/screenshots
python3 scripts/make_art.py                # rebuild the Hearth and Mug textures, media/icon-400.png and the in-jar icon from the pixel grids in the script
./gradlew runClient                        # the game with the mod loaded
```

## Minecraft versions

`gradle.properties` picks the version a plain build targets (26.4). Each supported version has
`versions/<mc>.properties` (its Fabric API) and `src/mc/<mc>/{java,client/java,gametest/java}` for the few
classes whose code differs; build another with `-Pminecraft_version=26.1.2`. CI and the release build every
file in `versions/`, and each jar is named `hearth-and-comfort-<version>+<mc>.jar`. Code that touches an API
that differs between versions goes through that seam.

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]`
heading in CHANGELOG.md, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`.
`release.yml` checks the tag against `version`, refuses a version CurseForge already lists, builds every version, publishes the
GitHub release with the changelog section and attaches the jars, and uploads each to CurseForge project
1877397 (secret `CF_API_KEY`). The store text is `docs/store.md`, pasted by hand in Markdown mode after
it changes; `docs/store.json` holds the listing fields. `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- Comfort kinds are block tags under `data/hearthcomfort/tags/block/comfort/`, so packs can extend them.
- Every tunable value lives in the config with a default; the mod works with no config file present.
- Keep scoring logic free of Minecraft types where it can be, so JUnit covers it without a game.
- Every user-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.
- Every screenshot a doc references comes from `scripts/capture.sh`.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets; its `audit.py` checks this repo.
- `game-mod`: the MOD-* standards every cjber game mod meets.
- `minecraft-mod`: Fabric commands, gametests, captures, CI and release for Minecraft mods.

## Waivers

- The client gametest and `scripts/capture.sh` are not in CI: the client needs a software-rendered GPU
  that hosted runners do not give reliably. They run locally before a release, and CI runs the server
  gametests for both versions.
