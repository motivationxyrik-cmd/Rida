#!/usr/bin/env python3
"""Validate catch_the_star.sb3 against Scratch 3.0 integrity and CS50x Week 0 rules."""

from __future__ import annotations

import hashlib
import json
import sys
import zipfile
from pathlib import Path

SB3_PATH = Path(__file__).resolve().parent / "catch_the_star.sb3"
MAX_BYTES = 10 * 1024 * 1024  # 10 MB Scratch/CS50 limit

CONDITIONALS = {"control_if", "control_if_else"}
LOOPS = {"control_forever", "control_repeat", "control_repeat_until"}
SOUNDS = {"sound_play", "sound_playuntildone"}


def main() -> int:
    if not SB3_PATH.exists():
        print(f"FAIL: Missing {SB3_PATH}")
        return 1

    size = SB3_PATH.stat().st_size
    assert size <= MAX_BYTES, f"File exceeds 10 MB limit ({size} bytes)"

    with zipfile.ZipFile(SB3_PATH, "r") as zf:
        names = set(zf.namelist())
        assert "project.json" in names, "Missing project.json in .sb3 archive"
        project = json.loads(zf.read("project.json").decode("utf-8"))

        # Validate every asset reference and its MD5 digest
        for target in project["targets"]:
            for asset in target.get("costumes", []) + target.get("sounds", []):
                md5ext = asset["md5ext"]
                assert md5ext in names, f"Missing asset file: {md5ext}"
                actual_md5 = hashlib.md5(zf.read(md5ext)).hexdigest()
                assert actual_md5 == asset["assetId"], (
                    f"MD5 mismatch for {md5ext}: expected {asset['assetId']}, got {actual_md5}"
                )

    targets = project["targets"]
    sprites = [t for t in targets if not t.get("isStage", False)]
    non_cat_sprites = [t for t in sprites if t.get("name", "").lower() not in {"sprite1", "cat"}]

    all_blocks = []
    top_level_scripts = 0
    variables_count = 0
    broadcasts_count = 0
    custom_blocks_with_inputs = 0
    total_sounds = 0

    for target in targets:
        variables_count += len(target.get("variables", {}))
        broadcasts_count += len(target.get("broadcasts", {}))
        total_sounds += len(target.get("sounds", []))
        blocks = target.get("blocks", {})
        for bid, blk in blocks.items():
            if not isinstance(blk, dict):
                continue
            all_blocks.append(blk)
            if blk.get("topLevel"):
                top_level_scripts += 1
            if blk.get("opcode") == "procedures_prototype":
                mutation = blk.get("mutation", {})
                arg_ids = json.loads(mutation.get("argumentids", "[]"))
                if len(arg_ids) >= 1:
                    custom_blocks_with_inputs += 1
            parent = blk.get("parent")
            if parent is not None:
                assert parent in blocks, f"Dangling parent {parent} on block {bid}"
            nxt = blk.get("next")
            if nxt is not None:
                assert nxt in blocks and blocks[nxt].get("parent") == bid, (
                    f"Broken next link {bid} -> {nxt}"
                )
            for input_name, input_val in blk.get("inputs", {}).items():
                if len(input_val) >= 2 and isinstance(input_val[1], str):
                    ref = input_val[1]
                    assert ref in blocks and blocks[ref].get("parent") == bid, (
                        f"Broken input link {bid}.{input_name} -> {ref}"
                    )
                if len(input_val) >= 3 and isinstance(input_val[2], str):
                    assert input_val[2] in blocks, (
                        f"Broken shadow link {bid}.{input_name} -> {input_val[2]}"
                    )

    conditionals_count = sum(1 for b in all_blocks if b.get("opcode") in CONDITIONALS)
    if_else_count = sum(1 for b in all_blocks if b.get("opcode") == "control_if_else")
    loops_count = sum(1 for b in all_blocks if b.get("opcode") in LOOPS)
    sound_blocks_count = sum(1 for b in all_blocks if b.get("opcode") in SOUNDS)
    broadcast_blocks = sum(
        1 for b in all_blocks if b.get("opcode") in {"event_broadcast", "event_whenbroadcastreceived"}
    )

    checks = [
        ("Archive size <= 10 MB", size <= MAX_BYTES, f"{size:,} bytes"),
        ("At least 2 sprites", len(sprites) >= 2, f"{len(sprites)} sprites"),
        ("At least 1 non-cat sprite", len(non_cat_sprites) >= 1, f"{len(non_cat_sprites)} non-cat"),
        ("At least 3 scripts total", top_level_scripts >= 3, f"{top_level_scripts} scripts"),
        ("At least 1 conditional", conditionals_count >= 1, f"{conditionals_count} total / {if_else_count} if-else"),
        ("At least 1 loop", loops_count >= 1, f"{loops_count} loops"),
        ("At least 1 variable", variables_count >= 1, f"{variables_count} variables"),
        ("At least 1 sound asset + block", total_sounds >= 1 and sound_blocks_count >= 1, f"{total_sounds} assets / {sound_blocks_count} blocks"),
        ("Custom block with >= 1 input", custom_blocks_with_inputs >= 1, f"{custom_blocks_with_inputs} custom block(s)"),
        ("Event broadcast used", broadcasts_count >= 1 and broadcast_blocks >= 2, f"{broadcasts_count} event / {broadcast_blocks} blocks"),
        ("Scratch 3.0 semver", project.get("meta", {}).get("semver") == "3.0.0", project.get("meta", {}).get("semver", "")),
    ]

    failed = False
    for label, ok, detail in checks:
        status = "PASS" if ok else "FAIL"
        print(f"[{status}] {label} ({detail})")
        if not ok:
            failed = True

    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
