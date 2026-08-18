package src;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class OllamaClient {
    private final String baseUrl;
    private final HttpClient httpClient;

    public OllamaClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newHttpClient();
    }

    public float[] getEmbedding(String model, String prompt) throws Exception {
        String jsonBody = String.format("{\"model\":\"%s\",\"prompt\":\"%s\"}", model, escapeJson(prompt));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/embeddings"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Ollama Embeddings Error (" + response.statusCode() + "): " + response.body());
        }

        return parseEmbeddingFromJson(response.body());
    }

    public String generate(String model, String prompt) throws Exception {
        String jsonBody = String.format("{\"model\":\"%s\",\"prompt\":\"%s\",\"stream\":false}", model, escapeJson(prompt));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/generate"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Ollama Generate Error (" + response.statusCode() + "): " + response.body());
        }

        return parseResponseFromJson(response.body());
    }

    private float[] parseEmbeddingFromJson(String json) {
        int keyIdx = json.indexOf("\"embedding\":");
        if (keyIdx == -1) return new float[0];
        int startIdx = json.indexOf("[", keyIdx);
        int endIdx = json.indexOf("]", startIdx);
        String arrStr = json.substring(startIdx + 1, endIdx);
        String[] parts = arrStr.split(",");
        float[] vec = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            vec[i] = Float.parseFloat(parts[i].trim());
        }
        return vec;
    }

    private String parseResponseFromJson(String json) {
        int keyIdx = json.indexOf("\"response\":\"");
        if (keyIdx == -1) return "";
        int startIdx = keyIdx + 12;
        StringBuilder sb = new StringBuilder();
        boolean escaped = false;
        for (int i = startIdx; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                if (c == 'n') sb.append('\n');
                else if (c == 't') sb.append('\t');
                else sb.append(c);
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");
    }
}