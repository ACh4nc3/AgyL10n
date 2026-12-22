#!/usr/bin/env python3
"""
AgyL10n String Extractor & Domain Splitter

Extracts untranslated Antigravity Mobile string/plural resources from `base.apk`
using `aapt2 dump resources`, filters out non-translatable technical entries and
AndroidX/GMS strings already covered by language splits, and writes modular
domain JSON files under `app/src/main/assets/locales/en/`.

Usage:
  python tools/extract_strings.py --base base.apk --split split_config.zh.apk
  python tools/extract_strings.py --from-json path/to/source_en.json
"""

from __future__ import annotations

import argparse
import json
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
EN_DIR = ROOT / "app" / "src" / "main" / "assets" / "locales" / "en"

DOMAIN_RULES: list[tuple[str, tuple[str, ...]]] = [
    ("conversation", ("conversation_", "transcript_", "agent_", "agents_")),
    ("projects_home", ("projects_", "home_", "navigation_", "shortcut_", "tile_", "panes_", "subtitle_")),
    ("artifacts_markdown", ("artifacts_", "markdown_", "pdf_", "annotation_", "rendering_", "file_", "image_", "share_", "clipboard_")),
    ("composer_newrun_models", ("composer_", "newrun_", "models_", "pending_", "run_", "needs_", "finished_", "state_")),
    ("plugins_credentials_sandbox", ("plugins_", "credentials_", "sandbox_", "permission_", "external_", "form_")),
]

NON_TRANSLATABLE_PREFIXES = (
    "androidx_", "super_g_path_", "mtrl_", "m3_", "gm_", "gm3_", "material_",
    "fab_", "bottom_sheet_", "appbar_", "character_counter_", "clear_text_",
    "error_icon_", "exposed_dropdown_", "hide_bottom_view_", "icon_content_",
    "item_view_", "password_toggle_", "path_password_", "searchbar_",
    "searchview_", "side_sheet_", "common_google_", "fcm_", "gcm_",
    "google_", "firebase_", "project_id", "default_web_client_id",
    "survey_activity_", "survey_font", "survey_rightwards_", "survey_leftwards_",
    "exo_", "og_", "peoplekit_", "call_notification_", "status_bar_",
    "abc_", "v7_", "preference_", "copy_toast_msg", "fallback_menu_",
    "not_set", "expand_button_", "summary_collapsed_", "gnp_", "primes_",
)

NON_TRANSLATABLE_EXACT = {"app_name", "tile_label"}


def is_non_translatable(key: str, val: str) -> bool:
    if key in NON_TRANSLATABLE_EXACT:
        return True
    if key.startswith(NON_TRANSLATABLE_PREFIXES):
        return True
    if not val or not val.strip():
        return True
    stripped = re.sub(r"%\d+\$[sdfox]|%[sdfox]|\\n|\\t", "", val)
    if not re.search(r"[A-Za-z]", stripped):
        return True
    if re.match(r"^[a-z][a-z0-9_]*(\.[A-Za-z0-9_$]+){2,}$", val.strip()):
        return True
    if re.match(r"^[MmLlHhVvCcSsQqTtAaZz0-9.,\s-]+$", val.strip()) and len(val.strip()) > 20 and "," in val:
        return True
    return False


def parse_aapt2_base(text: str) -> tuple[dict[str, str], dict[str, dict[str, str]]]:
    lines = text.splitlines()
    strings: dict[str, str] = {}
    plurals: dict[str, dict[str, str]] = {}
    cur_type = None
    cur_name = None
    in_default_plural = False

    i = 0
    while i < len(lines):
        line = lines[i]
        m = re.match(r"^\s*resource (0x[0-9a-f]+) (string|plurals)/(\S+)", line)
        if m:
            cur_type, cur_name = m.group(2), m.group(3)
            in_default_plural = False
            i += 1
            continue

        if line.startswith("  type ") or line.startswith("Package "):
            cur_type = cur_name = None
            in_default_plural = False
            i += 1
            continue

        if cur_type == "string" and cur_name:
            m_val = re.match(r'^\s*\(\)\s+(?:\(styled string\)\s+)?"(.*)"$', line)
            if m_val:
                strings[cur_name] = m_val.group(1)
                cur_type = cur_name = None
            else:
                m_start = re.match(r'^\s*\(\)\s+(?:\(styled string\)\s+)?"(.*)$', line)
                if m_start:
                    buf = [m_start.group(1)]
                    i += 1
                    while i < len(lines):
                        l2 = lines[i]
                        if l2.endswith('"') and not l2.endswith('\\"'):
                            buf.append(l2[:-1])
                            break
                        buf.append(l2)
                        i += 1
                    strings[cur_name] = "\n".join(buf)
                    cur_type = cur_name = None
        elif cur_type == "plurals" and cur_name:
            if re.match(r"^\s*\(\)\s+\(plurals\)", line):
                in_default_plural = True
                plurals.setdefault(cur_name, {})
            elif re.match(r"^\s*\([^)]+\)\s+\(plurals\)", line):
                in_default_plural = False
            elif in_default_plural:
                m_p = re.match(r'^\s+(zero|one|two|few|many|other)="(.*)"$', line)
                if m_p:
                    plurals[cur_name][m_p.group(1)] = m_p.group(2)
        i += 1
    return strings, plurals


