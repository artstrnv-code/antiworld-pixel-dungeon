"""Export the manually edited RGBA pixel matrices to game atlases."""
import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent

for form in ("material", "ghost"):
    matrix = json.loads((ROOT / f"{form}_matrix.json").read_text())
    palette = {int(k): tuple(bytes.fromhex(v)) for k, v in matrix["palette"].items()}
    image = Image.new("RGBA", (matrix["width"], matrix["height"]))
    image.putdata([palette[pixel] for row in matrix["pixels"] for pixel in row])
    image.save(ROOT / f"tainted_rogue_{form}.png")
