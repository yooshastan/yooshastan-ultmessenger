import importlib.util
from pathlib import Path
import tempfile
import unittest

spec=importlib.util.spec_from_file_location("upgrade",Path(__file__).resolve().parents[1]/"scripts/configure-research-upgrade.py")
m=importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)

class ResearchUpgradeTest(unittest.TestCase):
    def test_only_debug_suffix_removed(self):
        with tempfile.TemporaryDirectory() as t:
            root=Path(t)
            (root/"TMessagesProj_App").mkdir()
            (root/"gradle.properties").write_text("APP_PACKAGE=com.yooshastan.ultmessenger.foss\n")
            p=root/"TMessagesProj_App/build.gradle"
            orig='    buildTypes {\n        debug {\n            debuggable true\n            applicationIdSuffix ".beta"\n        }\n        standalone {\n            applicationIdSuffix ".web"\n        }\n        release {\n            debuggable false\n        }\n    }\n'
            p.write_text(orig)
            m.configure(root)
            self.assertEqual(p.read_text(),orig.replace('            applicationIdSuffix ".beta"\n',""))
            with self.assertRaises(ValueError): m.configure(root)
            (root/"gradle.properties").write_text("APP_PACKAGE=wrong\n")
            p.write_text(orig)
            with self.assertRaises(ValueError): m.configure(root)
            self.assertEqual(p.read_text(),orig)
