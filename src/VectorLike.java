public class VectorLike {
    private String[] items = new String[16];
    private int count = 0;

    public void add(String s) {
        if (count == items.length) {
            String[] n = new String[items.length * 2];
            for (int i = 0; i < items.length; i++) n[i] = items[i];
            items = n;
        }
        items[count++] = s;
    }

    public String elementAt(int i) {
        return items[i];
    }

    public int size() {
        return count;
    }
}
