#!/usr/bin/env python3
"""Generate More Leather's mod menu icon: the mod's Block of Leather, a roll of
hide lying on its side with its spiral end turned to the left, and in front of
it a leather tunic and a handful of the mod's Leather Scraps, against a clear
sky.

The block is drawn the way a Minecraft inventory block is: an isometric cube,
its faces lit top, left and right, laid out at 1:1 from the mod's own
leather_block textures and then scaled up three times. The roll lies along its
length as the block does when placed sideways, so its end shows the spiral and
its top and side the grain. The tunic (vanilla's, in leather's undyed brown)
and the scraps are drawn at the same three icon pixels to a texel, each with a
one-pixel dark outline so the orange and brown hold apart from each other and
from the sky at 32px.

Pure stdlib PNG reader and writer (zlib + struct) so it runs without Pillow,
the same script generated art approach as the rest of the suite.
Deterministic: re-running produces identical bytes. Vanilla pixels are read
straight out of the vanilla Minecraft jar.

Usage: python3 generate_icon.py [path/to/minecraft.jar]
"""

import glob
import os
import struct
import sys
import zipfile
import zlib

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "src/main/resources/assets/more-leather-justfatlard/icon.png")

_JAR = None


def minecraft_version():
    """The version this mod targets, so the icon is cut from the same jar the
    mod is built against rather than whatever happens to be cached."""
    path = os.path.join(HERE, "gradle.properties")
    if not os.path.exists(path):
        return None
    for line in open(path):
        key, sep, value = line.partition("=")
        if sep and key.strip() == "minecraft_version":
            return value.strip()
    return None


def find_jar():
    """Loom caches the remapped Minecraft jars after a build; that is where the
    vanilla art comes from. Override with an argument or $MINECRAFT_JAR."""
    global _JAR
    if _JAR:
        return _JAR
    if len(sys.argv) > 1:
        _JAR = sys.argv[1]
        return _JAR
    if os.environ.get("MINECRAFT_JAR"):
        _JAR = os.environ["MINECRAFT_JAR"]
        return _JAR
    cache = os.path.expanduser("~/.gradle/caches/fabric-loom")
    names = ("minecraft-merged.jar", "minecraft-client.jar")
    found = []
    version = minecraft_version()
    if version:
        for name in names:
            found += glob.glob(os.path.join(cache, version, name))
    if not found:
        for name in names:
            found += glob.glob(os.path.join(cache, "*", name))
    if not found:
        sys.exit("no cached Minecraft jar found: build the mod once, "
                 "or pass a jar path as the first argument")
    _JAR = max(found, key=os.path.getmtime)
    return _JAR


def vanilla(name):
    """Read assets/minecraft/textures/<name> out of the vanilla jar."""
    with zipfile.ZipFile(find_jar()) as jar:
        return decode_png(jar.read("assets/minecraft/textures/" + name))


def decode_png(data):
    """Minimal PNG reader: no interlacing, every colour type and bit depth
    vanilla actually ships. Returns rows of RGBA tuples."""
    pos = 8
    idat = b""
    width = height = depth = ctype = None
    palette = trns = None
    while pos < len(data):
        (length,) = struct.unpack(">I", data[pos:pos + 4])
        tag = data[pos + 4:pos + 8]
        body = data[pos + 8:pos + 8 + length]
        pos += 12 + length
        if tag == b"IHDR":
            width, height, depth, ctype, _, _, interlace = struct.unpack(">IIBBBBB", body)
            assert interlace == 0, "interlaced PNG not supported"
        elif tag == b"PLTE":
            palette = body
        elif tag == b"tRNS":
            trns = body
        elif tag == b"IDAT":
            idat += body
        elif tag == b"IEND":
            break

    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ctype]
    stride = (width * channels * depth + 7) // 8
    step = max(1, (channels * depth) // 8)
    raw = zlib.decompress(idat)
    out = bytearray(stride * height)
    prev = bytearray(stride)
    p = 0
    for y in range(height):
        filt = raw[p]
        p += 1
        line = bytearray(raw[p:p + stride])
        p += stride
        if filt == 1:
            for i in range(step, stride):
                line[i] = (line[i] + line[i - step]) & 0xFF
        elif filt == 2:
            for i in range(stride):
                line[i] = (line[i] + prev[i]) & 0xFF
        elif filt == 3:
            for i in range(stride):
                a = line[i - step] if i >= step else 0
                line[i] = (line[i] + ((a + prev[i]) >> 1)) & 0xFF
        elif filt == 4:
            for i in range(stride):
                a = line[i - step] if i >= step else 0
                b = prev[i]
                c = prev[i - step] if i >= step else 0
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pr) & 0xFF
        out[y * stride:(y + 1) * stride] = line
        prev = line

    pixels = []
    if depth < 8:
        per = 8 // depth
        mask = (1 << depth) - 1
        for y in range(height):
            base = y * stride
            row = []
            for x in range(width):
                i = x * channels
                value = (out[base + i // per] >> (8 - depth * (i % per + 1))) & mask
                if ctype == 3:
                    r, g, b = palette[value * 3:value * 3 + 3]
                    a = trns[value] if trns and value < len(trns) else 255
                    row.append((r, g, b, a))
                else:
                    v = value * 255 // mask
                    row.append((v, v, v, 255))
            pixels.append(row)
        return pixels

    for y in range(height):
        base = y * stride
        row = []
        for x in range(width):
            i = base + x * channels
            if ctype == 6:
                row.append(tuple(out[i:i + 4]))
            elif ctype == 2:
                row.append((out[i], out[i + 1], out[i + 2], 255))
            elif ctype == 4:
                row.append((out[i], out[i], out[i], out[i + 1]))
            elif ctype == 0:
                # a greyscale texture's tRNS names the one grey that is clear
                clear = trns and out[i] == struct.unpack(">H", trns[:2])[0]
                row.append((out[i], out[i], out[i], 0 if clear else 255))
            else:
                r, g, b = palette[out[i] * 3:out[i] * 3 + 3]
                a = trns[out[i]] if trns and out[i] < len(trns) else 255
                row.append((r, g, b, a))
        pixels.append(row)
    return pixels


def write_png(path, pixels):
    """pixels: rows of RGBA tuples."""
    height = len(pixels)
    width = len(pixels[0])
    raw = b"".join(b"\x00" + b"".join(bytes(px) for px in row) for row in pixels)

    def chunk(tag, body):
        c = tag + body
        return struct.pack(">I", len(body)) + c + struct.pack(">I", zlib.crc32(c))

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr)
           + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)
    print("wrote %s (%dx%d)" % (path, width, height))


