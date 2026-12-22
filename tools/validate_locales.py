#!/usr/bin/env python3
"""
AgyL10n Locale Validator & Manifest Builder

Validates translated locale directories under `app/src/main/assets/locales/<lang>/`
against the English reference in `en/`:
  1. Valid UTF-8 JSON structure
  2. Exact string & plural key coverage (reports missing or extra keys)
  3. Exact printf format specifier preservation (%1$s, %1$d, %d, %s, %%, etc.)
  4. Non-empty translations and valid plural categories per locale

Usage:
  python tools/validate_locales.py            # validate all locales
  python tools/validate_locales.py zh-CN ja   # validate specific locales
"""

from __future__ import annotations

import collections
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOCALES_DIR = ROOT / "app" / "src" / "main" / "assets" / "locales"
EN_DIR = LOCALES_DIR / "en"

# Match Java/Android Formatter specifiers: %1$s, %2$d, %d, %s, %1$.1f, %%
FMT_RE = re.compile(r"%(?:(\d+)\$)?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z%]")

REQUIRED_PLURALS = {
    "zh-CN": {"other"},
    "zh-TW": {"other"},
    "ja": {"other"},
    "ko": {"other"},
    "es": {"one", "other"},
    "de": {"one", "other"},
    "fr": {"one", "other"},
    "ru": {"one", "few", "many", "other"},
}


def extract_placeholders(s: str) -> collections.Counter:
    specs = []
    for m in FMT_RE.finditer(s):
        tok = m.group(0)
        if tok == "%%":
            continue
        specs.append(tok)
    return collections.Counter(specs)


def load_locale(locale_dir: pathlib.Path) -> tuple[dict[str, str], dict[str, dict[str, str]], list[str]]:
    strings: dict[str, str] = {}
    plurals: dict[str, dict[str, str]] = {}
    errors: list[str] = []
    for f in sorted(EN_DIR.glob("*.json")):
        tf = locale_dir / f.name
        if not tf.exists():
            errors.append(f"Missing file: {f.name}")
            continue
        try:
            data = json.loads(tf.read_text(encoding="utf-8"))
        except Exception as e:
            errors.append(f"Invalid JSON in {f.name}: {e}")
            continue
        strings.update(data.get("strings", {}))
        plurals.update(data.get("plurals", {}))
    return strings, plurals, errors


def validate_one(lang: str, en_s: dict[str, str], en_p: dict[str, dict[str, str]]) -> tuple[bool, list[str], dict]:
    loc_dir = LOCALES_DIR / lang
    if not loc_dir.is_dir():
        return False, [f"Directory not found: {loc_dir}"], {}

    t_s, t_p, errors = load_locale(loc_dir)

    missing_s = sorted(set(en_s) - set(t_s))
    extra_s = sorted(set(t_s) - set(en_s))
    missing_p = sorted(set(en_p) - set(t_p))
    extra_p = sorted(set(t_p) - set(en_p))

    if missing_s:
        errors.append(f"Missing {len(missing_s)} string keys (e.g. {missing_s[:5]})")
    if extra_s:
        errors.append(f"Extra {len(extra_s)} string keys (e.g. {extra_s[:5]})")
    if missing_p:
        errors.append(f"Missing {len(missing_p)} plural keys: {missing_p}")
    if extra_p:
        errors.append(f"Extra {len(extra_p)} plural keys: {extra_p}")

    # Check empty & placeholder parity
    for k, en_val in en_s.items():
        if k not in t_s:
            continue
        tv = t_s[k]
        if not isinstance(tv, str) or not tv.strip():
            errors.append(f"Empty translation for string/{k}")
            continue
        if extract_placeholders(en_val) != extract_placeholders(tv):
            errors.append(
                f"Placeholder mismatch in string/{k}: EN={dict(extract_placeholders(en_val))} vs {lang}={dict(extract_placeholders(tv))} | val={tv!r}"
            )

    req_cats = REQUIRED_PLURALS.get(lang, {"other"})
    for k, en_pmap in en_p.items():
        if k not in t_p:
            continue
        tpmap = t_p[k]
        if not isinstance(tpmap, dict):
            errors.append(f"Plural {k} must be an object")
            continue
        missing_cats = req_cats - set(tpmap.keys())
        if missing_cats:
            errors.append(f"plurals/{k} missing required categories {sorted(missing_cats)}")
        en_other = en_pmap.get("other") or next(iter(en_pmap.values()))
        en_ph = extract_placeholders(en_other)
        for q, qv in tpmap.items():
            if not isinstance(qv, str) or not qv.strip():
                errors.append(f"Empty plural text for plurals/{k}[{q}]")
            elif extract_placeholders(qv) != en_ph:
                errors.append(
                    f"Placeholder mismatch in plurals/{k}[{q}]: EN={dict(en_ph)} vs {lang}={dict(extract_placeholders(qv))} | val={qv!r}"
                )

    stats = {
        "strings": len(t_s),
        "plurals": len(t_p),
        "total": len(t_s) + len(t_p),
        "expected": len(en_s) + len(en_p),
    }
    return len(errors) == 0, errors, stats


def main() -> None:
    en_s, en_p, en_err = load_locale(EN_DIR)
    if en_err:
        print("ERROR loading EN reference:", en_err)
        sys.exit(1)
    print(f"Reference EN: {len(en_s)} strings + {len(en_p)} plurals = {len(en_s) + len(en_p)} entries")

    targets = sys.argv[1:] if len(sys.argv) > 1 else sorted(
        d.name for d in LOCALES_DIR.iterdir() if d.is_dir() and d.name != "en"
    )
    if not targets:
        print("No target locales found yet.")
        return

    all_ok = True
    for lang in targets:
        ok, errs, stats = validate_one(lang, en_s, en_p)
        status = "PASS" if ok else "FAIL"
        print(f"[{status}] {lang}: {stats.get('total', 0)}/{stats.get('expected', 0)} entries")
        if not ok:
            all_ok = False
            for e in errs[:25]:
                print(f"    - {e}")
            if len(errs) > 25:
                print(f"    ... and {len(errs) - 25} more errors")

    sys.exit(0 if all_ok else 1)


if __name__ == "__main__":
    main()
