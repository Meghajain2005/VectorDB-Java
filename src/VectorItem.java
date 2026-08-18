package src;

public class VectorItem {
    public String id;
    public float[] vector;
    public String label;
    public String title;
    public String text;

    public VectorItem(String id, float[] vector, String label, String title, String text) {
        this.id = id;
        this.vector = vector;
        this.label = label;
        this.title = title;
        this.text = text;
    }
}