package src;

import java.util.List;

public class DocumentDB {
    private final HNSWIndex hnswIndex = new HNSWIndex();

    public void insertChunk(VectorItem item) {
        hnswIndex.insert(item);
    }

    public List<VectorItem> searchSimilar(float[] queryVec, int topK, String metric) {
        return hnswIndex.search(queryVec, topK, metric);
    }

    public List<VectorItem> getAllChunks() {
        return hnswIndex.getAll();
    }
}