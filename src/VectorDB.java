package src;

import java.util.ArrayList;
import java.util.List;

public class VectorDB {
    private final List<VectorItem> storage = new ArrayList<>();

    public synchronized void insert(VectorItem item) {
        storage.add(item);
    }

    public synchronized List<VectorItem> getAllItems() {
        return new ArrayList<>(storage);
    }
}