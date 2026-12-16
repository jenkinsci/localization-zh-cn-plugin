#!/usr/bin/env python3
"""Compare zh_CN translations with a Jenkins core checkout and report gaps."""
import argparse
import os
import re

VIEW_KEY = re.compile(r"\$\{%([^}(]+)")
GROOVY_KEY = re.compile(r"""\b_\(\s*["']([^"']+)["']""")


def unescape_key(key):
    return re.sub(r"\\(.)", r"\1", key)


def read_properties(path):
    keys = set()
    with open(path, encoding="utf-8", errors="replace") as f:
        text = re.sub(r"\\\r?\n\s*", "", f.read())
    for line in text.splitlines():
        line = line.strip()
        if not line or line[0] in "#!":
            continue
        m = re.match(r"((?:\\.|[^=:\s])+)", line)
        if m:
            keys.add(unescape_key(m.group(1)))
    return keys


def view_keys(path):
    with open(path, encoding="utf-8", errors="replace") as f:
        text = f.read()
    pattern = GROOVY_KEY if path.endswith(".groovy") else VIEW_KEY
    return {k.strip() for k in pattern.findall(text)}


def source_keys(core, base):
    """Keys used by the English source for a translation base path, or None if it is gone."""
    keys, found = set(), False
    for ext in (".properties", ".jelly", ".groovy"):
        path = os.path.join(core, base + ext)
        if os.path.exists(path):
            found = True
            keys |= read_properties(path) if ext == ".properties" else view_keys(path)
    return keys if found else None


def analyze(core, zh):
    result = {"missing": {}, "stale": {}, "orphan": [], "untranslated": []}
    for root, _, files in os.walk(zh):
        for name in files:
            if not name.endswith("_zh_CN.properties"):
                continue
            rel = os.path.relpath(os.path.join(root, name), zh)
            base = rel[: -len("_zh_CN.properties")]
            src = source_keys(core, base)
            if src is None:
                result["orphan"].append(rel)
                continue
            have = read_properties(os.path.join(root, name))
            if src - have:
                result["missing"][rel] = sorted(src - have)
            if have - src:
                result["stale"][rel] = sorted(have - src)
    for root, _, files in os.walk(core):
        for name in files:
            if name.endswith(".jelly") or name.endswith(".groovy") or name == "Messages.properties":
                path = os.path.join(root, name)
                base = os.path.relpath(path, core).rsplit(".", 1)[0]
                if "win32errors" in base or os.path.exists(os.path.join(zh, base + "_zh_CN.properties")):
                    continue
                keys = source_keys(core, base)
                if keys:
                    result["untranslated"].append((base, len(keys)))
    return result


def report(result, version):
    missing = sum(len(v) for v in result["missing"].values())
    stale = sum(len(v) for v in result["stale"].values())
    untranslated = sum(n for _, n in result["untranslated"])
    out = [f"## Translation coverage against Jenkins {version}", ""]
    out.append("| | Count |")
    out.append("|---|---|")
    out.append(f"| Missing keys in translated files | {missing} |")
    out.append(f"| Files with no translation ({len(result['untranslated'])} files) | {untranslated} keys |")
    out.append(f"| Stale keys (English text changed or removed) | {stale} |")
    out.append(f"| Translation files whose source is gone | {len(result['orphan'])} |")
    sections = [
        ("Missing keys", result["missing"]),
        ("Stale keys", result["stale"]),
    ]
    for title, data in sections:
        out += ["", f"<details><summary>{title}</summary>", ""]
        for rel in sorted(data):
            out.append(f"- `{rel}`: " + ", ".join(f"`{k}`" for k in data[rel]))
        out += ["", "</details>"]
    out += ["", "<details><summary>Files with no translation</summary>", ""]
    out += [f"- `{base}` ({n})" for base, n in sorted(result["untranslated"])]
    out += ["", "</details>", "", "<details><summary>Translation files whose source is gone</summary>", ""]
    out += [f"- `{rel}`" for rel in sorted(result["orphan"])]
    out += ["", "</details>"]
    return "\n".join(out) + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("core", help="core/src/main/resources of a Jenkins checkout")
    parser.add_argument("zh", help="core/src/main/resources of this repository")
    parser.add_argument("--version", default="core")
    args = parser.parse_args()
    print(report(analyze(args.core, args.zh), args.version), end="")


if __name__ == "__main__":
    main()
