# AGENTS.md

Hearth & Comfort is a Fabric mod for Minecraft 26.4 and 26.1.2 (Java 25) that brings Valheim's comfort and Rested
mechanics to Minecraft. It answers https://peon.gg/requests/20.

## Commands

```sh
./gradlew spotlessApply   # format (google-java-format)
./gradlew spotlessCheck build   # the gate: format, compile with -Xlint:all -Werror, unit tests, jar in build/libs
./gradlew runClient       # the game with the mod loaded
xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew runClientGameTest   # in-game test: builds a room, checks comfort and Rested, saves README screenshots to build/run/clientGameTest/screenshots
```

## Minecraft versions

`gradle.properties` picks the version a plain build targets (26.4). Each supported version has
`versions/<mc>.properties` (its Fabric API) and `src/mc/<mc>/{java,client/java,gametest/java}` for the few
classes whose code differs; build another with `-Pminecraft_version=26.1.2`. CI and the release build every
file in `versions/`, and each jar is named `hearth-and-comfort-<version>+<mc>.jar`.

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]` heading in CHANGELOG.md, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`. `release.yml` builds the jar, publishes the GitHub release and uploads to CurseForge project 1877397 (secret `CF_API_KEY`). The store copy is `docs/store.json` and the description `docs/curseforge.md`; `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- Comfort categories are block tags under `data/hearthcomfort/tags/block/comfort/`, so packs can extend them.
- Every tunable value lives in the config with a default; the mod works with no config file present.
- Keep scoring logic free of Minecraft types where it can be, so JUnit covers it without a game.
- Every user-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets; its `audit.py` checks this repo.
