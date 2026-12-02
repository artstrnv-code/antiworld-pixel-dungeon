"""Rebuild PNG assets from the indexed RGBA matrices (requires Pillow)."""
from pathlib import Path
import json
from PIL import Image
base=Path(__file__).resolve().parent
root=base.parents[3]
for name, meta in json.loads((base / "frames.json").read_text(encoding="utf8")).items():
    data=json.loads((base / meta["matrix"]).read_text(encoding="utf8"))
    image=Image.new("RGBA", (data["width"], data["height"]))
    image.putdata([tuple(bytes.fromhex(data["palette"][str(i)])) for row in data["pixels"] for i in row])
    target=root / meta["file"]
    target.parent.mkdir(parents=True, exist_ok=True)
    image.save(target)
