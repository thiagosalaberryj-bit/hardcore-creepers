"""Failure paths for the same package and release checks used by CI."""
import json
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
