package src;

public class VectorMath {

    public static float calculateDistance(float[] a, float[] b, String metric) {
        if ("cosine".equalsIgnoreCase(metric)) {
            // Distance is 1 - Cosine Similarity
            return 1.0f - cosineSimilarity(a, b);
        } else {
            return euclideanDistance(a, b);
        }
    }

    public static float cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) return 0f;
        float dot = 0f, normA = 0f, normB = 0f;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) return 0f;
        return dot / (float) (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public static float euclideanDistance(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) return Float.MAX_VALUE;
        float sum = 0f;
        for (int i = 0; i < a.length; i++) {
            float diff = a[i] - b[i];
            sum += diff * diff;
        }
        return (float) Math.sqrt(sum);
    }
}