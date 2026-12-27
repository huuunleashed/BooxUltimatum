"""Compare kit:ink's named display codes with local jadx output, without running any display calls."""

import argparse
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[2]
EPD = ROOT / "kit/ink/src/main/java/app/booxultimatum/kit/ink/epd/Epd.kt"
# Names shortened in the kit. Match by meaning so two swapped numbers aren't a false success.
ALIASES = {
    "SET_PEN_STATE": "SET_SCREEN_HANDWRITING_PEN_STATE",
    "IS_VALID_PEN_STATE": "IS_PEN_STATE_VALID",
    "SET_REGION_LIMIT": "SET_SCREEN_HANDWRITING_REGION_LIMIT",
    "SET_REGION_EXCLUDE": "SET_SCREEN_HANDWRITING_REGION_EXCLUDE",
    "SET_REGION_MODE": "SET_SCREEN_HANDWRITING_REGION_MODE",
    "SET_ERASER_RAW_DRAWING": "SET_ERASER_RAW_DRAWING_ENABLED",
    "SET_BRUSH_RAW_DRAWING": "SET_BRUSH_RAW_DRAWING_ENABLED",
    "SET_AUTO_SYNC": "SET_AUTO_SYNC_BUF_ENABLE",
    "REPAINT_EVERYTHING": "REPAINT_EVERY_THING",
    "REPAINT_EVERYTHING_MODE": "REPAINT_EVERY_THING_WITH_MODE",
    "WAIT_FOR_UPDATE": "WAIT_FOR_UPDATE_FINISHED",
    "GET_FAST_MODE_INDEX": "IS_IN_FAST_MODE",
    "DRAW_HANDWRITING_BITMAP": "DRAW_SCREEN_HANDWRITING_BITMAP",
    "MAP_TO_VIEW": "MAP_EPD_TO_VIEW",
    "MAP_TO_EPD": "MAP_VIEW_TO_EPD",
    "SET_REGION_PEN_CONFIG": "SET_SCREEN_HANDWRITING_REGION_CONFIG",
    "CLEAR_REGION_PEN_CONFIG": "CLEAR_SCREEN_HANDWRITING_REGION_CONFIG",
    "SET_PEN_SIDE_BUTTON": "SET_ENABLE_PEN_SIDE_BUTTON",
    "PEN_UP_NOTICE": "PEN_UP",
}


def kit_codes(source):
    block = re.search(r"\bobject Code\s*\{([^}]*)}", source)
    if not block:
        raise ValueError("Cannot find Epd.Code")
    entries = re.findall(r"^\s*const val (\w+)\s*=\s*(\w+)\s*(?://[^\n]*)?$", block[1], re.M)
    if not entries or len(entries) != block[1].count("const val "):
        raise ValueError("Cannot read all Epd.Code constants")
    return {name: int(value, 0) for name, value in entries}


def differences(codes, helper):
    found = dict(re.findall(r"^\s*public static (?:final )?int (\w+)\s*=\s*(\w+)\s*;", helper, re.M))
    for name, code in codes.items():
        field = ALIASES.get(name, name)
        value = found.get(field, "")
        if not re.fullmatch(r"(?:0x[\da-fA-F]+|\d+)", value) or int(value, 0) != code:
            yield f"{name} expects {code}, {field} is {value or 'missing or unresolved'}"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("helpers", type=Path, nargs="+", help="ViewUpdateHelper.java from jadx --no-replace-consts")
    args = parser.parse_args()
    codes = kit_codes(EPD.read_text(encoding="utf-8"))
    failed = False
    for path in args.helpers:
        errors = list(differences(codes, path.read_text(encoding="utf-8")))
        print(f"{path.name} matches {len(codes) - len(errors)} of {len(codes)} kit codes")
        for error in errors:
            print(f"  {error}")
        failed |= bool(errors)
    return int(failed)


if __name__ == "__main__":
    sys.exit(main())
