# J2ME Modern UI/UX Design Guide (Tecno T455)

Reusable UI pattern for CLDC 1.1 / MIDP 2.0 keypad phones. Use `Canvas` for all main screens (not `Form`/`List`) to control look and keys.

## Core Rules
- Target: 240x320-ish low-end screen, keypad only, small heap.
- No touch assumptions. Always support D-pad + soft keys + number keys.
- Keep drawing simple: solid colors, rounded rects, lines, text. No heavy images/animations.
- Use system fonts only: `Font.FACE_PROPORTIONAL/SYSTEM/MONOSPACE`, `STYLE_PLAIN/BOLD`, `SIZE_SMALL/MEDIUM/LARGE`.
- Default theme: **Night**; also provide **Day** and **Sepia**.
- Default readability: **Medium** font, **Line** scrolling.

## Screen Layout
```
+---------------------------+
| Title                 1/12|  header (accent bg)
+---------------------------+
|  [ selected item      > ] |  content/list/reader
|    item                   |
|    item                   |
|                           |
+---------------------------+
```
- Header: fixed height `fontHeight + 10`, accent background, left title, right status/progress.
- Content: padding 4-8px, clear line height (`fontHeight + 4..10`).
- No bottom hint bar unless necessary; keypad users learn shortcuts.

## Theme Tokens
Use one theme index (`0=Day,1=Night,2=Sepia`) and apply everywhere.

| Token | Day | Night | Sepia |
|---|---:|---:|---:|
| bg | `0xF7F7F7` | `0x111111` | `0xF6ECD8` |
| text | `0x1A1A1A` | `0xF0F0F0` | `0x3A2A18` |
| subtext | `0x666666` | `0xB8B8B8` | `0x6A5A48` |
| headerBg | `0x2F5D8A` | `0x2A2A2A` | `0xE6D8B8` |
| headerFg | `0xFFFFFF` | `0xFFFFFF` | `0x3A2A18` |
| card/rowBg | `0xFFFFFF` | `0x1B1B1B` | `0xFBF4E6` |
| selBg | `0xD9E8F6` | `0x3A6EA5` | `0xC9A86A` |
| selFg | `0x102030` | `0xFFFFFF` | `0x2A1A10` |
| line/accent | `0xDCDCDC` | `0x333333` | `0xD8C9A8` |

## Components

### Selection List (Books/Chapters/Menu)
- Canvas with `title`, `items[]`, `selected`, `top`.
- Draw selected row as rounded rect (`fillRoundRect`) with contrast fg.
- Show position `selected+1/total` in header right.
- Draw thin scrollbar when items overflow.
- Truncate long labels with `...` using `Font.substringWidth/charWidth`.

### Reader (Content)
- Header: title left, progress right (`current/remaining` or `page/total`).
- Wrap text by pixel width (`Font.charWidth`) not character count.
- Rewrap only on width/font/content change.
- Page scroll default for keypad; line scroll optional.
- Show `Loading...` and load/wrap in a background `Thread`, then `repaint()`.

### Settings
- Canvas rows: label left, `< value >` right.
- Up/Down moves row; Left/Right changes value; Fire/OK saves; Back cancels.
- `*` cycles font size, `#` cycles theme globally.
- Persist settings in RMS (`RecordStore`) as a small string/bytes record.

### About
- Themed header + rounded card with app name, short description, developer credit, controls.
- No bottom hint bar.

## Key Mapping
| Key | Action |
|---|---|
| Up/Down or 2/8 | Move / scroll |
| Left/Right or 4/6 | Prev/next or change value |
| Fire/5 | Select / open menu / save |
| Back (soft key) | Back/cancel |
| 1 | Top |
| 7 | Settings |
| * | Font size cycle |
| # | Theme cycle |

Always map both game actions (`getGameAction`) and number keys.

## Performance
- Cache built screens/lists; rebuild only when data changes.
- Avoid object churn in `paint()` (no `new` per frame where possible).
- Use `StringBuffer`, arrays, `Vector`-style helper; no streams API/regex.
- Read resources with buffered `InputStreamReader` (512-1024 chars).
- For large text, parse/load off UI thread and wrap incrementally; keep UI responsive.
- Save RMS state on exit and on meaningful navigation only.

## Structure
```text
src/
  AppMidlet.java        # lifecycle, navigation, RMS, commands
  SelectionCanvas.java  # reusable themed list screen
  ReaderCanvas.java     # content reader
  SettingsCanvas.java   # settings
  AboutCanvas.java      # about
  VectorLike.java       # small growable string list (Java 1.3)
res/
  icon.png              # 48x48, low-color PNG
```

## Checklist
- [ ] Runs on CLDC 1.1 / MIDP 2.0, no Java SE APIs
- [ ] All screens themed (Day/Night/Sepia)
- [ ] Keypad works without touch
- [ ] Reader opens instantly (async load)
- [ ] Settings persisted in RMS
- [ ] Icon set in manifest/JAD (`MIDlet-1: Name, /icon.png, MidletClass`)
- [ ] `./build.sh` produces verified JAR/JAD
