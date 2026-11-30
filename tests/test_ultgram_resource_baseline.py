import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location("ultgram_resource_baseline",
    Path(__file__).resolve().parents[1] / "scripts" / "measure-ultgram-local.py")
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)

class ResourceBaselineTest(unittest.TestCase):
    def test_memory_unknown_is_not_zero(self):
        self.assertEqual(m.parse_meminfo("unavailable"), {"pss_kib": None, "rss_kib": None, "swap_pss_kib": None})
        self.assertEqual(m.parse_meminfo("TOTAL PSS: 123 TOTAL RSS: 456 TOTAL SWAP PSS: 8"),
                         {"pss_kib": 123, "rss_kib": 456, "swap_pss_kib": 8})
    def test_cpu_only_exact_package_or_child(self):
        p = m.PACKAGE
        raw = f"  2.5% 123/{p}: 1% user\n  1.2% 124/{p}:worker: 1% user\n  90% 125/{p}.beta: 90% user\n"
        self.assertEqual(m.parse_cpuinfo(raw), 3.7)
        self.assertIsNone(m.parse_cpuinfo("unavailable"))
    def test_version_and_launch(self):
        self.assertEqual(m.parse_version("  versionCode=7183037 minSdk=23\n  versionName=16.0.0-beta03.4.21\n"),
                         {"version_name": "16.0.0-beta03.4.21", "version_code": 7183037})
        self.assertEqual(m.parse_launch("TotalTime: 341\nWaitTime: 400\n"),
                         {"thistime_ms": None, "totaltime_ms": 341, "waittime_ms": 400})
        self.assertIsNone(m.parse_version("error")["version_code"])

if __name__ == "__main__":
    unittest.main()
