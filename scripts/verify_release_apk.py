#!/usr/bin/env python3
import struct
import sys
import zipfile
import xml.etree.ElementTree as ET

EXPECTED_APPLICATION = "echo.music.iad1tya.App"
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


def uleb128(data, offset):
    value = 0
    shift = 0
    while True:
        byte = data[offset]
        offset += 1
        value |= (byte & 0x7F) << shift
        if byte & 0x80 == 0:
            return value, offset
        shift += 7


def has_defined_class(dex, expected_descriptor):
    string_count, string_offset = struct.unpack_from("<II", dex, 56)
    type_count, type_offset = struct.unpack_from("<II", dex, 64)
    class_count, class_offset = struct.unpack_from("<II", dex, 96)

    strings = []
    for index in range(string_count):
        data_offset = struct.unpack_from("<I", dex, string_offset + index * 4)[0]
        _, data_offset = uleb128(dex, data_offset)
        end = dex.index(b"\0", data_offset)
        strings.append(dex[data_offset:end].decode("utf-8", errors="replace"))

    descriptors = [
        strings[struct.unpack_from("<I", dex, type_offset + index * 4)[0]]
        for index in range(type_count)
    ]
    return any(
        descriptors[struct.unpack_from("<I", dex, class_offset + index * 32)[0]]
        == expected_descriptor
        for index in range(class_count)
    )


def main(apk_path, manifest_path):
    manifest = ET.parse(manifest_path).getroot()
    application = manifest.find("application")
    if application is None:
        raise SystemExit("Merged APK manifest has no application element")
    app_class = application.get(ANDROID_NS + "name", "")
    if app_class != EXPECTED_APPLICATION:
        raise SystemExit(f"Unexpected manifest application class: {app_class!r}")
    if manifest.get("package") != "com.kairomusic.app":
        raise SystemExit(f"Unexpected application ID: {manifest.get('package')!r}")

    descriptor = "L" + EXPECTED_APPLICATION.replace(".", "/") + ";"
    with zipfile.ZipFile(apk_path) as apk:
        dex_files = sorted(
            name for name in apk.namelist()
            if name == "classes.dex" or
            (name.startswith("classes") and name.endswith(".dex"))
        )
        if not dex_files:
            raise SystemExit("APK contains no DEX files")
        if not any(has_defined_class(apk.read(name), descriptor) for name in dex_files):
            raise SystemExit(f"{EXPECTED_APPLICATION} is missing from compiled DEX")

    print(f"PASS: manifest and DEX contain {EXPECTED_APPLICATION} ({apk_path})")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit("Usage: verify_release_apk.py APK MANIFEST_XML")
    main(sys.argv[1], sys.argv[2])
