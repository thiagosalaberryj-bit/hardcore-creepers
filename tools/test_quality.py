"""Failure paths for the same package and release checks used by CI."""
import json
from io import BytesIO
from pathlib import Path
import unittest
from unittest.mock import patch
from zipfile import ZipFile

import release
import verify


class QualityChecks(unittest.TestCase):
    def test_duplicate_or_nonfinite_json_fails(self):
        for bad in ('{"a":1,"a":1}', '{"a":NaN}', '{"a":Infinity}', '{"a":1,}'):
            with self.subTest(bad=bad), self.assertRaises(ValueError):
                json.loads(bad, object_pairs_hook=verify.unique, parse_constant=verify.invalid_number)

    def test_reject_duplicate_or_older_release(self):
        for candidate in ("1.9.0", "1.10.0", "1.10.1"):
            with self.subTest(candidate=candidate), self.assertRaises(ValueError):
                release.check_unused(candidate, ["v1.10.0", "1.10.1"])
        release.check_unused("1.10.2", ["v1.9.9", "1.10.1"])

    def test_require_both_languages_and_rewrite_links(self):
        text = "## 1.0.0 — Prueba\n\n2026-01-01\n\n[Guía](docs/TESTING.md)\n\n"
        english = "<details>\n<summary>English · Test</summary>\n\nTest notes.\n</details>"
        with patch.object(Path, "read_text", return_value=text):
            with self.assertRaises(ValueError):
                release.notes("1.0.0", "test.jar")
        with patch.object(Path, "read_text", return_value=text + english):
            _, body = release.notes("1.0.0", "test.jar")
            self.assertIn("/blob/v1.0.0/docs/TESTING.md", body)
            self.assertIn("Test notes.", body)

    def test_markdown_release_notes(self):
        common = ("# Hardcore Creepers 3.1.0\n## Sandstorm\n\n**Minecraft Java 1.21.1**\n\n"
                  "## English\n\n### Example\n\n- Take cover.\n\n---\n\n"
                  "## Español\n\n### Ejemplo\n\n- Buscá cobertura.\n")
        entry = ("## 3.1.0 — Tormenta de arena\n\n2027-01-02 · [#7](https://example.org)\n\n"
                 "### Sandstorm\n\n**Minecraft Java 1.21.1**\n\n"
                 "### English\n\n#### Example\n\n- Take cover.\n\n---\n\n"
                 "### Español\n\n#### Ejemplo\n\n- Buscá cobertura.\n\n## 3.0.3 — Anterior\n")
        with patch.object(Path, "read_text", return_value=entry):
            title, github = release.notes("3.1.0", "test.jar")
            cf_title, curseforge = release.notes("3.1.0", "test.jar", curseforge=True)
        self.assertEqual(title, "Hardcore Creepers 3.1.0 — Tormenta de arena")
        self.assertEqual(cf_title, "Hardcore Creepers 3.1.0 — Sandstorm")
        self.assertEqual(curseforge, common)
        self.assertTrue(github.startswith(common + "\n---\n\n2027-01-02"))
        self.assertIn("test.jar · SHA256SUMS.txt", github)
        for broken in (entry.replace("### Español", ""), entry.replace("---", "")):
            with patch.object(Path, "read_text", return_value=broken), self.assertRaises(ValueError):
                release.notes("3.1.0", "test.jar")

    def test_legacy_notes_with_subheadings_and_extra_details(self):
        text = ("## 2.0.0 — Prueba\n\n2026-01-01\n\n### Cambios\n\nResumen.\n\n"
                "<details>\n<summary>English · Test</summary>\n\nNotes.\n</details>\n\n"
                "<details>\n<summary>Notas detalladas</summary>\n\nAnexo.\n</details>")
        with patch.object(Path, "read_text", return_value=text):
            _, body = release.notes("2.0.0", "test.jar")
        self.assertIn("### Cambios", body)
        self.assertIn("Notes.", body)
        self.assertNotIn("Anexo.", body)

    def test_reject_development_entries_even_if_renamed(self):
        for entry, content in (
            ("META-INF/MANIFEST.MF", b"HC5-Testing-Tools: true"),
            ("ar/hardcorecreepers/core/EventLabMenu.class", b""),
            ("ar/hardcorecreepers/core/Core.class", b"hc5_ia"),
            ("ar/hardcorecreepers/core/Core$Extra.class", b"hc5_event_lab_gear"),
            ("data/hc5/function/lab/menu.mcfunction", b""),
            ("data/minecraft/tags/function/tick.json", b'{"values":["hc4:lab/poll"]}'),
            ("assets/hc5lab/lang/en_us.json", b"{}"),
            ("tools/monitor.html", b""),
            ("nested.jar", b""),
            ("extra/private-tool.dat", b""),
        ):
            with self.subTest(entry=entry), ZipFile(BytesIO(), "w") as jar:
                jar.writestr(entry, content)
                with self.assertRaises(ValueError):
                    verify.public_entries(jar)

    def test_invalid_references_in_real_datapack(self):
        path = Path("build/libs", f"hardcore-creepers-{verify.version()}.jar")
        with ZipFile(path) as jar:
            docs = {p: json.loads(jar.read(p)) for p in jar.namelist() if p.endswith(".json")}
            en = docs[verify.ASSETS + "lang/en_us.json"]
            read = jar.read

            def broken(name):
                data = read(name)
                if name == "data/hc4/function/tick.mcfunction":
                    return data + b"\nexecute as @a run function hc4:missing_function"
                return data

            with patch.object(jar, "read", side_effect=broken):
                with self.assertRaisesRegex(ValueError, "unknown function hc4:missing_function"):
                    verify.functions(jar, docs, en)
            with self.assertRaisesRegex(ValueError, "neoforge.mods.toml"):
                verify.metadata(jar, "invalid", docs)
            docs[verify.ASSETS + "lang/es_ar.json"]["unexpected"] = "x"
            with self.assertRaisesRegex(ValueError, "Translation keys"):
                verify.resources(jar, docs)
