import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

public class SelectionCanvas extends Canvas {
    static final int MODE_BOOKS = 0;
    static final int MODE_CHAPTERS = 1;
    static final int MODE_MENU = 2;

    private BibleMidlet midlet;
    private int mode;
    private String title = "";
    private String[] items;
    private int selected = 0;
    private int top = 0;

    private Font titleFont;
    private Font itemFont;
    private Font smallFont;
    private int itemH;

    private int bg;
    private int text;
    private int subtext;
    private int headerBg;
    private int headerFg;
    private int selBg;
    private int selFg;
    private int lineColor;

    public SelectionCanvas(BibleMidlet midlet, int mode) {
        this.midlet = midlet;
        this.mode = mode;
        setFullScreenMode(false);
        applyTheme();
    }

    public void applyTheme() {
        if (midlet.theme == 1) {
            bg = 0x111111;
            text = 0xF0F0F0;
            subtext = 0xB0B0B0;
            headerBg = 0x2A2A2A;
            headerFg = 0xFFFFFF;
            selBg = 0x3A6EA5;
            selFg = 0xFFFFFF;
            lineColor = 0x333333;
        } else if (midlet.theme == 2) {
            bg = 0xF6ECD8;
            text = 0x3A2A18;
            subtext = 0x6A5A48;
            headerBg = 0xE6D8B8;
            headerFg = 0x3A2A18;
            selBg = 0xC9A86A;
            selFg = 0x2A1A10;
            lineColor = 0xD8C9A8;
        } else {
            bg = 0xF7F7F7;
            text = 0x1A1A1A;
            subtext = 0x666666;
            headerBg = 0x2F5D8A;
            headerFg = 0xFFFFFF;
            selBg = 0xD9E8F6;
            selFg = 0x102030;
            lineColor = 0xDCDCDC;
        }
        titleFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
        itemFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);
        smallFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        itemH = itemFont.getHeight() + 10;
        if (itemH < 22) itemH = 22;
        repaint();
    }

    public void setData(String title, String[] items, int selectedIndex) {
        this.title = title;
        this.items = items;
        this.selected = selectedIndex;
        if (this.selected < 0) this.selected = 0;
        if (items != null && this.selected >= items.length) this.selected = items.length - 1;
        ensureVisible();
        repaint();
    }

    public int getSelected() {
        return selected;
    }

    public void setSelected(int idx) {
        selected = idx;
        ensureVisible();
        repaint();
    }

    private int headerH() {
        return titleFont.getHeight() + 10;
    }

    private int visibleCount() {
        int h = getHeight() - headerH() - 4;
        int c = h / itemH;
        if (c < 1) c = 1;
        return c;
    }

    private void ensureVisible() {
        if (items == null || items.length == 0) {
            top = 0;
            selected = 0;
            return;
        }
        if (selected < 0) selected = 0;
        if (selected >= items.length) selected = items.length - 1;
        int vis = visibleCount();
        if (selected < top) top = selected;
        if (selected >= top + vis) top = selected - vis + 1;
        int maxTop = items.length - vis;
        if (maxTop < 0) maxTop = 0;
        if (top > maxTop) top = maxTop;
        if (top < 0) top = 0;
    }

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        g.setColor(bg);
        g.fillRect(0, 0, w, h);

        // header
        int hh = headerH();
        g.setColor(headerBg);
        g.fillRect(0, 0, w, hh);
        g.setColor(headerFg);
        g.setFont(titleFont);
        g.drawString(title, 6, hh / 2, Graphics.LEFT | Graphics.BASELINE);

        String pos = "";
        if (items != null && items.length > 0) {
            pos = (selected + 1) + "/" + items.length;
        }
        g.setFont(smallFont);
        g.drawString(pos, w - 6, hh / 2, Graphics.RIGHT | Graphics.BASELINE);

        if (items == null || items.length == 0) return;

        int vis = visibleCount();
        int y = hh + 2;
        for (int i = 0; i < vis; i++) {
            int idx = top + i;
            if (idx >= items.length) break;
            boolean sel = (idx == selected);
            if (sel) {
                g.setColor(selBg);
                g.fillRoundRect(4, y, w - 8, itemH - 2, 8, 8);
                g.setColor(selFg);
            } else {
                g.setColor(lineColor);
                g.drawLine(8, y + itemH - 2, w - 8, y + itemH - 2);
                g.setColor(text);
            }
            g.setFont(itemFont);
            String label = items[idx];
            if (label == null) label = "";
            label = fitText(label, w - 24, itemFont);
            g.drawString(label, 10, y + (itemH / 2) - 1, Graphics.LEFT | Graphics.BASELINE);

            // small arrow for selected
            if (sel) {
                g.setFont(smallFont);
                g.drawString(">", w - 12, y + (itemH / 2) - 1, Graphics.RIGHT | Graphics.BASELINE);
            }
            y += itemH;
        }

        // scrollbar
        if (items.length > vis) {
            int trackX = w - 3;
            int trackY = hh + 4;
            int trackH = h - trackY - 4;
            g.setColor(lineColor);
            g.fillRect(trackX, trackY, 2, trackH);
            int knobH = trackH * vis / items.length;
            if (knobH < 10) knobH = 10;
            int maxTop = items.length - vis;
            int knobY = trackY;
            if (maxTop > 0) knobY = trackY + ((trackH - knobH) * top / maxTop);
            g.setColor(headerBg);
            g.fillRect(trackX - 1, knobY, 3, knobH);
        }
    }

    private String fitText(String s, int maxW, Font f) {
        if (f.stringWidth(s) <= maxW) return s;
        String dots = "...";
        int dotsW = f.stringWidth(dots);
        int len = s.length();
        while (len > 0 && f.substringWidth(s, 0, len) + dotsW > maxW) {
            len--;
        }
        if (len <= 0) return dots;
        return s.substring(0, len) + dots;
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
        int vis = visibleCount();
        if (action == UP || keyCode == KEY_NUM2) {
            move(-1);
        } else if (action == DOWN || keyCode == KEY_NUM8) {
            move(1);
        } else if (action == LEFT || keyCode == KEY_NUM4) {
            move(-vis);
        } else if (action == RIGHT || keyCode == KEY_NUM6) {
            move(vis);
        } else if (action == FIRE || keyCode == KEY_NUM5) {
            fire();
        } else if (keyCode == KEY_NUM1) {
            selected = 0;
            ensureVisible();
            repaint();
        } else if (keyCode == KEY_NUM7) {
            selected = (items == null || items.length == 0) ? 0 : items.length - 1;
            ensureVisible();
            repaint();
        } else if (keyCode == KEY_STAR) {
            midlet.cycleTheme();
            applyTheme();
        }
    }

    private void move(int delta) {
        if (items == null || items.length == 0) return;
        selected += delta;
        if (selected < 0) selected = 0;
        if (selected >= items.length) selected = items.length - 1;
        ensureVisible();
        repaint();
    }

    private void fire() {
        if (items == null || items.length == 0) return;
        if (mode == MODE_BOOKS) midlet.bookSelected(selected);
        else if (mode == MODE_CHAPTERS) midlet.chapterSelected(selected);
        else if (mode == MODE_MENU) midlet.menuSelected(selected);
    }

    protected void sizeChanged(int w, int h) {
        ensureVisible();
        repaint();
    }
}
