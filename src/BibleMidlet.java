import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.AlertType;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.TextField;
import javax.microedition.midlet.MIDlet;
import javax.microedition.rms.RecordEnumeration;
import javax.microedition.rms.RecordStore;

public class BibleMidlet extends MIDlet implements CommandListener {
    private Display display;
    private SelectionCanvas bookScreen;
    private SelectionCanvas chapterScreen;
    private SelectionCanvas menuScreen;
    private SettingsCanvas settingsScreen;
    private AboutCanvas aboutScreen;
    private ReaderCanvas reader;
    private TextBox verseBox;

    private String[] bookNames;
    private String[] bookAbbrevs;
    private int[] chapterCounts;
    private String[] currentVerses;
    private int loadedBook = -1;
    private int loadedChapter = -1;
    private volatile int loadId = 0;

    int currentBook = 0;
    int currentChapter = 0;

    // settings defaults
    int fontSize = 1;   // 0=small,1=medium,2=large
    int fontStyle = 0;  // 0=plain,1=bold
    int fontFace = 1;   // 0=system,1=proportional,2=monospace
    int theme = 1;      // 0=day,1=night,2=sepia
    int scrollMode = 1; // 0=page,1=line

    private Command exitCmd = new Command("Exit", Command.EXIT, 2);
    private Command backCmd = new Command("Back", Command.BACK, 1);
    private Command openCmd = new Command("Open", Command.OK, 1);
    private Command settingsCmd = new Command("Settings", Command.SCREEN, 4);
    private Command menuCmd = new Command("Menu", Command.OK, 1);
    private Command aboutCmd = new Command("About", Command.SCREEN, 7);
    private Command okCmd = new Command("OK", Command.OK, 1);
    private Command saveCmd = new Command("Save", Command.OK, 1);


    public BibleMidlet() {
        display = Display.getDisplay(this);
    }

    protected void startApp() {
        if (bookNames != null) return;
        try {
            loadIndex();
            loadSettings();
            loadState();
            showBooks();
        } catch (Exception e) {
            showError("Failed to load: " + e.getMessage());
        }
    }

    protected void pauseApp() { }

    protected void destroyApp(boolean unconditional) {
        saveState();
    }

