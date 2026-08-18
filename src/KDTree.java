package src;

import java.util.*;

public class KDTree {
    private static class KDNode {
        VectorItem item;
        KDNode left, right;
        int axis;

        KDNode(VectorItem item, int axis) {
            this.item = item;
            this.axis = axis;
        }
    }

    private KDNode root;

    public synchronized void insert(VectorItem item) {
        root = insertRec(root, item, 0);
    }

    private KDNode insertRec(KDNode node, VectorItem item, int depth) {
        if (node == null) {
            return new KDNode(item, depth % item.vector.length);
        }
        int axis = depth % item.vector.length;
        if (item.vector[axis] < node.item.vector[axis]) {
            node.left = insertRec(node.left, item, depth + 1);
        } else {
            node.right = insertRec(node.right, item, depth + 1);
        }
        return node;
    }

    public List<VectorItem> search(float[] query, int k, String metric) {
        PriorityQueue<Map.Entry<VectorItem, Float>> pq =
                new PriorityQueue<>((a, b) -> Float.compare(b.getValue(), a.getValue()));
        searchRec(root, query, k, metric, pq);

        List<VectorItem> results = new ArrayList<>();
        while (!pq.isEmpty()) {
            results.add(0, pq.poll().getKey());
        }
        return results;
    }

    private void searchRec(KDNode node, float[] query, int k, String metric, PriorityQueue<Map.Entry<VectorItem, Float>> pq) {
        if (node == null) return;

        float dist = VectorMath.calculateDistance(query, node.item.vector, metric);
        if (pq.size() < k) {
            pq.add(new AbstractMap.SimpleEntry<>(node.item, dist));
        } else if (dist < pq.peek().getValue()) {
            pq.poll();
            pq.add(new AbstractMap.SimpleEntry<>(node.item, dist));
        }

        int axis = node.axis;
        float diff = query[axis] - node.item.vector[axis];
        KDNode near = diff < 0 ? node.left : node.right;
        KDNode far = diff < 0 ? node.right : node.left;

        searchRec(near, query, k, metric, pq);
        if (pq.size() < k || Math.abs(diff) < pq.peek().getValue()) {
            searchRec(far, query, k, metric, pq);
        }
    }
}