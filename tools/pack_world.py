"""Usage: python tools/pack_world.py <save dir> <out zip> <min chunk x> <min chunk z> <max chunk x> <max chunk z>"""
import io
import os
import struct
import sys
import zipfile

SECTOR = 4096


def trim_region(data, region_x, region_z, bounds):
    min_x, min_z, max_x, max_z = bounds
    chunks = []
    for index in range(1024):
        location, = struct.unpack_from(">I", data, index * 4)
        if location == 0:
            continue
        chunk_x = region_x * 32 + index % 32
        chunk_z = region_z * 32 + index // 32
        if not (min_x <= chunk_x <= max_x and min_z <= chunk_z <= max_z):
            continue
        offset, count = location >> 8, location & 0xFF
        length, = struct.unpack_from(">I", data, offset * SECTOR)
        if length & 0x80000000 or length + 4 > count * SECTOR:
            raise ValueError(f"chunk {chunk_x},{chunk_z} is stored outside the region file, which this tool doesn't copy")
        timestamp, = struct.unpack_from(">I", data, SECTOR + index * 4)
        chunks.append((index, timestamp, data[offset * SECTOR:offset * SECTOR + length + 4]))
    if not chunks:
        return None, 0
    out = io.BytesIO()
    out.write(b"\0" * SECTOR * 2)
    locations = [0] * 1024
    timestamps = [0] * 1024
    sector = 2
    for index, timestamp, payload in chunks:
        sectors = (len(payload) + SECTOR - 1) // SECTOR
        out.write(payload + b"\0" * (sectors * SECTOR - len(payload)))
        locations[index] = (sector << 8) | sectors
        timestamps[index] = timestamp
        sector += sectors
    result = bytearray(out.getvalue())
    struct.pack_into(">1024I", result, 0, *locations)
    struct.pack_into(">1024I", result, SECTOR, *timestamps)
    return bytes(result), len(chunks)


SKIPPED_DIRS = {"entities", "poi", "playerdata", "stats", "advancements", "DIM-1", "DIM1", "datapacks"}
SKIPPED_FILES = {"session.lock", "level.dat_old", "icon.png"}


def main():
    if len(sys.argv) != 7:
        print(__doc__)
        sys.exit(1)
    save, target = sys.argv[1], sys.argv[2]
    bounds = tuple(int(v) for v in sys.argv[3:7])
    expected = (bounds[2] - bounds[0] + 1) * (bounds[3] - bounds[1] + 1)
    kept = 0
    with zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as zip_file:
        for root, dirs, files in os.walk(save):
            dirs[:] = sorted(d for d in dirs if d not in SKIPPED_DIRS)
            relative_root = os.path.relpath(root, save).replace(os.sep, "/")
            for name in sorted(files):
                if name in SKIPPED_FILES or name.endswith((".dat_old", ".dat_mcr")):
                    continue
                path = os.path.join(root, name)
                entry = name if relative_root == "." else relative_root + "/" + name
                parts = name.split(".")
                if os.path.basename(root) == "region" and len(parts) == 4 and parts[0] == "r" and parts[3] == "mca":
                    with open(path, "rb") as region_file:
                        data = region_file.read()
                    if len(data) < SECTOR * 2:
                        continue
                    trimmed, count = trim_region(data, int(parts[1]), int(parts[2]), bounds)
                    if trimmed is not None:
                        zip_file.writestr(entry, trimmed)
                        kept += count
                else:
                    zip_file.write(path, entry)
    print(f"Kept {kept} of {expected} chunks in the square; wrote {target} ({os.path.getsize(target) // 1024} KiB)")
    if kept != expected:
        print("Warning: some chunks in the square were never generated")


if __name__ == "__main__":
    main()