    private void loadIndex() throws IOException {
        InputStream is = getClass().getResourceAsStream("/b/index.txt");
        if (is == null) throw new IOException("Missing: /b/index.txt");
        VectorLike lines = new VectorLike();
        try {
            InputStreamReader r = new InputStreamReader(is, "UTF-8");
            StringBuffer sb = new StringBuffer(32);
            char[] buf = new char[256];
            int n;
            while ((n = r.read(buf)) > 0) {
                for (int i = 0; i < n; i++) {
                    char ch = buf[i];
                    if (ch == '\n') {
                        String line = sb.toString();
                        if (line.length() > 0 && line.charAt(line.length() - 1) == '\r') {
                            line = line.substring(0, line.length() - 1);
                        }
                        if (line.length() > 0) lines.add(line);
                        sb.setLength(0);
                    } else {
                        sb.append(ch);
                    }
                }
            }
            if (sb.length() > 0) {
                String line = sb.toString();
                if (line.length() > 0 && line.charAt(line.length() - 1) == '\r') {
                    line = line.substring(0, line.length() - 1);
                }
                if (line.length() > 0) lines.add(line);
            }
        } finally {
            try { is.close(); } catch (Exception e) { }
        }
        bookNames = new String[lines.size()];
        bookAbbrevs = new String[lines.size()];
        chapterCounts = new int[lines.size()];
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.elementAt(i);
            int p1 = line.indexOf('|');
            int p2 = line.indexOf('|', p1 + 1);
            if (p1 < 0 || p2 < 0) {
                bookNames[i] = line;
                bookAbbrevs[i] = "";
                chapterCounts[i] = 1;
            } else {
                bookNames[i] = line.substring(0, p1);
                bookAbbrevs[i] = line.substring(p1 + 1, p2);
                chapterCounts[i] = parseInt(line.substring(p2 + 1), 1);
            }
        }
    }

    private void showBooks() {
        if (bookScreen == null) {
            bookScreen = new SelectionCanvas(this, SelectionCanvas.MODE_BOOKS);
            bookScreen.addCommand(openCmd);
            bookScreen.addCommand(settingsCmd);
            bookScreen.addCommand(aboutCmd);
            bookScreen.addCommand(exitCmd);
            bookScreen.setCommandListener(this);
        }
        String[] items = new String[bookNames.length];
        for (int i = 0; i < bookNames.length; i++) {
            items[i] = bookNames[i] + "  (" + chapterCounts[i] + ")";
        }
        bookScreen.applyTheme();
        bookScreen.setData("Chichewa Bible", items, currentBook);
        display.setCurrent(bookScreen);
    }

    private void showChapters() {
        String title = bookNames[currentBook];
        if (chapterScreen == null) {
            chapterScreen = new SelectionCanvas(this, SelectionCanvas.MODE_CHAPTERS);
            chapterScreen.addCommand(openCmd);
            chapterScreen.addCommand(settingsCmd);
            chapterScreen.addCommand(aboutCmd);
            chapterScreen.addCommand(backCmd);
            chapterScreen.setCommandListener(this);
        }
        int count = chapterCounts[currentBook];
        String[] items = new String[count];
        for (int i = 0; i < count; i++) {
            items[i] = "Chapter " + (i + 1);
        }
        chapterScreen.applyTheme();
        chapterScreen.setData(title, items, currentChapter);
        display.setCurrent(chapterScreen);
    }

    private void showChapter() {
        final int book = currentBook;
        final int chapter = currentChapter;
        final int req = ++loadId;
        if (reader == null) {
            reader = new ReaderCanvas(this);
            reader.addCommand(menuCmd);
            reader.addCommand(backCmd);
            reader.setCommandListener(this);
        }
        reader.applySettings();
        final String title = bookNames[book] + " " + (chapter + 1);
        if (currentVerses != null && loadedBook == book && loadedChapter == chapter) {
            reader.setContent(title, currentVerses);
            display.setCurrent(reader);
            saveState();
            return;
        }
        reader.setLoading(title);
        display.setCurrent(reader);
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    String[] verses = readVersesResource("/b/" + book + "/" + chapter + ".txt");
                    if (req != loadId) return;
                    currentVerses = verses;
                    loadedBook = book;
                    loadedChapter = chapter;
                    final String[] v = verses;
                    Display d = display;
                    if (d != null) {
                        d.callSerially(new Runnable() {
                            public void run() {
                                if (req != loadId) return;
                                reader.setContent(title, v);
                            }
                        });
                    } else {
                        reader.setContent(title, v);
                    }
                    saveState();
                } catch (Exception e) {
                    if (req != loadId) return;
                    showError("Cannot open chapter: " + e.getMessage());
                }
            }
        });
        t.start();
    }


    private Displayable settingsReturn;

    void showSettings() {
        settingsReturn = display.getCurrent();
        if (settingsScreen == null) {
            settingsScreen = new SettingsCanvas(this);
            settingsScreen.addCommand(saveCmd);
            settingsScreen.addCommand(backCmd);
            settingsScreen.setCommandListener(this);
        }
        settingsScreen.applyTheme();
        display.setCurrent(settingsScreen);
    }

    private Displayable aboutReturn;
    void showAbout() {
        aboutReturn = display.getCurrent();
        if (aboutScreen == null) {
            aboutScreen = new AboutCanvas(this);
            aboutScreen.addCommand(backCmd);
            aboutScreen.setCommandListener(this);
        }
        aboutScreen.applyTheme();
        display.setCurrent(aboutScreen);
    }


    void showReaderMenu() {
        if (menuScreen == null) {
            menuScreen = new SelectionCanvas(this, SelectionCanvas.MODE_MENU);
            menuScreen.addCommand(openCmd);
            menuScreen.addCommand(backCmd);
            menuScreen.setCommandListener(this);
        }
        String[] items = new String[] { "Chapters", "Go to verse", "Books", "Settings", "About", "Exit" };
        menuScreen.applyTheme();
        menuScreen.setData("Menu", items, 0);
        display.setCurrent(menuScreen);
    }

    void showGotoVerse() {
        int max = (currentVerses == null) ? 1 : currentVerses.length;
        verseBox = new TextBox("Go to verse (1-" + max + ")", "", 6, TextField.NUMERIC);
        verseBox.addCommand(okCmd);
        verseBox.addCommand(backCmd);
        verseBox.setCommandListener(this);
        display.setCurrent(verseBox);
    }

    void bookSelected(int index) {
        if (index < 0 || index >= bookNames.length) return;
        currentBook = index;
        if (currentChapter >= chapterCounts[currentBook]) currentChapter = 0;
        showChapters();
    }

    void chapterSelected(int index) {
        if (index < 0 || index >= chapterCounts[currentBook]) return;
        currentChapter = index;
        showChapter();
    }

    void menuSelected(int index) {
        if (index == 0) showChapters();
        else if (index == 1) showGotoVerse();
        else if (index == 2) showBooks();
        else if (index == 3) showSettings();
        else if (index == 4) showAbout();
        else if (index == 5) { saveState(); notifyDestroyed(); }
    }

    public void commandAction(Command c, Displayable d) {
        if (d == bookScreen) {
            if (c == openCmd) {
                bookSelected(bookScreen.getSelected());
            } else if (c == settingsCmd) {
                showSettings();
            } else if (c == aboutCmd) {
                showAbout();
            } else if (c == exitCmd) {
                saveState();
                notifyDestroyed();
            }
        } else if (d == chapterScreen) {
            if (c == openCmd) {
                chapterSelected(chapterScreen.getSelected());
            } else if (c == settingsCmd) {
                showSettings();
            } else if (c == aboutCmd) {
                showAbout();
            } else if (c == backCmd) {
                showBooks();
            }
        } else if (d == reader) {
            if (c == backCmd) {
                showChapters();
            } else if (c == menuCmd) {
                showReaderMenu();
            }
        } else if (d == menuScreen) {
            if (c == openCmd) {
                menuSelected(menuScreen.getSelected());
            } else if (c == backCmd) {
                display.setCurrent(reader);
            }
        } else if (d == verseBox) {
            if (c == okCmd) {
                int v = parseInt(verseBox.getString().trim(), 1) - 1;
                if (reader != null) {
                    display.setCurrent(reader);
                    reader.jumpToVerse(v);
                } else {
                    showChapter();
                }
            } else if (c == backCmd) {
                display.setCurrent(reader);
            }
        } else if (d == aboutScreen) {
            if (c == backCmd) {
                if (aboutReturn != null) display.setCurrent(aboutReturn);
                else if (reader != null) display.setCurrent(reader);
                else showBooks();
            }
        } else if (d == settingsScreen) {
            if (c == saveCmd) {
                saveSettingsFromCanvas();
            } else if (c == backCmd) {
                if (settingsReturn != null) display.setCurrent(settingsReturn);
                else if (reader != null) display.setCurrent(reader);
                else showBooks();
            }
        }
    }

    void prevChapter() {
        if (currentChapter > 0) {
            currentChapter--;
            showChapter();
            return;
        }
        if (currentBook > 0) {
            currentBook--;
            currentChapter = chapterCounts[currentBook] - 1;
            showChapter();
        }
    }

    void nextChapter() {
        if (currentChapter < chapterCounts[currentBook] - 1) {
            currentChapter++;
            showChapter();
            return;
        }
        if (currentBook < bookNames.length - 1) {
            currentBook++;
            currentChapter = 0;
            showChapter();
        }
    }


    void cycleFontSize() {
        fontSize++;
        if (fontSize > 2) fontSize = 0;
        saveSettings();
        if (reader != null) reader.applySettings();
    }

    void applyThemeEverywhere() {
        if (reader != null) reader.applySettings();
        if (bookScreen != null) bookScreen.applyTheme();
        if (chapterScreen != null) chapterScreen.applyTheme();
        if (menuScreen != null) menuScreen.applyTheme();
        if (settingsScreen != null) settingsScreen.applyTheme();
        if (aboutScreen != null) aboutScreen.applyTheme();
    }

    void saveSettingsFromCanvas() {
        saveSettings();
        applyThemeEverywhere();
        if (settingsReturn != null) display.setCurrent(settingsReturn);
        else if (reader != null) display.setCurrent(reader);
        else showBooks();
    }

    void cycleTheme() {
        theme++;
        if (theme > 2) theme = 0;
        saveSettings();
        applyThemeEverywhere();
    }

    private String readResource(String path) throws IOException {
        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) throw new IOException("Missing: " + path);
        try {
            InputStreamReader r = new InputStreamReader(is, "UTF-8");
            StringBuffer sb = new StringBuffer(1024);
            char[] buf = new char[1024];
            int n;
            while ((n = r.read(buf)) > 0) {
                sb.append(buf, 0, n);
            }
            return sb.toString();
        } finally {
            try { is.close(); } catch (Exception e) { }
        }
    }

    private String[] readVersesResource(String path) throws IOException {
        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) throw new IOException("Missing: " + path);
        VectorLike v = new VectorLike();
        try {
            InputStreamReader r = new InputStreamReader(is, "UTF-8");
            StringBuffer sb = new StringBuffer(64);
            char[] buf = new char[512];
            int n;
            while ((n = r.read(buf)) > 0) {
                for (int i = 0; i < n; i++) {
                    char ch = buf[i];
                    if (ch == '\n') {
                        String line = sb.toString();
                        if (line.length() > 0 && line.charAt(line.length() - 1) == '\r') {
                            line = line.substring(0, line.length() - 1);
                        }
                        if (line.length() > 0) v.add(line);
                        sb.setLength(0);
                    } else {
                        sb.append(ch);
                    }
                }
            }
            if (sb.length() > 0) {
                String line = sb.toString();
                if (line.length() > 0 && line.charAt(line.length() - 1) == '\r') {
                    line = line.substring(0, line.length() - 1);
                }
                if (line.length() > 0) v.add(line);
            }
        } finally {
            try { is.close(); } catch (Exception e) { }
        }
        String[] out = new String[v.size()];
        for (int i = 0; i < v.size(); i++) out[i] = v.elementAt(i);
        return out;
    }

    private VectorLike splitLines(String s) {
        VectorLike v = new VectorLike();
        if (s == null) return v;
        int start = 0;
        int len = s.length();
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c == '\n') {
                int end = i;
                if (end > start && s.charAt(end - 1) == '\r') end--;
                v.add(s.substring(start, end));
                start = i + 1;
            }
        }
        if (start <= len) {
            String last = s.substring(start);
            if (last.length() > 0) v.add(last);
        }
        return v;
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    private void loadState() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore("bible", true);
            if (rs.getNumRecords() >= 2) {
                RecordEnumeration re = rs.enumerateRecords(null, null, false);
                int idx = 0;
                int b = 0;
                int cv = 0;
                while (re.hasNextElement() && idx < 2) {
                    int id = re.nextRecordId();
                    byte[] data = rs.getRecord(id);
                    String val = new String(data);
                    if (idx == 0) b = parseInt(val, 0);
                    if (idx == 1) cv = parseInt(val, 0);
                    idx++;
                }
                try { re.destroy(); } catch (Exception e) { }
                currentBook = b;
                currentChapter = cv;
            }
        } catch (Exception e) {
            currentBook = 0;
            currentChapter = 0;
        } finally {
            if (rs != null) { try { rs.closeRecordStore(); } catch (Exception e) { } }
        }
        if (bookNames == null) return;
        if (currentBook < 0 || currentBook >= bookNames.length) currentBook = 0;
        if (currentChapter < 0 || currentChapter >= chapterCounts[currentBook]) currentChapter = 0;
    }

    private void saveState() {
        if (bookNames == null) return;
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore("bible", true);
            byte[] b = String.valueOf(currentBook).getBytes();
            byte[] c = String.valueOf(currentChapter).getBytes();
            if (rs.getNumRecords() >= 2) {
                RecordEnumeration re = rs.enumerateRecords(null, null, false);
                int idx = 0;
                while (re.hasNextElement() && idx < 2) {
                    int id = re.nextRecordId();
                    if (idx == 0) rs.setRecord(id, b, 0, b.length);
                    else rs.setRecord(id, c, 0, c.length);
                    idx++;
                }
                try { re.destroy(); } catch (Exception e) { }
            } else {
                while (rs.getNumRecords() > 0) {
                    RecordEnumeration re = rs.enumerateRecords(null, null, false);
                    if (re.hasNextElement()) {
                        int id = re.nextRecordId();
                        try { re.destroy(); } catch (Exception ex) { }
                        rs.deleteRecord(id);
                    } else {
                        try { re.destroy(); } catch (Exception ex) { }
                        break;
                    }
                }
                rs.addRecord(b, 0, b.length);
                rs.addRecord(c, 0, c.length);
            }
        } catch (Exception e) {
        } finally {
            if (rs != null) { try { rs.closeRecordStore(); } catch (Exception e) { } }
        }
    }

    private void loadSettings() {
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore("bsettings", true);
            if (rs.getNumRecords() > 0) {
                RecordEnumeration re = rs.enumerateRecords(null, null, false);
                if (re.hasNextElement()) {
                    byte[] d = rs.getRecord(re.nextRecordId());
                    String s = new String(d);
                    String[] p = splitToArray(s, ',');
                    if (p.length > 0) fontSize = clamp(parseInt(p[0], 1), 0, 2);
                    if (p.length > 1) fontStyle = clamp(parseInt(p[1], 0), 0, 1);
                    if (p.length > 2) fontFace = clamp(parseInt(p[2], 1), 0, 2);
                    if (p.length > 3) theme = clamp(parseInt(p[3], 1), 0, 2);
                    if (p.length > 4) scrollMode = clamp(parseInt(p[4], 1), 0, 1);
                }
                try { re.destroy(); } catch (Exception e) { }
            }
        } catch (Exception e) {
        } finally {
            if (rs != null) { try { rs.closeRecordStore(); } catch (Exception e) { } }
        }
    }

    private void saveSettings() {
        try { RecordStore.deleteRecordStore("bsettings"); } catch (Exception e) { }
        RecordStore rs = null;
        try {
            rs = RecordStore.openRecordStore("bsettings", true);
            String s = fontSize + "," + fontStyle + "," + fontFace + "," + theme + "," + scrollMode;
            byte[] b = s.getBytes();
            rs.addRecord(b, 0, b.length);
        } catch (Exception e) {
        } finally {
            if (rs != null) { try { rs.closeRecordStore(); } catch (Exception e) { } }
        }
    }

    private String[] splitToArray(String s, char sep) {
        int count = 1;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == sep) count++;
        String[] out = new String[count];
        int idx = 0;
        int start = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == sep) {
                out[idx++] = s.substring(start, i);
                start = i + 1;
            }
        }
        out[idx] = s.substring(start);
        return out;
    }

    private int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    private void showError(String msg) {
        Alert a = new Alert("Error", msg, null, AlertType.ERROR);
        a.setTimeout(Alert.FOREVER);
        if (bookScreen != null) display.setCurrent(a, bookScreen);
        else display.setCurrent(a);
    }
}
