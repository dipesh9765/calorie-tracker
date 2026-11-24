# Design notes

The app uses the dark half of the portfolio's shared design tokens (reasoning and rules, taken from
[Hallmark](https://github.com/nutlope/hallmark), are written up in `SIH-Big-Data-Searching/web/DESIGN.md`):
a green-black paper, warm off-white ink, one vermilion accent, small radii and a book face for titles.

## What changed

| Before | Now |
| --- | --- |
| Blue-violet "AI" palette: royal blue accent, neon green, orange and lavender | One coral accent; green for good, amber for caution; a muted blue as the only second data hue |
| Pill-shaped 16 to 20dp corners everywhere | 3dp and 6dp, set once in the theme `Shapes` |
| Default Material typography only | System serif for titles, system sans for the rest (no font files shipped) |
| Colour constants named for hues (`PrimaryBlue`) that had drifted from their use | Named for role (`Signal`, `Ink`, `Ok`, `Warn`) |
| White text hard-coded | `Ink`, and `OnSignal` on the accent so the contrast holds |

## Limits

- Dark only, as before. A light scheme needs the colour constants turned into theme-aware values (about
  200 uses), which is a separate change.
- Verified by compile, spotless, detekt, lint and the unit tests. **Not** looked at on a device or
  emulator, so spacing, contrast on every surface and the chart colours have not been seen.
