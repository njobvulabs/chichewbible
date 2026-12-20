import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

public class SettingsCanvas extends Canvas {
    private BibleMidlet midlet;
    private int selected = 0;

    private Font titleFont;
    private Font labelFont;
    private Font valueFont;
    private Font smallFont;
    private int rowH;

    private int bg;
    private int text;
    private int subtext;
    private int headerBg;
    private int headerFg;
    private int rowBg;
    private int rowSelBg;
    private int rowSelFg;
    private int lineColor;
    private int accent;

    private static final String[] LABELS = new String[] {
        "Font size",
        "Font style",
        "Font face",
        "Theme",
        "Scrolling"
    };

    private static final String[][] VALUES = new String[][] {
        new String[] {"Small", "Medium", "Large"},
        new String[] {"Plain", "Bold"},
        new String[] {"System", "Proportional", "Monospace"},
        new String[] {"Day", "Night", "Sepia"},
        new String[] {"Page", "Line"}
    };

    public SettingsCanvas(BibleMidlet midlet) {
        this.midlet = midlet;
        setFullScreenMode(false);
        applyTheme();
    }

    public void applyTheme() {
        if (midlet.theme == 1) {
            bg = 0x111111; text = 0xF0F0F0; subtext = 0xB8B8B8;
            headerBg = 0x2A2A2A; headerFg = 0xFFFFFF; rowBg = 0x1B1B1B; rowSelBg = 0x3A6EA5; rowSelFg = 0xFFFFFF; lineColor = 0x333333; accent = 0x6FA8DC;
        } else if (midlet.theme == 2) {
            bg = 0xF6ECD8; text = 0x3A2A18; subtext = 0x6A5A48;
            headerBg = 0xE6D8B8; headerFg = 0x3A2A18; rowBg = 0xFBF4E6; rowSelBg = 0xC9A86A; rowSelFg = 0x2A1A10; lineColor = 0xD8C9A8; accent = 0x8A5A2B;
        } else {
            bg = 0xF7F7F7; text = 0x1A1A1A; subtext = 0x666666;
            headerBg = 0x2F5D8A; headerFg = 0xFFFFFF; rowBg = 0xFFFFFF; rowSelBg = 0xD9E8F6; rowSelFg = 0x102030; lineColor = 0xDCDCDC; accent = 0x2F5D8A;
        }
        titleFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
        labelFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);
        valueFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_SMALL);
        smallFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        rowH = labelFont.getHeight() + 14;
        if (rowH < 28) rowH = 28;
        repaint();
    }

    private int headerH() { return titleFont.getHeight() + 10; }

    private int getValueIndex(int idx) {
        if (idx == 0) return midlet.fontSize;
        if (idx == 1) return midlet.fontStyle;
        if (idx == 2) return midlet.fontFace;
        if (idx == 3) return midlet.theme;
        return midlet.scrollMode;
    }

    private void setValueIndex(int idx, int val) {
        if (idx == 0) midlet.fontSize = clamp(val, 0, 2);
        else if (idx == 1) midlet.fontStyle = clamp(val, 0, 1);
        else if (idx == 2) midlet.fontFace = clamp(val, 0, 2);
        else if (idx == 3) midlet.theme = clamp(val, 0, 2);
        else midlet.scrollMode = clamp(val, 0, 1);
    }

    private int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        g.setColor(bg);
        g.fillRect(0, 0, w, h);

        int hh = headerH();
        g.setColor(headerBg);
        g.fillRect(0, 0, w, hh);
        g.setColor(headerFg);
        g.setFont(titleFont);
        g.drawString("Settings", 6, hh / 2, Graphics.LEFT | Graphics.BASELINE);
        g.setFont(smallFont);
        g.drawString("OK save", w - 6, hh / 2, Graphics.RIGHT | Graphics.BASELINE);

        int y = hh + 8;
        for (int i = 0; i < LABELS.length; i++) {
            boolean sel = (i == selected);
            int x = 6;
            int rw = w - 12;
            g.setColor(sel ? rowSelBg : rowBg);
            g.fillRoundRect(x, y, rw, rowH - 2, 8, 8);
            g.setColor(lineColor);
            g.drawRoundRect(x, y, rw, rowH - 2, 8, 8);

            g.setFont(labelFont);
            g.setColor(sel ? rowSelFg : text);
            g.drawString(LABELS[i], x + 8, y + (rowH / 2) - 1, Graphics.LEFT | Graphics.BASELINE);

            String val = VALUES[i][getValueIndex(i)];
            g.setFont(valueFont);
            g.setColor(sel ? rowSelFg : accent);
            g.drawString("< " + val + " >", x + rw - 8, y + (rowH / 2) - 1, Graphics.RIGHT | Graphics.BASELINE);
            y += rowH + 2;
        }

        g.setColor(subtext);
        g.setFont(smallFont);
        g.drawString("2/8 move  4/6 change  5/OK save  Back cancel", 6, h - 4, Graphics.LEFT | Graphics.BOTTOM);
    }

    protected void keyPressed(int keyCode) { handleKey(keyCode); }
    protected void keyRepeated(int keyCode) { handleKey(keyCode); }

    private void handleKey(int keyCode) {
        int action = 0;
        try { action = getGameAction(keyCode); } catch (Exception e) { action = 0; }
        if (action == UP || keyCode == KEY_NUM2) {
            selected--;
            if (selected < 0) selected = LABELS.length - 1;
            repaint();
        } else if (action == DOWN || keyCode == KEY_NUM8) {
            selected++;
            if (selected >= LABELS.length) selected = 0;
            repaint();
        } else if (action == LEFT || keyCode == KEY_NUM4) {
            change(-1);
        } else if (action == RIGHT || keyCode == KEY_NUM6) {
            change(1);
        } else if (action == FIRE || keyCode == KEY_NUM5) {
            midlet.saveSettingsFromCanvas();
        } else if (keyCode == KEY_STAR) {
            midlet.fontSize++;
            if (midlet.fontSize > 2) midlet.fontSize = 0;
            midlet.applyThemeEverywhere();
            repaint();
        } else if (keyCode == KEY_POUND) {
            midlet.theme++;
            if (midlet.theme > 2) midlet.theme = 0;
            midlet.applyThemeEverywhere();
            repaint();
        }
    }

    private void change(int dir) {
        int max = VALUES[selected].length - 1;
        int v = getValueIndex(selected) + dir;
        if (v < 0) v = max;
        if (v > max) v = 0;
        setValueIndex(selected, v);
        if (selected == 3) {
            midlet.applyThemeEverywhere();
        }
        repaint();
    }
}
