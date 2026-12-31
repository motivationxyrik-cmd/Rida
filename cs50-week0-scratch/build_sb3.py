#!/usr/bin/env python3
"""Build a valid Scratch 3.0 (.sb3) project for CS50x Week 0: Catch the Star.

Meets and exceeds every official CS50x Week 0 Scratch requirement:
  - 2 custom non-cat sprites (Rocket and Star) + 2 Stage backdrops
  - 8 top-level scripts across Stage, Rocket, and Star
  - Custom block with input parameter: `steer (steps)`
  - Loops: `repeat until`, `forever`
  - Conditionals: `if`, `if / else`
  - Variables: `score`, `lives`, `speed`
  - Sounds: `star_chime` (catch) and `miss_tone` (miss)
  - Event broadcast: `game_over` (switches backdrop, hides star, shows final score)

All SVG costumes and PCM WAV audio assets are generated procedurally using
only the Python standard library (zero third-party media).

Usage:
    python3 cs50-week0-scratch/build_sb3.py
"""

from __future__ import annotations

import hashlib
import io
import json
import math
import struct
import wave
import zipfile
from pathlib import Path
from typing import Any

OUT_DIR = Path(__file__).resolve().parent
OUT_FILE = OUT_DIR / "catch_the_star.sb3"

VAR_SCORE_ID = "var_score"
VAR_LIVES_ID = "var_lives"
VAR_SPEED_ID = "var_speed"
BC_GAME_OVER_ID = "bc_game_over"


def md5_hex(data: bytes) -> str:
    return hashlib.md5(data).hexdigest()


def make_backdrop_svg() -> bytes:
    """480x360 deep-space night backdrop for active gameplay."""
    stars = [
        (42, 48, 2.2, 0.9), (95, 92, 1.4, 0.65), (150, 38, 1.8, 0.85),
        (210, 74, 1.2, 0.55), (275, 42, 2.4, 0.95), (340, 88, 1.5, 0.7),
        (405, 50, 2.0, 0.9), (446, 118, 1.4, 0.6), (68, 165, 1.6, 0.7),
        (132, 198, 1.1, 0.5), (242, 152, 1.5, 0.75), (324, 184, 1.8, 0.8),
        (398, 162, 1.2, 0.6), (55, 250, 1.8, 0.7), (186, 268, 1.3, 0.55),
        (298, 246, 1.6, 0.65), (376, 272, 1.4, 0.6), (434, 232, 2.0, 0.85),
    ]
    star_svg = "\n".join(
        f'  <circle cx="{x}" cy="{y}" r="{r}" fill="#F8FAFC" opacity="{o}"/>'
        for x, y, r, o in stars
    )
    svg = f"""<svg xmlns="http://www.w3.org/2000/svg" width="480" height="360" viewBox="0 0 480 360">
  <defs>
    <linearGradient id="sky" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#0B132B"/>
      <stop offset="60%" stop-color="#1C2541"/>
      <stop offset="100%" stop-color="#283655"/>
    </linearGradient>
    <radialGradient id="glow" cx="75%" cy="22%" r="42%">
      <stop offset="0%" stop-color="#5BC0BE" stop-opacity="0.28"/>
      <stop offset="100%" stop-color="#5BC0BE" stop-opacity="0"/>
    </radialGradient>
  </defs>
  <rect width="480" height="360" fill="url(#sky)"/>
  <rect width="480" height="360" fill="url(#glow)"/>
{star_svg}
  <path d="M0 326 Q120 304 240 322 T480 314 L480 360 L0 360 Z" fill="#111827"/>
  <path d="M0 338 Q140 326 290 340 T480 332 L480 360 L0 360 Z" fill="#0F172A"/>
</svg>
"""
    return svg.encode("utf-8")


