package src;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class Main {
    private static final int PORT = 8080;
    private static OllamaClient ollamaClient = new OllamaClient("http://localhost:11434");
    private static DocumentDB documentDB = new DocumentDB();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", new StaticHandler());
        server.createContext("/search", new SearchHandler());
        server.createContext("/doc/insert", new DocInsertHandler());
        server.createContext("/doc/ask", new DocAskHandler());

        server.setExecutor(null);
        System.out.println("=== VectorDB Engine Running at http://localhost:" + PORT + " ===");
        server.start();
    }

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            File file = new File("static/index.html");
            if (!file.exists()) {
                sendResponse(exchange, 404, "404 - static/index.html not found");
                return;
            }
            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    static class SearchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                List<VectorItem> chunks = documentDB.getAllChunks();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < chunks.size(); i++) {
                    VectorItem item = chunks.get(i);
                    json.append(String.format("{\"id\":\"%s\",\"title\":\"%s\",\"text\":\"%s\"}", 
                        item.id, escapeJson(item.title), escapeJson(item.text)));
                    if (i < chunks.size() - 1) json.append(",");
                }
                json.append("]");
                sendJsonResponse(exchange, json.toString());
            } catch (Exception e) {
                sendJsonResponse(exchange, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        }
    }

    static class DocInsertHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    String title = extractJsonField(body, "title");
                    String text = extractJsonField(body, "text");

                    List<String> chunks = TextChunker.chunkText(text, 250, 50);
                    int count = 0;
                    for (String chunk : chunks) {
                        float[] embedding = ollamaClient.getEmbedding("nomic-embed-text", chunk);
                        VectorItem item = new VectorItem(UUID.randomUUID().toString(), embedding, "Doc", title, chunk);
                        documentDB.insertChunk(item);
                        count++;
                    }

                    sendJsonResponse(exchange, String.format("{\"success\":true,\"chunks_inserted\":%d}", count));
                } catch (Exception e) {
                    sendJsonResponse(exchange, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
                }
            }
        }
    }

    static class DocAskHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    String question = extractJsonField(body, "question");

                    List<VectorItem> allChunks = documentDB.getAllChunks();
                    if (allChunks.isEmpty()) {
                        sendJsonResponse(exchange, "{\"answer\":\"No documents found in database. Ingest a document first!\"}");
                        return;
                    }

                    float[] queryVec = ollamaClient.getEmbedding("nomic-embed-text", question);
                    List<VectorItem> matches = documentDB.searchSimilar(queryVec, 3, "cosine");

                    StringBuilder context = new StringBuilder();
                    for (VectorItem m : matches) {
                        context.append(m.text).append("\n");
                    }

                    String prompt = "Context:\n" + context + "\nQuestion: " + question + "\nAnswer accurately based on context:";
                    String answer = ollamaClient.generate("llama3.2", prompt);

                    sendJsonResponse(exchange, "{\"answer\":\"" + escapeJson(answer) + "\"}");
                } catch (Exception e) {
                    sendJsonResponse(exchange, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
                }
            }
        }
    }

    private static void sendJsonResponse(HttpExchange exchange, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static void sendResponse(HttpExchange exchange, int code, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String extractJsonField(String json, String fieldName) {
        int idx = json.indexOf("\"" + fieldName + "\"");
        if (idx == -1) return "";
        int start = json.indexOf("\"", idx + fieldName.length() + 2);
        int end = json.indexOf("\"", start + 1);
        return json.substring(start + 1, end);
    }

    private static String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");
    }
}