import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class SalaryServer {

    private static final int PORT = 8083;

    private static final String WEB_FOLDER =
            "src/main/resources/web/";

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT), 0
        );

        // Serve HTML, CSS and JavaScript
        server.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();

            if (path.equals("/")) {
                path = "/index.html";
            }

            Path filePath = Path.of(WEB_FOLDER + path.substring(1));

            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                sendText(exchange, 404, "File not found");
                return;
            }

            String contentType = "text/plain";

            if (path.endsWith(".html")) {
                contentType = "text/html; charset=UTF-8";
            } else if (path.endsWith(".css")) {
                contentType = "text/css; charset=UTF-8";
            } else if (path.endsWith(".js")) {
                contentType = "application/javascript; charset=UTF-8";
            }

            byte[] content = Files.readAllBytes(filePath);

            exchange.getResponseHeaders().set(
                    "Content-Type", contentType
            );

            exchange.sendResponseHeaders(200, content.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        });

        // Calculate salary
        server.createContext("/calculate", SalaryServer::calculateSalary);

        server.start();

        System.out.println("==================================");
        System.out.println("Employee Salary Calculator Started");
        System.out.println("Open: http://localhost:" + PORT);
        System.out.println("==================================");
    }

    private static void calculateSalary(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendJson(exchange, 405, "{\"error\":\"POST method required\"}");
            return;
        }

        try {

            String request = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            Map<String, String> data = parseData(request);

            String employeeId = data.getOrDefault("employeeId", "").trim();
            String employeeName = data.getOrDefault("employeeName", "").trim();

            if (employeeId.isEmpty() || employeeName.isEmpty()) {
                throw new IllegalArgumentException(
                        "Employee ID and Name are required."
                );
            }

            double basic = Double.parseDouble(
                    data.getOrDefault("basic", "0")
            );

            if (!Double.isFinite(basic) || basic <= 0) {
                throw new IllegalArgumentException(
                        "Enter a valid basic salary."
                );
            }

            double hra = basic * 0.20;
            double da = basic * 0.10;
            double pf = basic * 0.12;
            double professionalTax = 200;

            double gross = basic + hra + da;
            double deductions = pf + professionalTax;
            double net = gross - deductions;

            String response = String.format(
                java.util.Locale.US,
                "{"
                + "\"employeeId\":\"%s\","
                + "\"employeeName\":\"%s\","
                + "\"basic\":%.2f,"
                + "\"hra\":%.2f,"
                + "\"da\":%.2f,"
                + "\"pf\":%.2f,"
                + "\"professionalTax\":%.2f,"
                + "\"gross\":%.2f,"
                + "\"deductions\":%.2f,"
                + "\"net\":%.2f"
                + "}",
                escapeJson(employeeId),
                escapeJson(employeeName),
                basic, hra, da, pf,
                professionalTax, gross, deductions, net
        );

        sendJson(exchange, 200, response);

    } catch (NumberFormatException ex) {

        sendJson(
                exchange,
                400,
                "{\"error\":\"Please enter a valid salary amount.\"}"
        );

    } catch (IllegalArgumentException ex) {

        sendJson(
                exchange,
                400,
                "{\"error\":\"" + escapeJson(ex.getMessage()) + "\"}"
        );

    } catch (Exception ex) {

        sendJson(
                exchange,
                500,
                "{\"error\":\"Server error while calculating salary.\"}"
        );
    }
}

private static Map<String, String> parseData(String request)
        throws UnsupportedEncodingException {

    Map<String, String> map = new HashMap<>();

    for (String pair : request.split("&")) {

        String[] parts = pair.split("=", 2);

        String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8.name()
        );

        String value = parts.length > 1
                ? URLDecoder.decode(
                        parts[1], StandardCharsets.UTF_8.name()
                )
                : "";

        map.put(key, value);
    }

    return map;
}

private static String escapeJson(String value) {

    return value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r");
}

private static void sendJson(
        HttpExchange exchange,
        int status,
        String response
) throws IOException {

    byte[] data = response.getBytes(StandardCharsets.UTF_8);

    exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
    );

    exchange.sendResponseHeaders(status, data.length);

    try (OutputStream os = exchange.getResponseBody()) {
        os.write(data);
    }
}

private static void sendText(
        HttpExchange exchange,
        int status,
        String response
) throws IOException {

    byte[] data = response.getBytes(StandardCharsets.UTF_8);

    exchange.getResponseHeaders().set(
            "Content-Type", "text/plain; charset=UTF-8"
    );

    exchange.sendResponseHeaders(status, data.length);

    try (OutputStream os = exchange.getResponseBody()) {
        os.write(data);
    }
}

}