def parse_split_keys(text: str) -> tuple[set[str], set[str]]:
    s_keys, p_keys = set(), set()
    for line in text.splitlines():
        m = re.match(r"^\s*resource 0x[0-9a-f]+ (string|plurals)/(\S+)", line)
        if m:
            (s_keys if m.group(1) == "string" else p_keys).add(m.group(2))
    return s_keys, p_keys


def unescape_aapt2(val: str) -> str:
    """Convert aapt2 dump escaped sequences (\\n, \\t, \\\", \\') into actual runtime characters."""
    out = []
    i = 0
    n = len(val)
    while i < n:
        if val[i] == "\\" and i + 1 < n:
            nxt = val[i + 1]
            if nxt == "n":
                out.append("\n")
                i += 2
                continue
            if nxt == "t":
                out.append("\t")
                i += 2
                continue
            if nxt in ('"', "'", "\\"):
                out.append(nxt)
                i += 2
                continue
        out.append(val[i])
        i += 1
    return "".join(out)


def assign_domain(key: str) -> str:
    for domain, prefixes in DOMAIN_RULES:
        if key.startswith(prefixes):
            return domain
    return "settings_signin_remote"


def write_domains(strings: dict[str, str], plurals: dict[str, dict[str, str]], unescape: bool) -> None:
    EN_DIR.mkdir(parents=True, exist_ok=True)
    buckets: dict[str, dict[str, dict]] = {}
    for domain, _ in DOMAIN_RULES:
        buckets[domain] = {"strings": {}, "plurals": {}}
    buckets["settings_signin_remote"] = {"strings": {}, "plurals": {}}

    for k in sorted(strings):
        v = unescape_aapt2(strings[k]) if unescape else strings[k]
        buckets[assign_domain(k)]["strings"][k] = v

    for k in sorted(plurals):
        pmap = {q: (unescape_aapt2(v) if unescape else v) for q, v in plurals[k].items()}
        buckets[assign_domain(k)]["plurals"][k] = pmap

    total_s = total_p = 0
    for domain, data in buckets.items():
        path = EN_DIR / f"{domain}.json"
        path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        ns, np_ = len(data["strings"]), len(data["plurals"])
        total_s += ns
        total_p += np_
        print(f"  {domain}.json: {ns} strings, {np_} plurals")
    print(f"Total written to {EN_DIR}: {total_s} strings + {total_p} plurals = {total_s + total_p}")


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--aapt2", default="aapt2", help="Path to aapt2 binary")
    ap.add_argument("--base", help="Path to base.apk")
    ap.add_argument("--split", help="Path to a language split APK (e.g. split_config.zh.apk)")
    ap.add_argument("--from-json", help="Path to pre-extracted source_en.json")
    ap.add_argument("--no-unescape", action="store_true", help="Do not unescape aapt2 sequences")
    args = ap.parse_args()

    if args.from_json:
        data = json.loads(pathlib.Path(args.from_json).read_text(encoding="utf-8"))
        write_domains(data["strings"], data["plurals"], unescape=not args.no_unescape)
        return

    if not args.base:
        ap.error("Provide --base <base.apk> or --from-json <file>")

    base_out = subprocess.check_output([args.aapt2, "dump", "resources", args.base], text=True, encoding="utf-8", errors="replace")
    base_s, base_p = parse_aapt2_base(base_out)

    split_s, split_p = set(), set()
    if args.split:
        split_out = subprocess.check_output([args.aapt2, "dump", "resources", args.split], text=True, encoding="utf-8", errors="replace")
        split_s, split_p = parse_split_keys(split_out)

    trans_s = {k: v for k, v in base_s.items() if k not in split_s and not is_non_translatable(k, v)}
    trans_p = {k: v for k, v in base_p.items() if k not in split_p}
    write_domains(trans_s, trans_p, unescape=not args.no_unescape)


if __name__ == "__main__":
    main()
