import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

public class AboutCanvas extends Canvas {
    private BibleMidlet midlet;
    private String[] lines;
    private int top = 0;

    private Font titleFont;
    private Font bodyFont;
    private Font smallFont;
    private int lineH;

    private int bg;
    private int text;
    private int subtext;
    private int headerBg;
    private int headerFg;
    private int cardBg;
    private int lineColor;
    private int accent;

    public AboutCanvas(BibleMidlet midlet) {
        this.midlet = midlet;
        setFullScreenMode(false);
        buildText();
        applyTheme();
    }

    private void buildText() {
        lines = new String[] {
            "Chichewa Bible",
            "",
            "A simple and fast Bible reader",
            "for J2ME phones.",
            "",
            "Developed by",
            "Alfred Njobvu",
            "",
            "Edition",
            "Tecno T455 (CLDC 1.1 / MIDP 2.0)",
            "",
            "Controls",
            "2/8 Scroll   4/6 Chapter",
            "5 Menu       7 Settings",
            "* Font size  # Theme"
        };
    }

    public void applyTheme() {
        if (midlet.theme == 1) {
            bg = 0x111111; text = 0xF0F0F0; subtext = 0xB8B8B8;
            headerBg = 0x2A2A2A; headerFg = 0xFFFFFF; cardBg = 0x1C1C1C; lineColor = 0x333333; accent = 0x6FA8DC;
        } else if (midlet.theme == 2) {
            bg = 0xF6ECD8; text = 0x3A2A18; subtext = 0x6A5A48;
            headerBg = 0xE6D8B8; headerFg = 0x3A2A18; cardBg = 0xFBF4E6; lineColor = 0xD8C9A8; accent = 0x8A5A2B;
        } else {
            bg = 0xF7F7F7; text = 0x1A1A1A; subtext = 0x666666;
            headerBg = 0x2F5D8A; headerFg = 0xFFFFFF; cardBg = 0xFFFFFF; lineColor = 0xDCDCDC; accent = 0x2F5D8A;
        }
        titleFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
        bodyFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);
        smallFont = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        lineH = bodyFont.getHeight() + 4;
        repaint();
    }

    private int headerH() {
        return titleFont.getHeight() + 10;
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
        g.drawString("About", 6, hh / 2, Graphics.LEFT | Graphics.BASELINE);
        g.setFont(smallFont);
        g.drawString("Chichewa Bible", w - 6, hh / 2, Graphics.RIGHT | Graphics.BASELINE);

        int cardX = 6;
        int cardY = hh + 8;
        int cardW = w - 12;
        int cardH = h - cardY - 8;
        if (cardH < 40) cardH = 40;
        g.setColor(cardBg);
        g.fillRoundRect(cardX, cardY, cardW, cardH, 10, 10);
        g.setColor(lineColor);
        g.drawRoundRect(cardX, cardY, cardW, cardH, 10, 10);

        int y = cardY + 10 - top;
        for (int i = 0; i < lines.length; i++) {
            String s = lines[i];
            if (s == null) s = "";
            if (y > cardY + cardH) break;
            if (y + lineH >= cardY + 4) {
                if (i == 0 || i == 6) {
                    g.setColor(accent);
                    g.setFont(titleFont);
                    g.drawString(s, cardX + 10, y, Graphics.TOP | Graphics.LEFT);
                    y += titleFont.getHeight() + 6;
                    continue;
                } else if (s.length() == 0) {
                    y += 6;
                    continue;
                } else if (s.startsWith("Developed") || s.startsWith("Edition") || s.startsWith("Controls") || s.startsWith("A simple")) {
                    g.setColor(subtext);
                } else {
                    g.setColor(text);
                }
                g.setFont(bodyFont);
                g.drawString(s, cardX + 10, y, Graphics.TOP | Graphics.LEFT);
            }
            y += lineH;
        }

        // small hint
        g.setColor(subtext);
        g.setFont(smallFont);
        g.drawString("Back: close", 10, h - 4, Graphics.LEFT | Graphics.BOTTOM);
    }

    protected void keyPressed(int keyCode) { handleKey(keyCode); }
    protected void keyRepeated(int keyCode) { handleKey(keyCode); }

    private void handleKey(int keyCode) {
        int action = 0;
        try { action = getGameAction(keyCode); } catch (Exception e) { action = 0; }
        if (action == UP || keyCode == KEY_NUM2) {
            top -= lineH;
            if (top < 0) top = 0;
            repaint();
        } else if (action == DOWN || keyCode == KEY_NUM8) {
            top += lineH;
            int max = (lines.length * lineH) - 40;
            if (max < 0) max = 0;
            if (top > max) top = max;
            repaint();
        } else if (keyCode == KEY_STAR) {
            midlet.cycleTheme();
            applyTheme();
        }
    }
}