def mod_texture(name):
    with open(os.path.join(HERE, "src/main/resources/assets/more-leather-justfatlard/textures", name), "rb") as f:
        return decode_png(f.read())


def shade(px, factor):
    return (min(255, int(px[0] * factor)), min(255, int(px[1] * factor)),
            min(255, int(px[2] * factor)), px[3])


def tint(px, colour):
    return (px[0] * colour[0] // 255, px[1] * colour[1] // 255,
            px[2] * colour[2] // 255, px[3])


SIZE = 128
SCALE = 3
SKY = (0x8E, 0xB4, 0xEC, 0xFF)
EDGE = (0x12, 0x0C, 0x0A, 0xFF)
CLEAR = (0, 0, 0, 0)
LEATHER = (0xA0, 0x65, 0x40)  # undyed leather armor
TOP, LEFT, RIGHT = 1.0, 0.82, 0.6


def turned(tex):
    """A texture turned a quarter anticlockwise, so the grain of the roll's
    side runs along its length on the right face."""
    n = len(tex)
    return [[tex[x][n - 1 - y] for x in range(n)] for y in range(n)]


def cube(top, left, right):
    """A 16-texel block in the isometric view of an inventory block, 32x33
    icon pixels at 1:1, faces lit as the game lights them."""
    out = [[CLEAR] * 32 for _ in range(33)]
    for sy in range(33):
        for sx in range(32):
            X, Y = sx - 16 + 0.5, sy + 0.5
            x, z = (2 * Y + X) / 2, (2 * Y - X) / 2
            if 0 <= x < 16 and 0 <= z < 16:
                out[sy][sx] = shade(top[int(z)][int(x)], TOP)
                continue
            z = 16 - X
            y = (16 + z) / 2 - (Y - 16)
            if 0 <= z < 16 and 0 <= y < 16:
                out[sy][sx] = shade(right[int(16 - y)][int(16 - z)], RIGHT)
                continue
            x = X + 16
            y = (x + 16) / 2 - (Y - 16)
            if 0 <= x < 16 and 0 <= y < 16:
                out[sy][sx] = shade(left[int(16 - y)][int(x)], LEFT)
    return out


def outlined(sprite):
    """The sprite one pixel bigger all round, its silhouette ringed in EDGE."""
    h, w = len(sprite), len(sprite[0])
    out = [[CLEAR] * (w + 2) for _ in range(h + 2)]
    for y in range(h + 2):
        for x in range(w + 2):
            sy, sx = y - 1, x - 1
            if 0 <= sy < h and 0 <= sx < w and sprite[sy][sx][3]:
                out[y][x] = sprite[sy][sx]
            elif any(0 <= sy + dy < h and 0 <= sx + dx < w and sprite[sy + dy][sx + dx][3]
                     for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1))):
                out[y][x] = EDGE
    return out


def stamp(icon, sprite, left, top):
    """Lay sprite on icon at SCALE, nearest-neighbour."""
    for y, row in enumerate(sprite):
        for x, px in enumerate(row):
            if not px[3]:
                continue
            for dy in range(SCALE):
                for dx in range(SCALE):
                    ix, iy = left + x * SCALE + dx, top + y * SCALE + dy
                    if 0 <= ix < SIZE and 0 <= iy < SIZE:
                        icon[iy][ix] = px


def tunic():
    """Vanilla's leather tunic in undyed leather, its overlay laid on top."""
    base = vanilla("item/leather_chestplate.png")
    overlay = vanilla("item/leather_chestplate_overlay.png")
    return [[o if o[3] else tint(b, LEATHER) for b, o in zip(brow, orow)]
            for brow, orow in zip(base, overlay)]


def build_icon():
    side = mod_texture("block/leather_block.png")
    end = mod_texture("block/leather_block_top.png")
    icon = [[SKY] * SIZE for _ in range(SIZE)]
    stamp(icon, outlined(cube(side, end, turned(side))), 21, -3)
    stamp(icon, outlined(tunic()), -3, 76)
    stamp(icon, outlined(mod_texture("item/leather_scraps.png")), 80, 79)
    return icon


if __name__ == "__main__":
    write_png(OUT, build_icon())
