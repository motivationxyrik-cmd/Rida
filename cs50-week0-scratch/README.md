# CS50x Week 0 — Catch the Star (`.sb3`)

A complete **Scratch 3.0** arcade game built cleanly with Python (`build_sb3.py`) and verified in GitHub Actions against every official **CS50x Week 0 (Problem Set 0: Scratch)** requirement.

## CS50x Week 0 Requirement Mapping
| Requirement | Included in `catch_the_star.sb3` |
| --- | --- |
| At least 2 sprites | `Rocket` and `Star` (2 sprites) |
| At least 1 non-cat sprite | Both sprites are custom SVGs (no Scratch Cat) |
| At least 3 scripts total | 8 top-level scripts across `Stage`, `Rocket`, and `Star` |
| At least 1 conditional | `if` (arrows, miss, level-up) and `if / else` (catch vs. miss) |
| At least 1 loop | `repeat until <(lives) = (0)>` and `forever` spin loop |
| At least 1 variable | `score`, `lives`, and `speed` |
| At least 1 sound | `star_chime` (catch) and `miss_tone` (miss), both PCM WAV |
| Custom block with >= 1 input | `steer (steps)` on `Rocket` |
| More complex than lecture demos | Level-up speed (`score mod 5 = 0`), `game_over` broadcast, backdrop switch, final score display |
| Asset citations | All SVGs and WAV sounds are procedurally generated (documented in Stage comment) |

## Files
- `catch_the_star.sb3` — Compiled Scratch 3.0 project (ready to run or submit)
- `build_sb3.py` — Zero-dependency generator for `project.json`, SVG costumes/backdrops, and WAV audio
- `validate_sb3.py` — Verifies archive MD5 hashes, block pointer integrity, and CS50x Week 0 checks

## Run in Scratch
1. Download `catch_the_star.sb3` from this folder or from **Actions → Build & Validate CS50 Week 0 SB3 → Artifacts**.
2. Open **https://scratch.mit.edu/projects/editor/**.
3. Click **File → Load from your computer** and select `catch_the_star.sb3`.
4. Click the **Green Flag** and use **Left / Right arrow keys** to catch stars. You have 3 lives; every 5 points speeds up the stars!

## Rebuild & Validate Locally
```bash
python3 cs50-week0-scratch/build_sb3.py
python3 cs50-week0-scratch/validate_sb3.py
```

## Submit to CS50x Week 0
1. Open **https://submit.cs50.io/upload/cs50/problems/2026/x/scratch** and sign in with GitHub.
2. Upload `catch_the_star.sb3` and click **Submit**.
3. Open the `check50` link on the confirmation page to verify your score at **https://cs50.me/cs50x**.
