"""Compare the private CurseForge package with the distributable build."""
import json
from pathlib import Path
from zipfile import ZipFile

from verify import ASSETS, functions, public_entries, require, unique, version


def check():
    name = "hardcore-creepers-" + version()
    private = Path("build/biomas-local", name + "-biomas-local.jar")
    public = Path("build/libs", name + ".jar")
    with ZipFile(public) as release, ZipFile(private) as lab:
        paths = lab.namelist()
        require(b"HC5-Testing-Tools: true" in lab.read("META-INF/MANIFEST.MF"), "Private build marker missing")
        require(not any(p.endswith("EventLabDayCheck.class") for p in paths), "Tests packaged in mod")
        require(len(paths) == len(set(paths)), "Duplicate entries in the local profile")
        # Exercise the release validator on both real builds, independently of their filenames.
        public_entries(release)
        try:
            public_entries(lab)
        except ValueError:
            pass
        else:
            raise ValueError("The release validator accepted the private build")
        for path in release.namelist():
            if path == "META-INF/MANIFEST.MF" or path.startswith("data/minecraft/tags/function/"):
                continue
            require(release.read(path) == lab.read(path), f"Different production resource {path}")
        for owner in ("AiLab", "EventLab", "EventLabDay", "EventLabSite", "EventLabMenu", "EventLabKit"):
            path = f"ar/hardcorecreepers/core/{owner}.class"
            require(path in paths and path not in release.namelist(), owner)
        client = "ar/hardcorecreepers/core/client/"
        require(client + "EventSettingsScreen.class" in release.namelist(), "Missing public event settings")
        require(b"key.hc5core.event_settings" in release.read(client + "ConfigMenu.class"), "Missing key binding")
        require(not any(p.endswith("/EventLabOptions.class") for p in paths), "Duplicate private settings screen")
        docs = {p: json.loads(lab.read(p), object_pairs_hook=unique) for p in paths if p.endswith(".json")}
        for tag, target in (("tick", "poll"), ("load", "setup")):
            values = docs[f"data/minecraft/tags/function/{tag}.json"]["values"]
            require(values == ["hc4:" + tag, "hc4:lab/" + target], f"Incorrect execution order for {tag}")
        for locale in ("en_us", "es_ar", "es_es", "es_mx", "es_cl", "es_ec", "es_uy", "es_ve"):
            for key in ("key.categories.hc5core", "key.hc5core.event_settings"):
                require(docs[ASSETS + f"lang/{locale}.json"].get(key), f"Missing {key} in {locale}")
            extra = f"assets/hc5lab/lang/{locale}.json"
            require(extra not in release.namelist(), extra)
            translations = docs[ASSETS + f"lang/{locale}.json"] | docs[extra]
            count = functions(lab, docs, translations, private=True)
        print(f"{private.name}: {count} functions, lab only in private build, production entries match")


if __name__ == "__main__":
    check()
