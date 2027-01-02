"""Verify the assembled mod and its source contracts with Python 3.11+."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import tomllib
from zipfile import ZipFile

RES = Path("src/main/resources")
ASSETS = "assets/hc5core/"
MOD = "META-INF/neoforge.mods.toml"
VARIANTS = ("normal acechador emboscador demoledor cazador kamikaze fantasma "
            "corruptor tempestad flashbang singularidad").split()


def require(condition, message):
    if not condition:
        raise ValueError(message)


def unique(pairs):
    obj = {}
    for key, value in pairs:
        require(key not in obj, f"Duplicate JSON key {key!r}")
        obj[key] = value
    return obj


def invalid_number(token):
    raise ValueError(f"Invalid JSON number {token}")


def version():
    build = Path("build.gradle").read_text("utf-8")
    name = re.search(r"^version = '([^']+)'", build, re.M)[1]
    require(re.fullmatch(r"(?:0|[1-9]\d*)(?:\.(?:0|[1-9]\d*)){2}", name), f"Invalid version {name}")
    require("version = '21.1.265'" in build and "JavaLanguageVersion.of(21)" in build, "Toolchain mismatch")
    for file in ("README.md", "README.en.md"):
        text = Path(file).read_text("utf-8")
        require(f"## [{name} · " in text and "21.1.265" in text and "1.21.1" in text, file)
    return name


def metadata(jar, name, docs):
    meta = tomllib.loads(jar.read(MOD).decode())
    require(meta["license"] == "MIT" and meta["modLoader"] == "javafml", MOD)
    mod, = meta["mods"]
    require((mod["modId"], mod["version"]) == ("hc5core", name), MOD)
    require(jar.read(mod["logoFile"]) == Path("assets/hardcore-creepers-logo.png").read_bytes(), "Logo")
    require(jar.read("META-INF/LICENSE") == Path("LICENSE").read_bytes(), "MIT notice")
    deps = meta["dependencies"]["hc5core"]
    actual = {d["modId"]: (d["type"], d["versionRange"], d["side"]) for d in deps}
    require(len(deps) == 3 and actual == {
        "minecraft": ("required", "[1.21.1]", "BOTH"),
        "neoforge": ("required", "[21.1.265,21.2)", "BOTH"),
        "improvedmobs": ("optional", "[1.21.1-1.16.1-neoforge]", "BOTH")
    }, f"Dependencies {actual}")
    mixin, = meta["mixins"]
    config = docs[mixin["config"]]
    require(config["compatibilityLevel"] == "JAVA_21", "Mixin target")
    common, client = config["mixins"], config["client"]
    require("ImprovedMobsDamageMixin" in common and len(set(common + client)) == len(common + client),
            "Missing optional bridge or duplicate mixin")
    for item in common + client:
        path = config["package"].replace(".", "/") + "/" + item
        source = Path("src/main/java", path + ".java").read_text("utf-8")
        require(path + ".class" in jar.namelist(), path)
        if item in common:
            require("net.minecraft.client." not in source, f"Client import in common mixin {item}")
    for path in jar.namelist():
        if path.endswith(".class"):
            require(int.from_bytes(jar.read(path)[6:8], "big") == 65, f"Not Java 21 bytecode {path}")


def functions(jar, docs, languages, *, private=False):
    scripts = {}
    for path in jar.namelist():
        if path.endswith(".mcfunction"):
            match = re.fullmatch(r"data/([^/]+)/function/(.+)\.mcfunction", path)
            require(match, f"Invalid 1.21.1 function path {path}")
            scripts[f"{match[1]}:{match[2]}"] = jar.read(path).decode()
    for entry in ("load", "tick"):
        values = docs[f"data/minecraft/tags/function/{entry}.json"]["values"]
        require("hc4:" + entry in values and set(values) <= scripts.keys(), entry)
    for variant in VARIANTS:
        script = scripts[f"hc4:variant/{variant}"].splitlines()
        for command in ("tag @s add hc4_managed", f"tag @s add hc4_{variant}", "tag @s add hc5_ready",
                        f"function hc4:profile/apply with storage hc4:variant_profiles values.{variant}"):
            require(script.count(command) == 1, f"{variant} needs {command}")
    if private:
        for variant in VARIANTS:
            for operation in ("spawn", "blast"):
                require(f"hc5:lab/{operation}/{variant}" in scripts, f"Missing {operation} for {variant}")
        for name, script in scripts.items():
            require("hc5core_fits spawn" not in script, f"Obsolete lab command in {name}")
    else:
        require(not any(":lab/" in name for name in scripts), "Laboratory functions in public package")
        for name, script in scripts.items():
            require(":lab/" not in script and "hc5_ia" not in script, f"Lab dependency in {name}")
    for action in ("estado", "diagnostico", "inspeccionar", "activar", "desactivar", "auto",
                   "config/escalado_dano_on", "config/escalado_dano_off"):
        require("hc5:" + action in scripts, f"Missing administrative function {action}")
    for name, body in scripts.items():
        for number, line in enumerate(body.splitlines(), 1):
            if line.lstrip().startswith("#"):
                continue
            where = f"{name}:{number}"
            require(not line.lstrip().startswith("/"), f"{where} unexpected slash")
            for target in re.findall(r"(?:^|[\s$])function\s+([^\s]+)", line):
                for variant in VARIANTS if "$(variant)" in target else [""]:
                    ref = target.replace("$(variant)", variant)
                    require(ref in scripts, f"{where} unknown function {ref}")
            for key in re.findall(r'"translate"\s*:\s*"(hc5core\.[^"]+)"', line):
                require(key in languages, f"{where} missing {key}")
    return len(scripts)


def translations(docs):
    en = docs[ASSETS + "lang/en_us.json"]
    es = docs[ASSETS + "lang/es_ar.json"]
    require(en.keys() == es.keys(), f"Translation keys {en.keys() ^ es.keys()}")
    for key, value in en.items():
        require(value.strip() and es[key].strip(), key)
        for token in ("%s", "%%"):
            require(value.count(token) == es[key].count(token), f"Placeholder {token} in {key}")
    for source in Path("src/main/java").rglob("*.java"):
        for key in re.findall(r'translatable\(\s*"(hc5core\.[\w.]+)"\s*[,)]', source.read_text("utf-8")):
            require(key in en, f"{source} missing {key}")
    for region in "es mx cl ec uy ve".split():
        require(docs[f"{ASSETS}lang/es_{region}.json"] == es, region)
    return en


def resources(jar, docs):
    en = translations(docs)
    paths = set(jar.namelist())

    def resource(ref, folder, suffix):
        if ref.startswith("hc5core:"):
            path = ASSETS + folder + "/" + ref.split(":")[1] + suffix
            require(path in paths, f"Missing {path}")

    for event, sound in docs[ASSETS + "sounds.json"].items():
        subtitle = sound.get("subtitle", "")
        if subtitle.startswith("subtitles.hc5core."):
            require(subtitle in en, f"{event} subtitle {subtitle}")
        for item in sound["sounds"]:
            if isinstance(item, str) or item.get("type", "file") == "file":
                resource(item if isinstance(item, str) else item["name"], "sounds", ".ogg")
    for path, obj in docs.items():
        if path.startswith("data/"):
            for key in re.findall(r'"translate": "(hc5core\.[\w.]+)"', json.dumps(obj)):
                require(key in en, f"{path} missing {key}")
        if path.startswith("data/hc5core/advancement/") and obj.get("parent", "").startswith("hc5core:"):
            parent = obj["parent"].split(":")[1]
            require(f"data/hc5core/advancement/{parent}.json" in paths, f"{path} missing parent {parent}")
        if path.startswith(ASSETS + "blockstates/"):
            for state in obj["variants"].values():
                resource(state["model"], "models", ".json")
        if path.startswith(ASSETS + "models/"):
            resource(obj.get("parent", ""), "models", ".json")
            for texture in obj.get("textures", {}).values():
                resource(texture, "textures", ".png")
        if path.startswith(ASSETS + "particles/"):
            for texture in obj["textures"]:
                resource(texture, "textures/particle", ".png")
    return functions(jar, docs, en)


def public_entries(jar):
    """Check the archive itself, including a private build renamed to the public filename."""
    generated = {"META-INF/MANIFEST.MF", "META-INF/LICENSE", "hardcore-creepers-logo.png"}
    generated.update(f"{ASSETS}lang/es_{region}.json" for region in "es mx cl ec uy ve".split())
    allowed = generated | {p.relative_to(RES).as_posix() for p in RES.rglob("*") if p.is_file()}
    markers = (b"hc5lab", b"hc5_ia", b"hc4:lab/", b"hc5:lab/", b"hc5_events test",
               b"hc5_event_lab_gear", b"EventLab", b"AiLab", b"HC5-Testing-Tools")
    for entry in jar.namelist():
        if entry.endswith("/"):
            continue
        require("/function/lab/" not in entry and not entry.startswith("assets/hc5lab/")
                and not entry.endswith(("monitor.html", ".jar")), f"Development resource {entry}")
        if entry.endswith(".class"):
            owner = entry.removesuffix(".class").split("$")[0]
            require(Path("src/main/java", owner + ".java").is_file(), f"Non-production class {entry}")
        else:
            require(entry in allowed, f"Unexpected resource {entry}")
        if entry.endswith((".class", ".json", ".mcfunction", ".MF")):
            data = jar.read(entry)
            require(not any(marker in data for marker in markers), f"Development code in {entry}")


def verify(path):
    name = version()
    require(path.name == f"hardcore-creepers-{name}.jar", path)
    with ZipFile(path) as jar:
        require(jar.testzip() is None and len(set(jar.namelist())) == len(jar.namelist()), "Invalid ZIP")
        public_entries(jar)
        paths = set(jar.namelist())
        parents = {path.rpartition("/")[0] + "/" for path in paths if not path.endswith("/")}
        for directory in paths:
            if directory.endswith("/"):
                require(any(parent.startswith(directory) for parent in parents), f"Empty directory {directory}")
        for source in RES.rglob("*"):
            if source.is_file():
                entry = source.relative_to(RES).as_posix()
                require(re.fullmatch("[a-z0-9_./-]+", entry) or entry == MOD, entry)
                expected = source.read_bytes()
                if entry == MOD:
                    expected = expected.replace(b"${modVersion}", name.encode())
                elif source.suffix in {".fsh", ".vsh", ".glsl"}:
                    expected = expected.replace(b"\r\n", b"\n")
                require(jar.read(entry) == expected, f"Stale {entry}")
        for source in Path("src/main/java").rglob("*.java"):
            entry = source.relative_to("src/main/java").with_suffix(".class").as_posix()
            require(entry in paths, f"Class missing from JAR: {entry}")
        for entry in paths:
            if entry.endswith(".png"):
                data = jar.read(entry)
                require(data.startswith(b"\x89PNG\r\n\x1a\n") and data[-8:-4] == b"IEND", entry)
            if entry.endswith(".ogg"):
                require(jar.read(entry).startswith(b"OggS"), entry)
        docs = {}
        for entry in jar.namelist():
            if entry.endswith((".json", ".mcmeta")):
                try:
                    docs[entry] = json.loads(jar.read(entry).decode(), object_pairs_hook=unique,
                                             parse_constant=invalid_number)
                except ValueError as error:
                    raise ValueError(f"{entry}: {error}") from error
                require(isinstance(docs[entry], dict), entry)
        metadata(jar, name, docs)
        count = resources(jar, docs)
    print(f"{path}: {len(docs)} JSON/metadata, {count} functions OK")
    digest = hashlib.sha256(path.read_bytes()).hexdigest()
    path.with_name("SHA256SUMS.txt").write_text(f"{digest}  {path.name}\n", "ascii", newline="\n")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--libs", type=Path, default=Path("build/libs"))
    args = parser.parse_args()
    verify(args.libs / f"hardcore-creepers-{version()}.jar")
