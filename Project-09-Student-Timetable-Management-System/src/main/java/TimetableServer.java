import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class TimetableServer {

    static List<String[]> timetable = new ArrayList<>();

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8082), 0
        );

        server.createContext("/", TimetableServer::handleRequest);

        server.setExecutor(null);
        server.start();

        System.out.println("Student Timetable System Started!");
        System.out.println("Open: http://localhost:8082");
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

        } else if (path.equals("/add")
                && exchange.getRequestMethod().equals("POST")) {

            addTimetable(exchange);

        } else if (path.equals("/timetable")) {

            showTimetable(exchange);

        } else {

            sendResponse(exchange, 404, "Page Not Found");
        }
    }

    private static void serveFile(
            HttpExchange exchange,
            String fileName,
            String type) throws IOException {

        Path file = Path.of(
            "src", "main", "resources", "web", fileName
        );

        if (!Files.exists(file)) {
            sendResponse(exchange, 404, "File Not Found");
            return;
        }

        byte[] data = Files.readAllBytes(file);

        exchange.getResponseHeaders().set(
            "Content-Type", type + "; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, data.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }

    private static void addTimetable(HttpExchange exchange)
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

        String day = data.get("day");
        String subject = data.get("subject");
        String faculty = data.get("faculty");
        String room = data.get("room");
        String start = data.get("start");
        String end = data.get("end");

        if (day == null || subject == null || faculty == null ||
            room == null || start == null || end == null ||
            day.isBlank() || subject.isBlank() || faculty.isBlank() ||
            room.isBlank() || start.isBlank() || end.isBlank() ||
            !start.matches("\\d{2}:\\d{2}") ||
            !end.matches("\\d{2}:\\d{2}") ||
            start.compareTo(end) >= 0) {

            sendResponse(exchange, 400,
                "Invalid details. Please check the form.");
            return;
        }

        synchronized (timetable) {

            timetable.add(new String[] {
                day, subject, faculty, room, start, end
            });
        }

        exchange.getResponseHeaders().set(
            "Location", "/timetable"
        );

        exchange.sendResponseHeaders(303, -1);
        exchange.close();
exchange.close();
    }

   
private static void showTimetable(HttpExchange exchange)
        throws IOException {

    StringBuilder html = new StringBuilder();

    html.append("""
        <!DOCTYPE html>
        <html>
        <head>
            <title>Weekly Timetable</title>
            <link rel="stylesheet" href="/style.css">
        </head>
        <body>
            <div class="container">
            <h1>Student Weekly Timetable</h1>

            <table>
            <tr>
                <th>Day</th>
                <th>Subject</th>
                <th>Faculty</th>
                <th>Room</th>
                <th>Start Time</th>
                <th>End Time</th>
            </tr>
        """);

    synchronized (timetable) {

        List<String[]> sortedTimetable =
                new ArrayList<>(timetable);

        Map<String, Integer> dayOrder = new HashMap<>();

        dayOrder.put("Monday", 1);
        dayOrder.put("Tuesday", 2);
        dayOrder.put("Wednesday", 3);
        dayOrder.put("Thursday", 4);
        dayOrder.put("Friday", 5);
        dayOrder.put("Saturday", 6);
        dayOrder.put("Sunday", 7);

        // Sort by day first, then by start time
        sortedTimetable.sort((a, b) -> {

            int dayComparison = Integer.compare(
                dayOrder.getOrDefault(a[0], 8),
                dayOrder.getOrDefault(b[0], 8)
            );

            if (dayComparison != 0) {
                return dayComparison;
            }

            return a[4].compareTo(b[4]);
        });

        for (String[] row : sortedTimetable) {

            html.append("<tr>");

            for (String value : row) {

                html.append("<td>")
                    .append(escape(value))
                    .append("</td>");
            }

            html.append("</tr>");
        }
    }

    html.append("""
            </table>

            <br>
            <a href="/">Back to Home</a>

            </div>
            </body>
            </html>
        """);

    sendHtml(exchange, html.toString());
}


    private static String escape(String value) {

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    private static void sendResponse(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        send(exchange, status, message, "text/plain");
    }

    private static void sendHtml(
            HttpExchange exchange,
            String html) throws IOException {

        send(exchange, 200, html, "text/html");
    }

    private static void send(
            HttpExchange exchange,
            int status,
            String message,
            String type) throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", type + "; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }
}