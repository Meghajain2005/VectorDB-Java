package src;

import java.util.*;

public class HNSWIndex {
    private final List<VectorItem> items = new ArrayList<>();

    public synchronized void insert(VectorItem item) {
        items.add(item);
    }

    public synchronized List<VectorItem> search(float[] queryVec, int topK, String metric) {
        List<VectorItem> results = new ArrayList<>(items);
        boolean useCosine = "cosine".equalsIgnoreCase(metric);

        results.sort((a, b) -> {
            float simA = useCosine ? VectorMath.cosineSimilarity(queryVec, a.vector) : -VectorMath.euclideanDistance(queryVec, a.vector);
            float simB = useCosine ? VectorMath.cosineSimilarity(queryVec, b.vector) : -VectorMath.euclideanDistance(queryVec, b.vector);
            return Float.compare(simB, simA);
        });

        return results.subList(0, Math.min(topK, results.size()));
    }

    public synchronized List<VectorItem> getAll() {
        return new ArrayList<>(items);
    }
}