def make_game_over_backdrop_svg() -> bytes:
    """480x360 dusk backdrop shown when the player runs out of lives."""
    svg = """<svg xmlns="http://www.w3.org/2000/svg" width="480" height="360" viewBox="0 0 480 360">
  <defs>
    <linearGradient id="gsky" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#2A1228"/>
      <stop offset="65%" stop-color="#451A3B"/>
      <stop offset="100%" stop-color="#1F1226"/>
    </linearGradient>
  </defs>
  <rect width="480" height="360" fill="url(#gsky)"/>
  <circle cx="88" cy="64" r="2" fill="#FDE68A" opacity="0.7"/>
  <circle cx="174" cy="48" r="1.5" fill="#F8FAFC" opacity="0.6"/>
  <circle cx="312" cy="70" r="2.2" fill="#FCA5A5" opacity="0.65"/>
  <circle cx="408" cy="54" r="1.6" fill="#F8FAFC" opacity="0.6"/>
  <text x="240" y="138" text-anchor="middle" font-family="sans-serif" font-size="38" font-weight="bold" fill="#F8FAFC">GAME OVER</text>
  <text x="240" y="176" text-anchor="middle" font-family="sans-serif" font-size="16" fill="#FBCFE8">Click the Green Flag to play again</text>
  <path d="M0 326 Q120 304 240 322 T480 314 L480 360 L0 360 Z" fill="#180B1C"/>
</svg>
"""
    return svg.encode("utf-8")


def make_rocket_svg() -> bytes:
    """Centered 80x96 player rocket costume."""
    svg = """<svg xmlns="http://www.w3.org/2000/svg" width="80" height="96" viewBox="0 0 80 96">
  <defs>
    <linearGradient id="hull" x1="0" y1="0" x2="1" y2="0">
      <stop offset="0%" stop-color="#F8FAFC"/>
      <stop offset="65%" stop-color="#E2E8F0"/>
      <stop offset="100%" stop-color="#CBD5E1"/>
    </linearGradient>
  </defs>
  <polygon points="31,74 49,74 40,93" fill="#F97316"/>
  <polygon points="35,74 45,74 40,86" fill="#FDE047"/>
  <polygon points="24,52 10,74 26,68" fill="#EF4444"/>
  <polygon points="56,52 70,74 54,68" fill="#EF4444"/>
  <path d="M40 8 C24 24 22 46 24 72 L56 72 C58 46 56 24 40 8 Z" fill="url(#hull)" stroke="#1E293B" stroke-width="2.5"/>
  <path d="M40 8 C31 17 28 25 27 30 L53 30 C52 25 49 17 40 8 Z" fill="#EF4444"/>
  <circle cx="40" cy="46" r="9.5" fill="#38BDF8" stroke="#1E293B" stroke-width="2.5"/>
  <circle cx="37" cy="43" r="2.8" fill="#E0F2FE" opacity="0.9"/>
  <rect x="30" y="70" width="20" height="6" rx="2" fill="#334155"/>
</svg>
"""
    return svg.encode("utf-8")


def make_star_svg() -> bytes:
    """Centered 56x56 golden collectible star costume."""
    svg = """<svg xmlns="http://www.w3.org/2000/svg" width="56" height="56" viewBox="0 0 56 56">
  <defs>
    <radialGradient id="sg" cx="45%" cy="38%" r="58%">
      <stop offset="0%" stop-color="#FEF08A"/>
      <stop offset="55%" stop-color="#FACC15"/>
      <stop offset="100%" stop-color="#EA580C"/>
    </radialGradient>
  </defs>
  <polygon
    points="28,4 34.8,19.2 51.4,20.8 38.8,31.9 42.6,48.2 28,39.5 13.4,48.2 17.2,31.9 4.6,20.8 21.2,19.2"
    fill="url(#sg)"
    stroke="#92400E"
    stroke-width="2"
    stroke-linejoin="round"/>
  <circle cx="23" cy="22" r="2.8" fill="#FFFFFF" opacity="0.7"/>
</svg>
"""
    return svg.encode("utf-8")


