from pathlib import Path

from PIL import Image, ImageDraw


ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "branding" / "bodyflow-icon-master.png"
RES = ROOT / "app" / "src" / "main" / "res"

DENSITIES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}


def square(image: Image.Image) -> Image.Image:
    edge = min(image.size)
    left = (image.width - edge) // 2
    top = (image.height - edge) // 2
    return image.crop((left, top, left + edge, top + edge)).convert("RGBA")


def round_icon(image: Image.Image, size: int) -> Image.Image:
    resized = image.resize((size, size), Image.Resampling.LANCZOS)
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
    resized.putalpha(mask)
    return resized


def monochrome_icon(image: Image.Image, size: int) -> Image.Image:
    resized = image.resize((size, size), Image.Resampling.LANCZOS).convert("RGB")
    pixels = []
    for red, green, blue in resized.get_flattened_data():
        luminance = (299 * red + 587 * green + 114 * blue) // 1000
        alpha = max(0, min(255, (luminance - 88) * 5))
        pixels.append((255, 255, 255, alpha))
    output = Image.new("RGBA", resized.size)
    output.putdata(pixels)
    return output


def main() -> None:
    master = square(Image.open(SOURCE))
    master.resize((512, 512), Image.Resampling.LANCZOS).convert("RGB").save(
        ROOT / "branding" / "bodyflow-play-icon-512.png",
        optimize=True,
    )

    for density, legacy_size in DENSITIES.items():
        destination = RES / f"mipmap-{density}"
        destination.mkdir(parents=True, exist_ok=True)
        foreground_size = round(legacy_size * 2.25)

        master.resize((legacy_size, legacy_size), Image.Resampling.LANCZOS).convert("RGB").save(
            destination / "ic_launcher.png",
            optimize=True,
        )
        round_icon(master, legacy_size).save(destination / "ic_launcher_round.png", optimize=True)
        master.resize((foreground_size, foreground_size), Image.Resampling.LANCZOS).save(
            destination / "ic_launcher_foreground.png",
            optimize=True,
        )
        monochrome_icon(master, foreground_size).save(
            destination / "ic_launcher_monochrome.png",
            optimize=True,
        )


if __name__ == "__main__":
    main()
