import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class StudentIdServer {

    private static final int PORT = 8081;

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(PORT), 0
        );

        server.createContext("/", StudentIdServer::handleRequest);

        server.setExecutor(null);

        server.start();

        System.out.println("Student ID Card Generator Started!");
        System.out.println("Open: http://localhost:" + PORT);
    }

    private static void handleRequest(HttpExchange exchange)
            throws IOException {

        String path = exchange.getRequestURI().getPath();

        if (path.equals("/") || path.equals("/index.html")) {

            serveFile(exchange, "index.html", "text/html");

        } else if (path.equals("/style.css")) {

            serveFile(exchange, "style.css", "text/css");

        } else if (path.equals("/script.js")) {

            serveFile(exchange, "script.js",
                "application/javascript");

        } else if (path.equals("/generate")
                && exchange.getRequestMethod().equals("POST")) {

            generateCard(exchange);

        } else {

            sendResponse(exchange, 404, "Page Not Found", "text/plain");
        }
    }

    private static void serveFile(
            HttpExchange exchange,
            String fileName,
            String contentType) throws IOException {

        Path file = Path.of(
            "src", "main", "resources", "web", fileName
        );

        if (!Files.exists(file)) {
            sendResponse(exchange, 404, "File not found", "text/plain");
            return;
        }

        byte[] data = Files.readAllBytes(file);

        exchange.getResponseHeaders().set(
            "Content-Type", contentType + "; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, data.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }

    private static void generateCard(HttpExchange exchange)
            throws IOException {

        String body = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {

                data.put(
                    URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                );
            }
        }

        String name = escape(data.get("name"));
        String studentId = escape(data.get("studentId"));
        String course = escape(data.get("course"));
        String department = escape(data.get("department"));
        String year = escape(data.get("year"));
        String dob = escape(data.get("dob"));
        String bloodGroup = escape(data.get("bloodGroup"));
        String phone = escape(data.get("phone"));

        String html = """
            <!DOCTYPE html>
            <html>
            <head>
                <title>Student ID Card</title>
                <link rel="stylesheet" href="/style.css">
            </head>
            <body class="result-page">

                <h2>Generated Student ID Card</h2>

                <div class="id-card">

                    <div class="college-header">
                        <h3>ABC COLLEGE OF ENGINEERING</h3>
                        <p>STUDENT IDENTITY CARD</p>
                    </div>

                    <div class="photo">
                        %s
                    </div>

                    <h2>%s</h2>

                    <div class="details">
                        <p
<div class="details">
                        <p><b>Student ID:</b> %s</p>
                        <p><b>Course:</b> %s</p>
                        <p><b>Department:</b> %s</p>
                        <p><b>Academic Year:</b> %s</p>
                        <p><b>Date of Birth:</b> %s</p>
                        <p><b>Blood Group:</b> %s</p>
                        <p><b>Phone:</b> %s</p>
                    </div>

                    <div class="footer">
                        <p>Authorized Signature</p>
                    </div>

                </div>

                <button onclick="window.print()">Print ID Card</button>

                <br><br>

                <a href="/">Generate Another Card</a>

            </body>
            </html>
            """.formatted(
                name.isEmpty() ? "STUDENT" : name.substring(0, 1),
                name,
                studentId,
                course,
                department,
                year,
                dob,
                bloodGroup,
                phone
            );

        sendResponse(exchange, 200, html, "text/html");
    }

    private static String escape(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    private static void sendResponse(
            HttpExchange exchange,
            int status,
            String response,
            String contentType) throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", contentType + "; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }
}