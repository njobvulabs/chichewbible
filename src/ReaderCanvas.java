import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

public class ReaderCanvas extends Canvas {
    private BibleMidlet midlet;
    private String[] verses;
    private String title = "";
    private String[] lines;
    private int totalLines = 0;
    private int topLine = 0;

    private Font font;
    private int lineHeight;
    private int padding = 2;

    private int bgColor = 0xFFFFFF;
    private int textColor = 0x000000;
    private int titleBg = 0xD6D6D6;
    private int titleFg = 0x000000;
    private int hintColor = 0x444444;

    public ReaderCanvas(BibleMidlet midlet) {
        this.midlet = midlet;
        setFullScreenMode(false);
        applySettings();
    }

    public void applySettings() {
        int size = Font.SIZE_SMALL;
        if (midlet.fontSize == 1) size = Font.SIZE_MEDIUM;
        if (midlet.fontSize == 2) size = Font.SIZE_LARGE;
        int style = Font.STYLE_PLAIN;
        if (midlet.fontStyle == 1) style = Font.STYLE_BOLD;
        int face = Font.FACE_SYSTEM;
        if (midlet.fontFace == 1) face = Font.FACE_PROPORTIONAL;
        if (midlet.fontFace == 2) face = Font.FACE_MONOSPACE;
        font = Font.getFont(face, style, size);
        lineHeight = font.getHeight() + 2;
        if (midlet.theme == 1) {
            bgColor = 0x111111;
            textColor = 0xF0F0F0;
            titleBg = 0x2A2A2A;
            titleFg = 0xFFFFFF;
            hintColor = 0xB8B8B8;
        } else if (midlet.theme == 2) {
            bgColor = 0xF6ECD8;
            textColor = 0x3A2A18;
            titleBg = 0xE6D8B8;
            titleFg = 0x3A2A18;
            hintColor = 0x6A5A48;
        } else {
            bgColor = 0xF7F7F7;
            textColor = 0x1A1A1A;
            titleBg = 0x2F5D8A;
            titleFg = 0xFFFFFF;
            hintColor = 0x666666;
        }
        rewrap();
        repaint();
    }

    public void setContent(String title, String[] verses) {
        this.title = title;
        this.verses = verses;
        this.topLine = 0;
        lastWrapWidth = -1;
        rewrap();
        repaint();
    }

    public void setTopLine(int line) {
        topLine = line;
        clampTop();
    }

    public int getTopLine() {
        return topLine;
    }

    private void clampTop() {
        int maxTop = totalLines - visibleLines();
        if (maxTop < 0) maxTop = 0;
        if (topLine < 0) topLine = 0;
        if (topLine > maxTop) topLine = maxTop;
    }

    private int visibleLines() {
        int h = getHeight() - headerHeight() - padding;
        int linesVisible = h / lineHeight;
        if (linesVisible < 1) linesVisible = 1;
        return linesVisible;
    }

    private int headerHeight() {
        return font.getHeight() + 10;
    }

    private void rewrap() {
        if (verses == null) {
            lines = new String[0];
            totalLines = 0;
            return;
        }
        int w = getWidth() - (padding * 2);
        if (w < 20) w = 20;
        VectorLike v = new VectorLike();
        for (int i = 0; i < verses.length; i++) {
            String verse = (i + 1) + ". " + verses[i];
            wrapText(verse, w, v);
            v.add(""); // spacing between verses
        }
        // remove last blank
        if (v.size() > 0 && v.elementAt(v.size() - 1).length() == 0) {
            // keep as-is; simple
        }
        lines = new String[v.size()];
        for (int i = 0; i < v.size(); i++) {
            lines[i] = v.elementAt(i);
        }
        totalLines = lines.length;
        clampTop();
    }

    private void wrapText(String text, int width, VectorLike out) {
        if (text == null) {
            out.add("");
            return;
        }
        int len = text.length();
        if (len == 0) {
            out.add("");
            return;
        }
        int start = 0;
        while (start < len) {
            int end = findFitEnd(text, start, len, width);
            if (end <= start) end = start + 1;
            // try to break at space
            if (end < len) {
                int space = -1;
                for (int i = end; i > start; i--) {
                    char c = text.charAt(i - 1);
                    if (c == ' ') {
                        space = i;
                        break;
                    }
                }
                if (space > start + 1) {
                    end = space;
                }
            }
            String part = trimRight(text.substring(start, end));
            out.add(part);
            start = end;
            while (start < len && text.charAt(start) == ' ') start++;
        }
    }

