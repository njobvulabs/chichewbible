# Chichewa Bible (J2ME)

Chichewa Bible MIDlet for Tecno T455 (CLDC 1.1 / MIDP 2.0).

## Build
```sh
./build.sh
```
Outputs:
- `dist/ChichewaBible.jar`
- `dist/ChichewaBible.jad`

## Install (SD card)
1. Copy both `dist/ChichewaBible.jar` and `dist/ChichewaBible.jad` to the phone SD card.
2. Open File Manager on the phone and install/open the `.jad` (or `.jar`).
3. Allow app/file permissions if prompted.

## Controls
- Books/Chapters: Up/Down + OK (select).
- Reader: Up/Down or `2/8` scroll (line default), Left/Right or `4/6` prev/next chapter, `5`/OK opens Menu.
- Shortcuts: `1` top, `7` settings, `*` font size, `#` theme.
- Menu: chapters, books, settings, about, exit.

## Settings
- Font size: Small/Medium/Large (default Medium)
- Font style: Plain/Bold
- Font face: System/Proportional/Monospace (device-dependent)
- Theme: Day/Night/Sepia (default Night)
- Scrolling: Page/Line (default Line)

## Notes
- Developed by Alfred Njobvu.
- Data source: `/home/njobvu/Projects/j2me-apps/bible_nya.json` (bundled into app resources).
- Full-text Bible JAR is ~1.8 MB; low-memory phones may be slow to install.
