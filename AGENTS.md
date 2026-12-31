# AGENTS.md

Hearth & Comfort is a Minecraft mod for Fabric, NeoForge and Forge that adds a comfort score for
decorated, roofed homes, a `/comfort` command that explains it, a Rested effect from resting at home
or sleeping, and its own content: the Hearth fireplace and the Mug of Cocoa. It answers https://peon.gg/requests/20.

## Commands

```sh
./gradlew spotlessApply                    # format (google-java-format)
./gradlew spotlessCheck build runGametest  # gate: format, compile with -Xlint:all -Werror, unit tests, server gametests, jar in build/libs
./gradlew -Pminecraft_version=26.1.2 build runGametest   # Fabric
./gradlew --no-configuration-cache -Pminecraft_version=1.21.1 -Ploom.platform=neoforge build runGametest
./gradlew --no-configuration-cache -Pminecraft_version=1.20.1 -Ploom.platform=forge build runGametest
scripts/capture.sh                         # run the client gametest on Xvfb and rebuild docs/screenshots
python3 scripts/make_art.py                # rebuild the Hearth and Mug textures, media/icon-400.png and the in-jar icon from the pixel grids in the script
./gradlew runClient                        # the game with the mod loaded
```

## Minecraft versions

Use JDK 25 to run Gradle. The default is Fabric 26.4. Each Fabric version has its API pin in
`versions/<mc>.properties` and adapters in `src/mc/<mc>`. The Fabric jars are named
`hearth-and-comfort-<version>+<mc>.jar`. The 26.4 jar also loads on 26.4.1:
`-Pruntime_version=26.4.1` compiles and tests the same sources there.

For Forge 1.20.1 and NeoForge 1.21.1, `settings.gradle` selects `build.legacy.gradle`. JDK 21 runs their
tests. Forge targets Java 17 and NeoForge targets Java 21. Shared adapters live in `src/legacy` and each
loader has its own entry points in `src/forge` or `src/neoforge`. Edit the source data in
`src/main/resources`. The build converts it with `gradle/legacy_resources.gradle` and produces
`hearth-and-comfort-<loader>-<version>+<mc>.jar`.

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]`
heading in CHANGELOG.md, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`.
`release.yml` checks the tag against `version`, then `scripts/release.py` (the list of targets and shipped
files, also used by CI) builds and tests every target and checks every jar, CurseForge game version and already
listed file before the GitHub release is published and each jar is uploaded to CurseForge project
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
- `minecraft-mod`: Build commands, gametests, captures, CI and release for Minecraft mods.

## Waivers

- The client gametest and `scripts/capture.sh` are not in CI: the client needs a software-rendered GPU
  that hosted runners do not give reliably. They run locally before a release, and CI runs the server
  gametests for every target.
