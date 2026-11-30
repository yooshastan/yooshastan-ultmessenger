"""Local, redacted resource baseline; no root, URLs, logcat or app data."""
import argparse
import json
import re
import subprocess

PACKAGE = "com.yooshastan.ultmessenger.foss"

def parse_meminfo(raw):
    def metric(name):
        match = re.search(r"\b" + name + r":\s*(\d+)", raw)
        return int(match.group(1)) if match else None
    return {"pss_kib": metric("TOTAL PSS"), "rss_kib": metric("TOTAL RSS"),
            "swap_pss_kib": metric("TOTAL SWAP PSS")}

def parse_cpuinfo(raw):
    values = []
    for line in raw.splitlines():
        match = re.match(r"\s*([0-9]+(?:\.[0-9]+)?)%\s+\d+/([^:\s]+(?::[^:\s]+)?):\s", line)
        if match and (match.group(2) == PACKAGE or match.group(2).startswith(PACKAGE + ":")):
            values.append(float(match.group(1)))
    return round(sum(values), 2) if values else None

def parse_version(raw):
    name = re.search(r"(?m)^\s*versionName=([A-Za-z0-9._-]+)\s*$", raw)
    code = re.search(r"(?m)^\s*versionCode=(\d+)\b", raw)
    return {"version_name": name.group(1) if name else None,
            "version_code": int(code.group(1)) if code else None}

def parse_launch(raw):
    values = {}
    for key in ("ThisTime", "TotalTime", "WaitTime"):
        match = re.search(r"(?m)^" + key + r":\s*(\d+)\s*$", raw)
        values[key.lower() + "_ms"] = int(match.group(1)) if match else None
    return values

def adb(*args):
    try:
        result = subprocess.run(["adb", "shell", *args], capture_output=True, text=True,
                                timeout=25, check=False)
        return result.stdout if result.returncode == 0 else ""
    except (OSError, subprocess.TimeoutExpired):
        return ""

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--launch", action="store_true",
                        help="Explicitly open Ultgram and measure Android's reported launch timing; does not force-stop.")
    args = parser.parse_args()
    version = parse_version(adb("dumpsys", "package", PACKAGE))
    if version["version_code"] is None:
        parser.exit(1, "Cannot verify installed production package; select a connected device via ANDROID_SERIAL.\n")
    report = {"schema": "ultgram-resource-baseline-v1", **version,
              "memory": parse_meminfo(adb("dumpsys", "meminfo", PACKAGE)),
              "app_cpu_percent_sample": parse_cpuinfo(adb("dumpsys", "cpuinfo")),
              "coverage": "package process sample only; subprocess attribution not established"}
    if args.launch:
        report["launch"] = parse_launch(adb("am", "start", "-W", "-a",
             "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-p", PACKAGE))
    print(json.dumps(report, indent=2, sort_keys=True))

if __name__ == "__main__":
    main()
