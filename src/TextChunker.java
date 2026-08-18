package src;

import java.util.ArrayList;
import java.util.List;

public class TextChunker {
    public static List<String> chunkText(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) return chunks;

        String[] words = text.split("\\s+");
        if (words.length <= chunkSize) {
            chunks.add(text);
            return chunks;
        }

        int start = 0;
        while (start < words.length) {
            int end = Math.min(start + chunkSize, words.length);
            StringBuilder sb = new StringBuilder();
            for (int i = start; i < end; i++) {
                sb.append(words[i]).append(" ");
            }
            chunks.add(sb.toString().trim());
            if (end == words.length) break;
            start += (chunkSize - overlap);
        }
        return chunks;
    }
}