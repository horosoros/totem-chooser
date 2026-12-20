#!/usr/bin/env python3
"""Turn PNG files into totem variants.

Usage:  python3 tools/add_totems.py path/to/folder_with_pngs [--clean]

For each PNG (name -> id: lowercase, spaces/dashes -> _) it:
  * keeps its resolution (16x16 pixel art or HD up to ~256px); non-square images get padded
  * writes textures/item/totem/<id>.png
  * writes models/item/<id>.json and items/<id>.json
  * rewrites assets/totemchooser/totems.txt
--clean removes all previously generated totems first.
"""
import json, re, sys
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
A = ROOT / "src/main/resources/assets/totemchooser"
TEX, MODELS, ITEMS = A / "textures/item/totem", A / "models/item", A / "items"
LIST = A / "totems.txt"


def slug(name: str) -> str:
    s = re.sub(r"[^a-z0-9_]+", "_", name.lower()).strip("_")
    return s or "totem"


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    if not args:
        sys.exit(__doc__)
    for d in (TEX, MODELS, ITEMS):
        d.mkdir(parents=True, exist_ok=True)

    existing = []
    if LIST.exists() and "--clean" not in sys.argv:
        existing = [l.strip() for l in LIST.read_text().splitlines() if l.strip() and not l.startswith("#")]  # "id size"
    if "--clean" in sys.argv:
        for d, pat in ((TEX, "*.png"), (MODELS, "*.json"), (ITEMS, "*.json")):
            for f in d.glob(pat):
                f.unlink()

    ids = list(existing)
    for png in sorted(Path(args[0]).glob("*.png")):
        tid = slug(png.stem)
        img = Image.open(png).convert("RGBA")
        if img.width != img.height:   # make square, keep size
            side = max(img.size)
            sq = Image.new("RGBA", (side, side), (0, 0, 0, 0))
            sq.paste(img, ((side - img.width) // 2, (side - img.height) // 2))
            img = sq
        img.save(TEX / f"{tid}.png")
        (MODELS / f"{tid}.json").write_text(json.dumps(
            {"parent": "minecraft:item/generated",
             "textures": {"layer0": f"totemchooser:item/totem/{tid}"}}, indent=2))
        (ITEMS / f"{tid}.json").write_text(json.dumps(
            {"model": {"type": "minecraft:model", "model": f"totemchooser:item/{tid}"}}, indent=2))
        ids = [l for l in ids if l.split()[0] != tid]
        ids.append(f"{tid} {img.width}")
        print("added", tid)

    LIST.write_text("# one totem id per line\n" + "\n".join(ids) + "\n")
    print(f"{len(ids)} totems total")


if __name__ == "__main__":
    main()
