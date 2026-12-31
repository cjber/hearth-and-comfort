#!/usr/bin/env python3
"""Every file a release ships: build and test them, then check and upload them to CurseForge.

release.py build [TARGET...]   gradle build and server gametests (every target when none is named)
release.py jars VERSION        the jars to attach, one per line
release.py check VERSION       fail unless every jar is right and CurseForge can take each one
release.py upload VERSION      run the check, then upload every jar with notes.md as its changelog
"""

import json
import os
import subprocess
import sys
import urllib.error
import urllib.request
import zipfile
from dataclasses import dataclass
from pathlib import Path

PROJECT_ID = "1877397"
UPLOAD_API = "https://minecraft.curseforge.com/api"
CORE_API = "https://api.curseforge.com/v1"


@dataclass(frozen=True)
class File:
    minecraft: str
    loader: str
    java: int
    game_versions: tuple[str, ...]

    def jar(self, version):
        infix = "" if self.loader == "Fabric" else f"{self.loader.lower()}-"
        return f"hearth-and-comfort-{infix}{version}+{self.minecraft}.jar"


FILES = (
    File("26.4", "Fabric", 25, ("26.4", "26.4.1")),
    File("26.1.2", "Fabric", 25, ("26.1.2",)),
    File("1.21.1", "NeoForge", 21, ("1.21.1",)),
    File("1.20.1", "Forge", 17, ("1.20.1",)),
)

LEGACY = ["--no-configuration-cache"]
# 26.4.1 runs before 26.4, so the jar left in build/libs comes from the pinned 26.4 build.
TARGETS = {
    "26.4.1": ["-Pminecraft_version=26.4", "-Pruntime_version=26.4.1"],
    "26.4": ["-Pminecraft_version=26.4"],
    "26.1.2": ["-Pminecraft_version=26.1.2"],
    "neoforge-1.21.1": [
        *LEGACY,
        "-Pminecraft_version=1.21.1",
        "-Ploom.platform=neoforge",
    ],
    "forge-1.20.1": [*LEGACY, "-Pminecraft_version=1.20.1", "-Ploom.platform=forge"],
}


def fail(message):
    sys.exit(f"::error::{message}")


def get(url, header, variable):
    token = os.environ.get(variable)
    if not token:
        fail(f"{variable} is not set. Add the repository secret.")
    request = urllib.request.Request(
        url, headers={header: token, "Accept": "application/json"}
    )
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return json.load(response)
    except (urllib.error.URLError, ValueError) as error:
        fail(f"Could not read {url}: {error}")


def core(path):
    return get(f"{CORE_API}/{path}", "x-api-key", "CURSEFORGE_CORE_API_KEY")


def build(names):
    for name in names or TARGETS:
        if name not in TARGETS:
            fail(f"Unknown target {name}; expected one of {', '.join(TARGETS)}.")
        subprocess.run(
            ["./gradlew", *TARGETS[name], "build", "runGametest"], check=True
        )


def jars(version):
    return [Path("build/libs") / file.jar(version) for file in FILES]


def check_jars(version):
    for file, path in zip(FILES, jars(version)):
        if not path.is_file():
            fail(f"{path} was not built.")
        metadata = {
            "Fabric": "fabric.mod.json",
            "NeoForge": "META-INF/neoforge.mods.toml",
            "Forge": "META-INF/mods.toml",
        }[file.loader]
        with zipfile.ZipFile(path) as jar:
            if f'"{version}+{file.minecraft}"' not in jar.read(metadata).decode():
                fail(
                    f"{path} does not declare version {version}+{file.minecraft} in {metadata}."
                )


def check_unpublished(version):
    # CurseForge stores the "+" of an uploaded file name as "-".
    uploads = {file.jar(version).replace("+", "-") for file in FILES}
    listed, index = [], 0
    while True:
        page = core(f"mods/{PROJECT_ID}/files?index={index}&pageSize=50")
        files = page["data"]
        listed += [item["fileName"] for item in files]
        index += len(files)
        if not files or index >= page["pagination"]["totalCount"]:
            break
    if not listed:
        status = core(f"mods/{PROJECT_ID}").get("data", {}).get("status")
        if status not in (1, 4):
            fail(
                f"The Core API lists no files for CurseForge project {PROJECT_ID}, but the project has status "
                f"{status}, neither new (1) nor approved (4), and the API hides the files of an unapproved project."
            )
    held = sorted(name for name in listed if name.replace("+", "-") in uploads)
    if held:
        fail(
            f"CurseForge already lists {', '.join(held)}, so version {version} is not uploaded again."
        )


def game_version_ids():
    types = get(f"{UPLOAD_API}/game/version-types", "X-Api-Token", "CF_API_KEY")
    versions = get(f"{UPLOAD_API}/game/versions", "X-Api-Token", "CF_API_KEY")
    slugs = {item["id"]: item["slug"] for item in types}
    resolved = []
    for file in FILES:
        wanted = [
            *(("minecraft-", name) for name in file.game_versions),
            ("modloader", file.loader),
            ("java", f"Java {file.java}"),
            ("environment", "Client"),
            ("environment", "Server"),
        ]
        ids = []
        for slug, name in wanted:
            found = [
                item["id"]
                for item in versions
                if item["name"] == name
                and (
                    slugs.get(item["gameVersionTypeID"], "").startswith(slug)
                    if slug == "minecraft-"
                    else slugs.get(item["gameVersionTypeID"]) == slug
                )
            ]
            if len(found) != 1:
                fail(
                    f"Expected one CurseForge game version {name} for {file.jar('x')}; found {found}."
                )
            ids += found
        resolved.append(ids)
    return resolved


def check(version):
    check_jars(version)
    check_unpublished(version)
    return game_version_ids()


def upload(version):
    resolved = check(version)
    notes = Path("notes.md").read_text()
    for file, path, ids in zip(FILES, jars(version), resolved):
        metadata = {
            "changelog": notes,
            "changelogType": "markdown",
            "displayName": f"Hearth & Comfort {version} for {file.loader} {file.minecraft}",
            "gameVersions": ids,
            "releaseType": "release",
        }
        if file.loader == "Fabric":
            metadata["relations"] = {
                "projects": [{"slug": "fabric-api", "type": "requiredDependency"}]
            }
        subprocess.run(
            [
                "curl",
                "-fsS",
                "-H",
                f"X-Api-Token: {os.environ['CF_API_KEY']}",
                "--form-string",
                f"metadata={json.dumps(metadata)}",
                "-F",
                f"file=@{path}",
                f"{UPLOAD_API}/projects/{PROJECT_ID}/upload-file",
            ],
            check=True,
        )


def main():
    match sys.argv[1:]:
        case ["build", *names]:
            build(names)
        case ["jars", version]:
            print(*jars(version), sep="\n")
        case ["check", version]:
            check(version)
        case ["upload", version]:
            upload(version)
        case _:
            sys.exit(__doc__)


if __name__ == "__main__":
    main()
