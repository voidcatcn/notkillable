#!/usr/bin/env python3
from __future__ import annotations

import argparse
import io
import json
import zipfile
from pathlib import Path

from PIL import Image

ICON_SIZE = 256


def read_zip_image(archive: zipfile.ZipFile, name: str) -> Image.Image:
    with archive.open(name) as stream:
        return Image.open(io.BytesIO(stream.read())).convert("RGBA")


def first_frame(texture: Image.Image, frame_height: int) -> Image.Image:
    return texture.crop((0, 0, texture.width, min(frame_height, texture.height)))


def render_mc_text(font_sheet: Image.Image, char_rows: list[str], text: str,
                   scale: int, color: tuple[int, int, int, int]) -> Image.Image:
    char_map: dict[str, tuple[int, int]] = {}
    for row, chars in enumerate(char_rows):
        for col, char in enumerate(chars):
            if char != "\u0000" and char not in char_map:
                char_map[char] = (col, row)

    glyphs: list[tuple[Image.Image, int]] = []
    total_width = 0
    for char in text:
        if char == " ":
            width = 3
            glyphs.append((Image.new("RGBA", (width, 8), (0, 0, 0, 0)), width))
            total_width += (width + 1) * scale
            continue

        coords = char_map.get(char)
        if coords is None:
            raise ValueError(f"character not present in Minecraft ascii font: {char!r}")
        col, row = coords
        glyph = font_sheet.crop((col * 8, row * 8, col * 8 + 8, row * 8 + 8))
        alpha = glyph.getchannel("A")
        bbox = alpha.getbbox()
        if bbox is None:
            width = 2
            glyphs.append((Image.new("RGBA", (width, 8), (0, 0, 0, 0)), width))
            total_width += (width + 1) * scale
            continue
        width = bbox[2]
        glyph = glyph.crop((0, 0, max(1, width), 8))
        glyphs.append((glyph, max(1, width)))
        total_width += (max(1, width) + 1) * scale

    total_width = max(1, total_width - scale)
    out = Image.new("RGBA", (total_width, 8 * scale), (0, 0, 0, 0))
    x = 0
    for glyph, width in glyphs:
        scaled = glyph.resize((width * scale, 8 * scale), Image.Resampling.NEAREST)
        colored = Image.new("RGBA", scaled.size, color)
        colored.putalpha(scaled.getchannel("A"))
        out.alpha_composite(colored, (x, 0))
        x += (width + 1) * scale
    return out


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--client-jar", required=True)
    parser.add_argument("--output", required=True)
    args = parser.parse_args()

    with zipfile.ZipFile(args.client_jar) as archive:
        command_front = first_frame(
            read_zip_image(archive, "assets/minecraft/textures/block/command_block_front.png"), 16
        )
        command_side = first_frame(
            read_zip_image(archive, "assets/minecraft/textures/block/command_block_side.png"), 16
        )
        barrier = read_zip_image(archive, "assets/minecraft/textures/item/barrier.png")
        font_sheet = read_zip_image(archive, "assets/minecraft/textures/font/ascii.png")
        font_data = json.loads(
            archive.read("assets/minecraft/font/include/default.json").decode("utf-8")
        )

    ascii_chars = None
    for provider in font_data["providers"]:
        if provider.get("type") == "bitmap" and provider.get("file") == "minecraft:font/ascii.png":
            ascii_chars = provider["chars"]
            break
    if ascii_chars is None:
        raise RuntimeError("Minecraft ascii font provider not found")

    icon = Image.new("RGBA", (ICON_SIZE, ICON_SIZE), (24, 20, 18, 255))

    # Vanilla command-block side texture as a tiled command-block surface.
    side = command_side.resize((64, 64), Image.Resampling.NEAREST)
    for y in range(0, ICON_SIZE, 64):
        for x in range(0, ICON_SIZE, 64):
            icon.alpha_composite(side, (x, y))

    # Vanilla command-block front, centered and enlarged with crisp pixels.
    front = command_front.resize((192, 192), Image.Resampling.NEAREST)
    icon.alpha_composite(front, (32, 32))

    # Small dark command-console strip keeps the command readable.
    overlay = Image.new("RGBA", (ICON_SIZE, ICON_SIZE), (0, 0, 0, 0))
    overlay.alpha_composite(Image.new("RGBA", (224, 58), (12, 12, 12, 205)), (16, 100))
    icon.alpha_composite(overlay)

    text = render_mc_text(font_sheet, ascii_chars, "/kill Steve", 3, (255, 255, 255, 255))
    shadow = render_mc_text(font_sheet, ascii_chars, "/kill Steve", 3, (25, 20, 20, 255))
    tx = (ICON_SIZE - text.width) // 2
    ty = 108
    icon.alpha_composite(shadow, (tx + 3, ty + 3))
    icon.alpha_composite(text, (tx, ty))

    # The vanilla barrier texture covers the command block: red frame plus slash.
    barrier_large = barrier.resize((232, 232), Image.Resampling.NEAREST)
    barrier_alpha = barrier_large.getchannel("A").point(lambda value: int(value * 0.82))
    barrier_large.putalpha(barrier_alpha)
    icon.alpha_composite(barrier_large, (12, 12))

    # Thin dark border so the icon reads cleanly in mod lists.
    border = Image.new("RGBA", (ICON_SIZE, ICON_SIZE), (0, 0, 0, 0))
    px = border.load()
    for i in range(ICON_SIZE):
        for thickness in range(4):
            px[i, thickness] = (18, 14, 12, 255)
            px[i, ICON_SIZE - 1 - thickness] = (18, 14, 12, 255)
            px[thickness, i] = (18, 14, 12, 255)
            px[ICON_SIZE - 1 - thickness, i] = (18, 14, 12, 255)
    icon.alpha_composite(border)

    output = Path(args.output)
    output.parent.mkdir(parents=True, exist_ok=True)
    icon.save(output, "PNG", optimize=True)
    print(output)


if __name__ == "__main__":
    main()

