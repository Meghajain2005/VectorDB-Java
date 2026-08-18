package src;

import java.util.*;

public class BruteForce {
    private final List<VectorItem> items = new ArrayList<>();

    public synchronized void insert(VectorItem item) {
        items.add(item);
    }

    public synchronized void remove(String id) {
        items.removeIf(item -> item.id.equals(id));
    }

    public List<VectorItem> search(float[] query, int k, String metric) {
        List<Map.Entry<VectorItem, Float>> scored = new ArrayList<>();
        for (VectorItem item : items) {
            float dist = VectorMath.calculateDistance(query, item.vector, metric);
            scored.add(new AbstractMap.SimpleEntry<>(item, dist));
        }
        scored.sort(Comparator.comparingDouble(Map.Entry::getValue));

        List<VectorItem> results = new ArrayList<>();
        for (int i = 0; i < Math.min(k, scored.size()); i++) {
            results.add(scored.get(i).getKey());
        }
        return results;
    }

    public List<VectorItem> getItems() {
        return items;
    }
}