    private int findFitEnd(String text, int start, int len, int width) {
        int end = start;
        int w = 0;
        while (end < len) {
            char c = text.charAt(end);
            int cw = font.charWidth(c);
            if (w + cw > width && end > start) {
                break;
            }
            w += cw;
            end++;
            if (w > width) break;
        }
        return end;
    }

    private String trimRight(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == ' ') end--;
        if (end == s.length()) return s;
        return s.substring(0, end);
    }

    private int lastWrapWidth = -1;

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        if (w != lastWrapWidth) {
            lastWrapWidth = w;
            rewrap();
        }
        g.setColor(bgColor);
        g.fillRect(0, 0, w, h);

        // header
        g.setColor(titleBg);
        g.fillRect(0, 0, w, headerHeight());
        g.setColor(titleFg);
        g.setFont(font);
        g.drawString(title, padding + 2, headerHeight() / 2, Graphics.LEFT | Graphics.BASELINE);

        // header progress
        g.setColor(titleFg);
        g.setFont(font);
        String progress = getProgress();
        g.drawString(progress, w - padding - 2, headerHeight() / 2, Graphics.RIGHT | Graphics.BASELINE);

        // content
        g.setColor(textColor);
        g.setFont(font);
        int y = headerHeight() + 4;
        int maxY = h - 4;
        int line = topLine;
        while (line < totalLines && y + lineHeight <= maxY + lineHeight) {
            String s = lines[line];
            if (s != null && s.length() > 0) {
                g.drawString(s, padding + 2, y, Graphics.TOP | Graphics.LEFT);
            }
            y += lineHeight;
            line++;
        }
    }

    private String getProgress() {
        if (verses == null || verses.length == 0) return "0/0";
        int current = 1;
        for (int i = topLine; i >= 0 && i < totalLines; i--) {
            String s = lines[i];
            if (s == null) continue;
            int dot = s.indexOf('.');
            if (dot > 0 && dot <= 4) {
                boolean num = true;
                for (int k = 0; k < dot; k++) {
                    char c = s.charAt(k);
                    if (c < '0' || c > '9') { num = false; break; }
                }
                if (num) {
                    current = parseIntSafe(s.substring(0, dot), current);
                    break;
                }
            }
        }
        int remaining = verses.length - current;
        if (remaining < 0) remaining = 0;
        return current + "/" + remaining;
    }

    private int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    protected void keyPressed(int keyCode) {
        handleKey(keyCode);
    }

    protected void keyRepeated(int keyCode) {
        handleKey(keyCode);
    }

    private void handleKey(int keyCode) {
        int action = 0;
        try { action = getGameAction(keyCode); } catch (Exception e) { action = 0; }
        if (action == UP || keyCode == KEY_NUM2) {
            scrollUp();
        } else if (action == DOWN || keyCode == KEY_NUM8) {
            scrollDown();
        } else if (action == LEFT || keyCode == KEY_NUM4) {
            midlet.prevChapter();
        } else if (action == RIGHT || keyCode == KEY_NUM6) {
            midlet.nextChapter();
        } else if (action == FIRE || keyCode == KEY_NUM5) {
            midlet.showReaderMenu();
        } else if (keyCode == KEY_NUM1) {
            topLine = 0;
            clampTop();
            repaint();
        } else if (keyCode == KEY_NUM7) {
            midlet.showSettings();
        } else if (keyCode == KEY_STAR) {
            midlet.cycleFontSize();
        } else if (keyCode == KEY_POUND) {
            midlet.cycleTheme();
        } else {
            // ignore
        }
    }

    private void scrollUp() {
        if (midlet.scrollMode == 0) {
            topLine -= visibleLines() - 1;
        } else {
            topLine -= 1;
        }
        clampTop();
        repaint();
    }

    private void scrollDown() {
        if (midlet.scrollMode == 0) {
            topLine += visibleLines() - 1;
        } else {
            topLine += 1;
        }
        clampTop();
        repaint();
    }

    protected void sizeChanged(int w, int h) {
        rewrap();
        repaint();
    }

    public void jumpToVerse(int verseIndex) {
        if (verses == null || lines == null) return;
        if (verseIndex < 0) verseIndex = 0;
        if (verseIndex >= verses.length) verseIndex = verses.length - 1;
        String needle = (verseIndex + 1) + ". ";
        for (int i = 0; i < totalLines; i++) {
            String s = lines[i];
            if (s != null && s.startsWith(needle)) {
                topLine = i;
                clampTop();
                repaint();
                return;
            }
        }
    }
}
