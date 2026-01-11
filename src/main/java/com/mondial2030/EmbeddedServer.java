package com.mondial2030;

import com.mondial2030.controller.ApiController;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Embedded HTTP Server for serving static files and API endpoints
 */
public class EmbeddedServer {

    private static HttpServer server;
    private static final int PORT = 8080;
    private static ApiController apiController;

    public static void start() {
        try {
            apiController = new ApiController();
            server = HttpServer.create(new InetSocketAddress(PORT), 0);
            
            // API endpoints
            server.createContext("/api/", EmbeddedServer::handleApi);
            
            // Static files
            server.createContext("/", EmbeddedServer::handleStatic);
            
            server.setExecutor(Executors.newFixedThreadPool(10));
            server.start();
            
            System.out.println("[INFO] Embedded server started on http://localhost:" + PORT);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to start embedded server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("[INFO] Embedded server stopped.");
        }
    }

    public static String getBaseUrl() {
        return "http://localhost:" + PORT;
    }

    private static void handleApi(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        String response;
        int statusCode = 200;

        try {
            // Enable CORS
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            if ("OPTIONS".equals(method)) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            // Read request body for POST requests
            String body = "";
            if ("POST".equals(method)) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    body = sb.toString();
                }
            }

            // Route API calls
            response = apiController.handleRequest(path, method, body, exchange.getRequestURI().getQuery());
            
        } catch (Exception e) {
            statusCode = 500;
            response = "{\"success\": false, \"error\": \"" + e.getMessage() + "\"}";
            e.printStackTrace();
        }

        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    private static void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }

        // Try to load from resources
        String resourcePath = "/static" + path;
        InputStream is = EmbeddedServer.class.getResourceAsStream(resourcePath);

        if (is == null) {
            String notFound = "404 - Not Found";
            exchange.sendResponseHeaders(404, notFound.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound.getBytes());
            }
            return;
        }

        // Determine content type
        String contentType = getContentType(path);
        exchange.getResponseHeaders().set("Content-Type", contentType);

        byte[] content = is.readAllBytes();
        is.close();

        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(content);
        }
    }

    private static String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=UTF-8";
        if (path.endsWith(".css")) return "text/css; charset=UTF-8";
        if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (path.endsWith(".json")) return "application/json; charset=UTF-8";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        if (path.endsWith(".gif")) return "image/gif";
        if (path.endsWith(".svg")) return "image/svg+xml";
        if (path.endsWith(".ico")) return "image/x-icon";
        return "text/plain";
    }
}
