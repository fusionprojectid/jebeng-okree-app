#!/usr/bin/env python3
"""Optimize menu-web photos to square 1:1 WebP (max 800x800) and update references."""

from __future__ import annotations

import os
from pathlib import Path
from PIL import Image, ImageOps

ROOT = Path(__file__).resolve().parents[2]
PHOTOS_DIR = ROOT / "menu-web" / "assets" / "photos"
APP_JS = ROOT / "menu-web" / "app.js"
MAX_SIZE = 800
WEBP_QUALITY = 82
SOURCE_EXTS = {".jpg", ".jpeg", ".png"}


def center_crop_square(img: Image.Image) -> Image.Image:
    width, height = img.size
    side = min(width, height)
    left = (width - side) // 2
    top = (height - side) // 2
    return img.crop((left, top, left + side, top + side))


def main() -> None:
    if not PHOTOS_DIR.exists():
        print(f"Folder tidak ditemukan: {PHOTOS_DIR}")
        return

    candidates = sorted(
        p for p in PHOTOS_DIR.rglob("*")
        if p.is_file() and p.suffix.lower() in SOURCE_EXTS
    )

    if not candidates:
        print("Tidak ada file JPG/PNG baru untuk dikonversi ke WebP.")
        return

    replacements: list[tuple[str, str]] = []
    rows: list[str] = []
    total_before = 0
    total_after = 0

    for src in candidates:
        before_bytes = src.stat().st_size
        dst = src.with_suffix(".webp")

        with Image.open(src) as raw:
            img = ImageOps.exif_transpose(raw)
            if img.mode not in ("RGB", "RGBA"):
                img = img.convert("RGB")
            elif img.mode == "RGBA":
                # Keep alpha only if the image actually uses transparency
                alpha = img.getchannel("A")
                if alpha.getextrema()[0] == 255:
                    img = img.convert("RGB")

            img = center_crop_square(img)
            if img.width > MAX_SIZE:
                img = img.resize((MAX_SIZE, MAX_SIZE), Image.Resampling.LANCZOS)

            img.save(dst, "WEBP", quality=WEBP_QUALITY, method=6, optimize=True)

        if not dst.exists() or dst.stat().st_size == 0:
            raise RuntimeError(f"Gagal membuat WebP untuk {src.name}")

        after_bytes = dst.stat().st_size
        total_before += before_bytes
        total_after += after_bytes

        old_rel = src.relative_to(ROOT / "menu-web").as_posix()
        new_rel = dst.relative_to(ROOT / "menu-web").as_posix()
        replacements.append((old_rel, new_rel))

        saved_pct = (1 - after_bytes / before_bytes) * 100 if before_bytes else 0
        rows.append(
            f"| `{src.name}` → `{dst.name}` | {before_bytes / 1024:.1f} KB | "
            f"{after_bytes / 1024:.1f} KB | **{saved_pct:.1f}%** |"
        )
        print(f"OK: {src.name} -> {dst.name} ({before_bytes/1024:.1f} KB -> {after_bytes/1024:.1f} KB, -{saved_pct:.1f}%)")
        src.unlink()

    if APP_JS.exists() and replacements:
        js_text = APP_JS.read_text(encoding="utf-8")
        updated = js_text
        for old_rel, new_rel in replacements:
            updated = updated.replace(old_rel, new_rel)
        if updated != js_text:
            APP_JS.write_text(updated, encoding="utf-8")
            print(f"Referensi di {APP_JS.name} diperbarui ({len(replacements)} path).")

    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path and rows:
        total_saved = (1 - total_after / total_before) * 100 if total_before else 0
        lines = [
            "### Optimasi Gambar `menu-web` → WebP (1:1, max 800×800)",
            "",
            "| File | Sebelum | Sesudah | Hemat |",
            "| --- | ---: | ---: | ---: |",
            *rows,
            f"| **Total ({len(rows)} file)** | **{total_before / 1024:.1f} KB** | "
            f"**{total_after / 1024:.1f} KB** | **{total_saved:.1f}%** |",
        ]
        with open(summary_path, "a", encoding="utf-8") as fh:
            fh.write("\n".join(lines) + "\n")


if __name__ == "__main__":
    main()