def make_wav(freqs: list[tuple[float, float]], sample_rate: int = 22050, decay: float = 9.0) -> tuple[bytes, int]:
    """Synthesize a short mono 16-bit PCM WAV from (start_sec, freq_hz) tone segments."""
    total_duration = 0.28
    num_samples = int(sample_rate * total_duration)
    buf = io.BytesIO()
    with wave.open(buf, "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        frames = bytearray()
        for i in range(num_samples):
            t = i / sample_rate
            freq = freqs[0][1]
            for start, f in freqs:
                if t >= start:
                    freq = f
            env = math.exp(-t * decay)
            sample = 0.45 * env * math.sin(2.0 * math.pi * freq * t)
            frames += struct.pack("<h", max(-32767, min(32767, int(sample * 32767))))
        wf.writeframes(bytes(frames))
    return buf.getvalue(), num_samples


class BlockBuilder:
    """Small helper for generating valid, linked Scratch 3.0 block dicts."""

    def __init__(self, prefix: str) -> None:
        self.prefix = prefix
        self.counter = 0
        self.blocks: dict[str, dict[str, Any]] = {}

    def next_id(self, hint: str = "b") -> str:
        self.counter += 1
        return f"{self.prefix}_{hint}_{self.counter}"

    def add(
        self,
        opcode: str,
        *,
        block_id: str | None = None,
        next_id: str | None = None,
        parent: str | None = None,
        inputs: dict[str, Any] | None = None,
        fields: dict[str, Any] | None = None,
        shadow: bool = False,
        top_level: bool = False,
        x: int | None = None,
        y: int | None = None,
        mutation: dict[str, Any] | None = None,
    ) -> str:
        bid = block_id or self.next_id()
        node: dict[str, Any] = {
            "opcode": opcode,
            "next": next_id,
            "parent": parent,
            "inputs": inputs if inputs is not None else {},
            "fields": fields if fields is not None else {},
            "shadow": shadow,
            "topLevel": top_level,
        }
        if top_level:
            node["x"] = x if x is not None else 40
            node["y"] = y if y is not None else 40
        if mutation is not None:
            node["mutation"] = mutation
        self.blocks[bid] = node
        return bid

    def chain(self, block_ids: list[str], first_parent: str | None) -> str | None:
        if not block_ids:
            return None
        for idx, bid in enumerate(block_ids):
            self.blocks[bid]["parent"] = first_parent if idx == 0 else block_ids[idx - 1]
            self.blocks[bid]["next"] = block_ids[idx + 1] if idx + 1 < len(block_ids) else None
        return block_ids[0]


def _backdrop_switch(bb: BlockBuilder, backdrop_name: str) -> str:
    menu = bb.add(
        "looks_backdrops",
        shadow=True,
        fields={"BACKDROP": [backdrop_name, None]},
    )
    switch = bb.add(
        "looks_switchbackdropto",
        inputs={"BACKDROP": [1, menu]},
    )
    bb.blocks[menu]["parent"] = switch
    return switch


def build_stage_blocks() -> dict[str, dict[str, Any]]:
    bb = BlockBuilder("stage")

    # Script 1: Reset state and backdrop when Green Flag is clicked
    flag_id = bb.add("event_whenflagclicked", top_level=True, x=60, y=60)
    switch_play = _backdrop_switch(bb, "space_sky")
    set_score = bb.add(
        "data_setvariableto",
        inputs={"VALUE": [1, [10, "0"]]},
        fields={"VARIABLE": ["score", VAR_SCORE_ID]},
    )
    set_lives = bb.add(
        "data_setvariableto",
        inputs={"VALUE": [1, [10, "3"]]},
        fields={"VARIABLE": ["lives", VAR_LIVES_ID]},
    )
    set_speed = bb.add(
        "data_setvariableto",
        inputs={"VALUE": [1, [10, "4"]]},
        fields={"VARIABLE": ["speed", VAR_SPEED_ID]},
    )
    bb.chain([flag_id, switch_play, set_score, set_lives, set_speed], None)

    # Script 2: Switch to Game Over backdrop when broadcast received
    recv_over = bb.add(
        "event_whenbroadcastreceived",
        top_level=True,
        x=60,
        y=300,
        fields={"BROADCAST_OPTION": ["game_over", BC_GAME_OVER_ID]},
    )
    switch_over = _backdrop_switch(bb, "game_over_sky")
    bb.chain([recv_over, switch_over], None)

    return bb.blocks


def build_rocket_blocks() -> dict[str, dict[str, Any]]:
    bb = BlockBuilder("rocket")

    # Script 3: Custom block definition: define steer (steps)
    def_id = bb.add("procedures_definition", top_level=True, x=60, y=60)
    arg_proto_id = bb.add(
        "argument_reporter_string_number",
        fields={"VALUE": ["steps", None]},
        shadow=True,
    )
    proto_id = bb.add(
        "procedures_prototype",
        parent=def_id,
        shadow=True,
        inputs={"arg_steps": [1, arg_proto_id]},
        mutation={
            "tagName": "mutation",
            "children": [],
            "proccode": "steer %s",
            "argumentids": json.dumps(["arg_steps"]),
            "argumentnames": json.dumps(["steps"]),
            "argumentdefaults": json.dumps([""]),
            "warp": "false",
        },
    )
    bb.blocks[arg_proto_id]["parent"] = proto_id
    bb.blocks[def_id]["inputs"] = {"custom_block": [1, proto_id]}

    arg_move_id = bb.add(
        "argument_reporter_string_number",
        fields={"VALUE": ["steps", None]},
    )
    change_x_id = bb.add(
        "motion_changexby",
        inputs={"DX": [3, arg_move_id, [4, "10"]]},
    )
    bb.blocks[arg_move_id]["parent"] = change_x_id
    bounce_id = bb.add("motion_ifonedgebounce")
    bb.chain([def_id, change_x_id, bounce_id], None)

    # Script 4: Player movement loop (stops cleanly when lives = 0)
    flag_id = bb.add("event_whenflagclicked", top_level=True, x=60, y=280)
    show_id = bb.add("looks_show")
    goto_id = bb.add(
        "motion_gotoxy",
        inputs={"X": [1, [4, "0"]], "Y": [1, [4, "-122"]]},
    )
    say_id = bb.add(
        "looks_sayforsecs",
        inputs={"MESSAGE": [1, [10, "Use Left / Right arrows!"]], "SECS": [1, [4, "1.5"]]},
    )

    lives_zero_cond = bb.add(
        "operator_equals",
        inputs={
            "OPERAND1": [3, [12, "lives", VAR_LIVES_ID], [10, "3"]],
            "OPERAND2": [1, [10, "0"]],
        },
    )
    repeat_until = bb.add("control_repeat_until", inputs={"CONDITION": [2, lives_zero_cond]})
    bb.blocks[lives_zero_cond]["parent"] = repeat_until

    # Right arrow conditional -> steer (10)
    right_key_menu = bb.add(
        "sensing_keyoptions",
        shadow=True,
        fields={"KEY_OPTION": ["right arrow", None]},
    )
    right_pressed = bb.add(
        "sensing_keypressed",
        inputs={"KEY_OPTION": [1, right_key_menu]},
    )
    bb.blocks[right_key_menu]["parent"] = right_pressed

    call_right = bb.add(
        "procedures_call",
        inputs={"arg_steps": [1, [10, "10"]]},
        mutation={
            "tagName": "mutation",
            "children": [],
            "proccode": "steer %s",
            "argumentids": json.dumps(["arg_steps"]),
            "warp": "false",
        },
    )
    if_right = bb.add(
        "control_if",
        inputs={"CONDITION": [2, right_pressed], "SUBSTACK": [2, call_right]},
    )
    bb.blocks[right_pressed]["parent"] = if_right
    bb.blocks[call_right]["parent"] = if_right

    # Left arrow conditional -> steer (-10)
    left_key_menu = bb.add(
        "sensing_keyoptions",
        shadow=True,
        fields={"KEY_OPTION": ["left arrow", None]},
    )
    left_pressed = bb.add(
        "sensing_keypressed",
        inputs={"KEY_OPTION": [1, left_key_menu]},
    )
    bb.blocks[left_key_menu]["parent"] = left_pressed

    call_left = bb.add(
        "procedures_call",
        inputs={"arg_steps": [1, [10, "-10"]]},
        mutation={
            "tagName": "mutation",
            "children": [],
            "proccode": "steer %s",
            "argumentids": json.dumps(["arg_steps"]),
            "warp": "false",
        },
    )
    if_left = bb.add(
        "control_if",
        inputs={"CONDITION": [2, left_pressed], "SUBSTACK": [2, call_left]},
    )
    bb.blocks[left_pressed]["parent"] = if_left
    bb.blocks[call_left]["parent"] = if_left

    bb.chain([if_right, if_left], repeat_until)
    bb.blocks[repeat_until]["inputs"]["SUBSTACK"] = [2, if_right]
    bb.chain([flag_id, show_id, goto_id, say_id, repeat_until], None)

    # Script 5: On game_over, announce final score and stop other scripts in Rocket
    recv_over = bb.add(
        "event_whenbroadcastreceived",
        top_level=True,
        x=430,
        y=280,
        fields={"BROADCAST_OPTION": ["game_over", BC_GAME_OVER_ID]},
    )
    stop_other = bb.add(
        "control_stop",
        fields={"STOP_OPTION": ["other scripts in sprite", None]},
        mutation={"tagName": "mutation", "children": [], "hasnext": "false"},
    )
    join_msg = bb.add(
        "operator_join",
        inputs={
            "STRING1": [1, [10, "Final score: "]],
            "STRING2": [3, [12, "score", VAR_SCORE_ID], [10, "0"]],
        },
    )
    say_final = bb.add("looks_say", inputs={"MESSAGE": [3, join_msg, [10, "Game Over!"]]})
    bb.blocks[join_msg]["parent"] = say_final
    bb.chain([recv_over, say_final, stop_other], None)

    return bb.blocks


def build_star_blocks() -> dict[str, dict[str, Any]]:
    bb = BlockBuilder("star")

    def add_random_top_goto() -> str:
        rand_x = bb.add(
            "operator_random",
            inputs={"FROM": [1, [4, "-200"]], "TO": [1, [4, "200"]]},
        )
        goto_top = bb.add(
            "motion_gotoxy",
            inputs={"X": [3, rand_x, [4, "0"]], "Y": [1, [4, "165"]]},
        )
        bb.blocks[rand_x]["parent"] = goto_top
        return goto_top

    def add_sound_play(sound_name: str) -> str:
        menu = bb.add(
            "sound_sounds_menu",
            shadow=True,
            fields={"SOUND_MENU": [sound_name, None]},
        )
        play = bb.add(
            "sound_playuntildone",
            inputs={"SOUND_MENU": [1, menu]},
        )
        bb.blocks[menu]["parent"] = play
        return play

    # Script 6: Falling star loop (stops when lives = 0)
    flag_id = bb.add("event_whenflagclicked", top_level=True, x=60, y=60)
    show_id = bb.add("looks_show")
    goto_start = add_random_top_goto()

    lives_zero_cond = bb.add(
        "operator_equals",
        inputs={
            "OPERAND1": [3, [12, "lives", VAR_LIVES_ID], [10, "3"]],
            "OPERAND2": [1, [10, "0"]],
        },
    )
    repeat_until = bb.add("control_repeat_until", inputs={"CONDITION": [2, lives_zero_cond]})
    bb.blocks[lives_zero_cond]["parent"] = repeat_until

    # change y by (0 - speed)
    neg_speed = bb.add(
        "operator_subtract",
        inputs={
            "NUM1": [1, [4, "0"]],
            "NUM2": [3, [12, "speed", VAR_SPEED_ID], [4, "4"]],
        },
    )
    fall_step = bb.add(
        "motion_changeyby",
        inputs={"DY": [3, neg_speed, [4, "-4"]]},
    )
    bb.blocks[neg_speed]["parent"] = fall_step

    # Caught branch (if touching Rocket)
    touch_menu = bb.add(
        "sensing_touchingobjectmenu",
        shadow=True,
        fields={"TOUCHINGOBJECTMENU": ["Rocket", None]},
    )
    touch_rocket = bb.add(
        "sensing_touchingobject",
        inputs={"TOUCHINGOBJECTMENU": [1, touch_menu]},
    )
    bb.blocks[touch_menu]["parent"] = touch_rocket

    play_chime = add_sound_play("star_chime")
    inc_score = bb.add(
        "data_changevariableby",
        inputs={"VALUE": [1, [4, "1"]]},
        fields={"VARIABLE": ["score", VAR_SCORE_ID]},
    )
    mod_five = bb.add(
        "operator_mod",
        inputs={
            "NUM1": [3, [12, "score", VAR_SCORE_ID], [4, "0"]],
            "NUM2": [1, [4, "5"]],
        },
    )
    eq_zero = bb.add(
        "operator_equals",
        inputs={"OPERAND1": [3, mod_five, [10, ""]], "OPERAND2": [1, [10, "0"]]},
    )
    bb.blocks[mod_five]["parent"] = eq_zero
    inc_speed = bb.add(
        "data_changevariableby",
        inputs={"VALUE": [1, [4, "1"]]},
        fields={"VARIABLE": ["speed", VAR_SPEED_ID]},
    )
    if_level_up = bb.add(
        "control_if",
        inputs={"CONDITION": [2, eq_zero], "SUBSTACK": [2, inc_speed]},
    )
    bb.blocks[eq_zero]["parent"] = if_level_up
    bb.blocks[inc_speed]["parent"] = if_level_up
    goto_catch = add_random_top_goto()
    bb.chain([play_chime, inc_score, if_level_up, goto_catch], None)

    # Missed branch (else -> if y < -165 -> miss sound, lives -1, check game over)
    y_pos = bb.add("motion_yposition")
    below_bottom = bb.add(
        "operator_lt",
        inputs={"OPERAND1": [3, y_pos, [10, ""]], "OPERAND2": [1, [10, "-165"]]},
    )
    bb.blocks[y_pos]["parent"] = below_bottom

    play_miss = add_sound_play("miss_tone")
    dec_lives = bb.add(
        "data_changevariableby",
        inputs={"VALUE": [1, [4, "-1"]]},
        fields={"VARIABLE": ["lives", VAR_LIVES_ID]},
    )
    goto_miss = add_random_top_goto()
    bb.chain([play_miss, dec_lives, goto_miss], None)

    if_missed = bb.add(
        "control_if",
        inputs={"CONDITION": [2, below_bottom], "SUBSTACK": [2, play_miss]},
    )
    bb.blocks[below_bottom]["parent"] = if_missed
    bb.blocks[play_miss]["parent"] = if_missed

    if_else_catch = bb.add(
        "control_if_else",
        inputs={
            "CONDITION": [2, touch_rocket],
            "SUBSTACK": [2, play_chime],
            "SUBSTACK2": [2, if_missed],
        },
    )
    bb.blocks[touch_rocket]["parent"] = if_else_catch
    bb.blocks[play_chime]["parent"] = if_else_catch
    bb.blocks[if_missed]["parent"] = if_else_catch

    bb.chain([fall_step, if_else_catch], repeat_until)
    bb.blocks[repeat_until]["inputs"]["SUBSTACK"] = [2, fall_step]

    broadcast_over = bb.add(
        "event_broadcast",
        inputs={"BROADCAST_INPUT": [1, [11, "game_over", BC_GAME_OVER_ID]]},
    )
    hide_end = bb.add("looks_hide")
    bb.chain([flag_id, show_id, goto_start, repeat_until, broadcast_over, hide_end], None)

    # Script 7: Gentle star twinkle spin loop
    flag_spin = bb.add("event_whenflagclicked", top_level=True, x=450, y=60)
    spin_forever = bb.add("control_forever")
    turn_block = bb.add("motion_turnright", inputs={"DEGREES": [1, [4, "3"]]})
    bb.chain([turn_block], spin_forever)
    bb.blocks[spin_forever]["inputs"] = {"SUBSTACK": [2, turn_block]}
    bb.chain([flag_spin, spin_forever], None)

    # Script 8: Stop spinning & hide on game_over broadcast
    recv_over = bb.add(
        "event_whenbroadcastreceived",
        top_level=True,
        x=450,
        y=260,
        fields={"BROADCAST_OPTION": ["game_over", BC_GAME_OVER_ID]},
    )
    hide_star = bb.add("looks_hide")
    stop_star = bb.add(
        "control_stop",
        fields={"STOP_OPTION": ["other scripts in sprite", None]},
        mutation={"tagName": "mutation", "children": [], "hasnext": "false"},
    )
    bb.chain([recv_over, hide_star, stop_star], None)

    return bb.blocks


def build_project() -> tuple[dict[str, Any], dict[str, bytes]]:
    backdrop_svg = make_backdrop_svg()
    game_over_svg = make_game_over_backdrop_svg()
    rocket_svg = make_rocket_svg()
    star_svg = make_star_svg()
    chime_wav, chime_samples = make_wav([(0.0, 1046.5), (0.11, 1318.5)], decay=10.0)
    miss_wav, miss_samples = make_wav([(0.0, 293.66), (0.12, 220.0)], decay=8.5)

    backdrop_id = md5_hex(backdrop_svg)
    game_over_id = md5_hex(game_over_svg)
    rocket_id = md5_hex(rocket_svg)
    star_id = md5_hex(star_svg)
    chime_id = md5_hex(chime_wav)
    miss_id = md5_hex(miss_wav)

    assets: dict[str, bytes] = {
        f"{backdrop_id}.svg": backdrop_svg,
        f"{game_over_id}.svg": game_over_svg,
        f"{rocket_id}.svg": rocket_svg,
        f"{star_id}.svg": star_svg,
        f"{chime_id}.wav": chime_wav,
        f"{miss_id}.wav": miss_wav,
    }

    project: dict[str, Any] = {
        "targets": [
            {
                "isStage": True,
                "name": "Stage",
                "variables": {
                    VAR_SCORE_ID: ["score", 0],
                    VAR_LIVES_ID: ["lives", 3],
                    VAR_SPEED_ID: ["speed", 4],
                },
                "lists": {},
                "broadcasts": {
                    BC_GAME_OVER_ID: "game_over",
                },
                "blocks": build_stage_blocks(),
                "comments": {
                    "note_credits": {
                        "blockId": None,
                        "x": 300,
                        "y": 60,
                        "width": 260,
                        "height": 120,
                        "minimized": False,
                        "text": "CS50x Week 0 - Catch the Star. Original SVG costumes and PCM WAV sounds generated procedurally by build_sb3.py (no third-party media).",
                    }
                },
                "currentCostume": 0,
                "costumes": [
                    {
                        "name": "space_sky",
                        "dataFormat": "svg",
                        "assetId": backdrop_id,
                        "md5ext": f"{backdrop_id}.svg",
                        "rotationCenterX": 240,
                        "rotationCenterY": 180,
                    },
                    {
                        "name": "game_over_sky",
                        "dataFormat": "svg",
                        "assetId": game_over_id,
                        "md5ext": f"{game_over_id}.svg",
                        "rotationCenterX": 240,
                        "rotationCenterY": 180,
                    },
                ],
                "sounds": [],
                "volume": 100,
                "layerOrder": 0,
                "tempo": 60,
                "videoTransparency": 50,
                "videoState": "on",
                "textToSpeechLanguage": None,
            },
            {
                "isStage": False,
                "name": "Rocket",
                "variables": {},
                "lists": {},
                "broadcasts": {},
                "blocks": build_rocket_blocks(),
                "comments": {},
                "currentCostume": 0,
                "costumes": [
                    {
                        "name": "rocket_ship",
                        "dataFormat": "svg",
                        "assetId": rocket_id,
                        "md5ext": f"{rocket_id}.svg",
                        "rotationCenterX": 40,
                        "rotationCenterY": 48,
                    }
                ],
                "sounds": [],
                "volume": 100,
                "layerOrder": 1,
                "visible": True,
                "x": 0,
                "y": -122,
                "size": 95,
                "direction": 90,
                "draggable": False,
                "rotationStyle": "left-right",
            },
            {
                "isStage": False,
                "name": "Star",
                "variables": {},
                "lists": {},
                "broadcasts": {},
                "blocks": build_star_blocks(),
                "comments": {},
                "currentCostume": 0,
                "costumes": [
                    {
                        "name": "gold_star",
                        "dataFormat": "svg",
                        "assetId": star_id,
                        "md5ext": f"{star_id}.svg",
                        "rotationCenterX": 28,
                        "rotationCenterY": 28,
                    }
                ],
                "sounds": [
                    {
                        "name": "star_chime",
                        "assetId": chime_id,
                        "dataFormat": "wav",
                        "format": "",
                        "rate": 22050,
                        "sampleCount": chime_samples,
                        "md5ext": f"{chime_id}.wav",
                    },
                    {
                        "name": "miss_tone",
                        "assetId": miss_id,
                        "dataFormat": "wav",
                        "format": "",
                        "rate": 22050,
                        "sampleCount": miss_samples,
                        "md5ext": f"{miss_id}.wav",
                    },
                ],
                "volume": 100,
                "layerOrder": 2,
                "visible": True,
                "x": 0,
                "y": 165,
                "size": 100,
                "direction": 90,
                "draggable": False,
                "rotationStyle": "all around",
            },
        ],
        "monitors": [
            {
                "id": VAR_SCORE_ID,
                "mode": "default",
                "opcode": "data_variable",
                "params": {"VARIABLE": "score"},
                "spriteName": None,
                "value": 0,
                "width": 0,
                "height": 0,
                "x": 12,
                "y": 12,
                "visible": True,
                "sliderMin": 0,
                "sliderMax": 100,
                "isDiscrete": True,
            },
            {
                "id": VAR_LIVES_ID,
                "mode": "default",
                "opcode": "data_variable",
                "params": {"VARIABLE": "lives"},
                "spriteName": None,
                "value": 3,
                "width": 0,
                "height": 0,
                "x": 12,
                "y": 42,
                "visible": True,
                "sliderMin": 0,
                "sliderMax": 5,
                "isDiscrete": True,
            },
            {
                "id": VAR_SPEED_ID,
                "mode": "default",
                "opcode": "data_variable",
                "params": {"VARIABLE": "speed"},
                "spriteName": None,
                "value": 4,
                "width": 0,
                "height": 0,
                "x": 12,
                "y": 72,
                "visible": True,
                "sliderMin": 1,
                "sliderMax": 20,
                "isDiscrete": True,
            },
        ],
        "extensions": [],
        "meta": {
            "semver": "3.0.0",
            "vm": "2.3.0",
            "agent": "CS50x Week 0 Scratch Builder",
        },
    }
    return project, assets


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    project, assets = build_project()
    project_bytes = json.dumps(project, indent=2).encode("utf-8")

    with zipfile.ZipFile(OUT_FILE, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        zf.writestr("project.json", project_bytes)
        for filename, data in sorted(assets.items()):
            zf.writestr(filename, data)

    print(f"Built {OUT_FILE} ({OUT_FILE.stat().st_size} bytes)")
    print(f"Included assets: {', '.join(sorted(assets.keys()))}")


if __name__ == "__main__":
    main()
