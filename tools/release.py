"""Build a local release kit. Does not create a tag or send a write request."""
import argparse
from datetime import date
import json
import os
from pathlib import Path
import re
import shutil
import subprocess

from verify import require, verify, version

REPO = "https://github.com/thiagosalaberryj-bit/hardcore-creepers"


def notes(number, jar_name, *, curseforge=False):
    log = Path("CHANGELOG.md").read_text("utf-8")
    heading = rf"^## {re.escape(number)} — (.+)$"
    titles = re.findall(heading, log, re.M)
    require(len(titles) == 1, f"Expected exactly one changelog section for {number}")
    section = re.split(r"^## ", re.split(heading, log, flags=re.M)[2], maxsplit=1, flags=re.M)[0].strip()
    published = date.fromisoformat(section.split()[0])
    title = f"Hardcore Creepers {number} — {titles[0]}"
    content = section.partition("\n")[2].strip()
    require(content, "Missing release notes")
    if "<details>" not in content:
        # The cumulative changelog nests each release one level below its own title.
        content = re.sub(r"^#(?=##)", "", content, flags=re.M)
        subtitle = content.splitlines()[0].removeprefix("## ")
        headings = re.findall(r"^## (.+)$", content, re.M)
        require(headings == [subtitle, "English", "Español"], "Expected English then Español")
        intro, _, translations = content.partition("\n## English\n")
        english, divider, spanish = translations.partition("\n\n---\n\n## Español\n")
        require(intro.partition("\n")[2].strip() and english.strip() and divider and spanish.strip(),
                "Missing requirements, language separator or translated notes")
        body = f"# Hardcore Creepers {number}\n{content}\n"
        if curseforge:
            title = f"Hardcore Creepers {number} — {subtitle}"
        else:
            body += (f"\n---\n\n{published} · [Changelog]({REPO}/blob/v{number}/CHANGELOG.md) · "
                     "[CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers)\n\n"
                     f"{jar_name} · SHA256SUMS.txt\n")
        return title, re.sub(r"\]\((docs/|wiki/|README)", rf"]({REPO}/blob/v{number}/\1", body)

    # Older releases keep the Spanish summary and collapsible English translation.
    spanish, english, *_ = content.split("<details>")
    spanish = spanish.strip()
    summary = re.fullmatch(r"\s*<summary>English · ([^<]+)</summary>\s*(.+?)\s*</details>", english.strip(), re.S)
    require(summary and spanish and summary[2].strip(), "Missing translated notes")
    body = (f"Minecraft 1.21.1 · NeoForge 21.1.265 · Java 21 · {published}\n\n"
            f"[Changelog]({REPO}/blob/v{number}/CHANGELOG.md) · "
            "[CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers)\n\n"
            f"## Español\n\n{spanish}\n\n"
            f"## English · {summary[1]}\n\n{summary[2].strip()}\n\n"
            f"{jar_name} · SHA256SUMS.txt\n\n"
            "Instalá la misma versión en ambos lados. Install the same version on client and server.\n")
    body = re.sub(r"\]\((docs/|wiki/|README)", rf"]({REPO}/blob/v{number}/\1", body)
    return title, body


def check_unused(number, existing):
    stable = [v.removeprefix("v") for v in existing if re.fullmatch(r"v?\d+\.\d+\.\d+", v)]
    require(number not in stable, f"Version {number} already exists")
    candidate = tuple(map(int, number.split(".")))
    require(all(candidate > tuple(map(int, prior.split("."))) for prior in stable),
            f"Version {number} must be newer than the latest stable version")


def write_json(folder, file, data):
    (folder / file).write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", "utf-8")


def prepare(number, preview=False, releases=None, check_only=False):
    require(number == version(), "Requested version does not match the build")
    tag = f"v{number}"
    if not preview:
        tags = subprocess.check_output(["git", "tag", "--list"], text=True).splitlines()
        check_unused(number, tags)
        require(releases is not None, "Supply the GitHub release list with --releases")
        check_unused(number, releases.read_text("utf-8").splitlines())
    jar = Path(f"build/libs/hardcore-creepers-{number}.jar")
    title, body = notes(number, jar.name)
    cf_title, cf_body = notes(number, jar.name, curseforge=True)
    if check_only:
        return
    verify(jar)
    commit = subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip()
    folder = Path("build", "preview" if preview else "candidate", tag)
    folder.mkdir(parents=True, exist_ok=preview)
    if preview:
        warning = "PREVIEW · SOLO ENSAYO · DO NOT PUBLISH\n\n"
        body = warning + body
        cf_body = warning + cf_body
    else:
        shutil.copyfile(jar, folder / jar.name)
        shutil.copyfile(jar.with_name("SHA256SUMS.txt"), folder / "SHA256SUMS.txt")
    (folder / "notes.md").write_text(body, "utf-8")
    write_json(folder, "github.json", dict(tag_name=tag, name=title, body=body, draft=True, target_commitish=commit))

    # Empty platform IDs intentionally produce templates, never guessed project IDs.
    project = os.getenv("MODRINTH_PROJECT_ID", "").strip()
    versions = os.getenv("CURSEFORGE_GAME_VERSIONS", "").strip()
    ids = [int(part) for part in versions.split(",")] if versions else []
    require(not ids or (len(set(ids)) >= 2 and min(ids) > 0), "Provide both Minecraft and loader IDs")
    write_json(folder, "modrinth.json" if project else "modrinth.template.json",
               dict(project_id=project or None, name=title, version_number=number, changelog=body,
                    game_versions=["1.21.1"], loaders=["neoforge"], version_type="release",
                    featured=False, dependencies=[], file_parts=["jar"], primary_file="jar"))
    write_json(folder, "curseforge.json" if ids else "curseforge.template.json",
               dict(gameVersions=ids, displayName=cf_title, releaseType="release",
                    changelogType="markdown", changelog=cf_body))
    print(f"Local files only: {folder}")


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("number")
    cli.add_argument("--preview", action="store_true", help="Notes only, including already released versions")
    cli.add_argument("--check-only", action="store_true", help="Validate version and notes before the build")
    cli.add_argument("--releases", type=Path, help="One GitHub release tag per line")
    args = cli.parse_args()
    try:
        prepare(args.number, args.preview, args.releases, args.check_only)
    except ValueError as error:
        cli.error(str(error))
