import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.net.InetSocketAddress;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TaskReminderServer {

    static List<Map<String, String>> tasks = new ArrayList<>();
    static int nextId = 1;

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8085), 0);

        server.createContext("/", TaskReminderServer::handleRequest);

        server.setExecutor(null);
        server.start();

        System.out.println("Task Reminder Server Started!");
        System.out.println("Open http://localhost:8085");
    }

    static void handleRequest(HttpExchange exchange) throws IOException {

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        if (path.equals("/") && method.equals("GET")) {
            serveFile(exchange, "index.html", "text/html");
        }
        else if (path.equals("/style.css")) {
            serveFile(exchange, "style.css", "text/css");
        }
        else if (path.equals("/script.js")) {
            serveFile(exchange, "script.js", "application/javascript");
        }
        else if (path.equals("/tasks") && method.equals("GET")) {
            sendResponse(exchange, getTasksJson());
        }
        else if (path.equals("/add") && method.equals("POST")) {
            addTask(exchange);
        }
        else if (path.equals("/update") && method.equals("POST")) {
            updateTask(exchange);
        }
        else if (path.equals("/delete") && method.equals("POST")) {
            deleteTask(exchange);
        }
        else if (path.equals("/complete") && method.equals("POST")) {
            completeTask(exchange);
        }
        else {
            sendResponse(exchange, "{\"message\":\"Not Found\"}");
        }
    }

    static void addTask(HttpExchange exchange) throws IOException {

        Map<String, String> data = readData(exchange);

        Map<String, String> task = new HashMap<>();

        task.put("id", String.valueOf(nextId++));
        task.put("title", data.getOrDefault("title", ""));
        task.put("description", data.getOrDefault("description", ""));
        task.put("date", data.getOrDefault("date", ""));
        task.put("time", data.getOrDefault("time", ""));
        task.put("completed", "false");

        tasks.add(task);

        sendResponse(exchange, "{\"message\":\"Task added successfully\"}");
    }

    static void updateTask(HttpExchange exchange) throws IOException {

        Map<String, String> data = readData(exchange);

        for (Map<String, String> task : tasks) {

            if (task.get("id").equals(data.get("id"))) {

                task.put("title", data.getOrDefault("title", ""));
                task.put("description", data.getOrDefault("description", ""));
                task.put("date", data.getOrDefault("date", ""));
                task.put("time", data.getOrDefault("time", ""));

                sendResponse(exchange, "{\"message\":\"Task updated successfully\"}");
                return;
            }
        }

        sendResponse(exchange, "{\"message\":\"Task not found\"}");
    }

    static void deleteTask(HttpExchange exchange) throws IOException {

        Map<String, String> data = readData(exchange);

        boolean removed = tasks.removeIf(
                task -> task.get("id").equals(data.get("id")));

        sendResponse(exchange, removed
                ? "{\"message\":\"Task deleted successfully\"}"
                : "{\"message\":\"Task not found\"}");
    }

    static void completeTask(HttpExchange exchange) throws IOException {

        Map<String, String> data = readData(exchange);

        for (Map<String, String> task : tasks) {

if (task.get("id").equals(data.get("id"))) {

                task.put("completed", "true");

                sendResponse(exchange, "{\"message\":\"Task completed\"}");
                return;
            }
        }

        sendResponse(exchange, "{\"message\":\"Task not found\"}");
    }

    static String getTasksJson() {

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < tasks.size(); i++) {

            Map<String, String> task = tasks.get(i);

            json.append("{")
                    .append("\"id\":\"").append(escape(task.get("id"))).append("\",")
                    .append("\"title\":\"").append(escape(task.get("title"))).append("\",")
                    .append("\"description\":\"").append(escape(task.get("description"))).append("\",")
                    .append("\"date\":\"").append(escape(task.get("date"))).append("\",")
                    .append("\"time\":\"").append(escape(task.get("time"))).append("\",")
                    .append("\"completed\":").append(task.get("completed"))
                    .append("}");

            if (i < tasks.size() - 1) {
                json.append(",");
            }
        }

        json.append("]");

        return json.toString();
    }
static Map<String, String> readData(HttpExchange exchange) throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {

                data.put(
                        URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }

        return data;
    }

    static String escape(String value) {

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    static void serveFile(HttpExchange exchange, String fileName,
                          String contentType) throws IOException {

        File file = new File("src/main/resources/web/" + fileName);

        byte[] content;

        try (FileInputStream fis = new FileInputStream(file)) {
            content = fis.readAllBytes();
        }

        exchange.getResponseHeaders().set(
                "Content-Type", contentType + "; charset=UTF-8");

        exchange.sendResponseHeaders(200, content.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(content);
        }
    }
static void sendResponse(HttpExchange exchange, String response)
            throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}