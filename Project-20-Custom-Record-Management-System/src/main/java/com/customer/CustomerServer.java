package com.customer;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

public class CustomerServer {

    private static final int PORT = 8084;

    public static void main(String[] args) throws IOException {

        try (Connection con = DBConnection.getConnection()) {
            System.out.println("MySQL Connected Successfully!");
        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            System.out.println(e.getMessage());
            return;
        }

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT), 0
        );

        server.createContext("/", CustomerServer::handleRequest);

        server.setExecutor(null);
        server.start();

        System.out.println("Customer Management System Started!");
        System.out.println("Open: http://localhost:" + PORT);
    }

    // Handle HTTP Requests
    private static void handleRequest(HttpExchange exchange)
            throws IOException {

        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            Map<String, String> params = new HashMap<>();

            if ("POST".equalsIgnoreCase(method)) {
                params = parseForm(exchange.getRequestBody());
            }

            if ("/add".equals(path) && "POST".equalsIgnoreCase(method)) {

                addCustomer(params);
                redirect(exchange, "/?message=Customer+added+successfully");

            } else if ("/update".equals(path)
                    && "POST".equalsIgnoreCase(method)) {

                updateCustomer(params);
                redirect(exchange, "/?message=Customer+updated+successfully");

            } else if ("/delete".equals(path)
                    && "POST".equalsIgnoreCase(method)) {

                deleteCustomer(params);
                redirect(exchange, "/?message=Customer+deleted+successfully");

            } else if ("/search".equals(path)) {

                String keyword = getQueryParam(
                        exchange.getRequestURI().getRawQuery(), "keyword"
                );

                sendHtml(exchange, buildPage(keyword, null));

            } else if ("/".equals(path) || "/index.html".equals(path)) {

                String message = getQueryParam(
                        exchange.getRequestURI().getRawQuery(), "message"
                );

                sendHtml(exchange, buildPage("", message));

            } else {
                sendHtml(exchange, "<h2>404 - Page Not Found</h2>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendHtml(exchange,
                    "<h2>Something went wrong: "
                    + escape(e.getMessage()) + "</h2>"
                    + "<a href='/'>Go Back</a>");
        }
    }

    // Parse HTML Form Data
    private static Map<String, String> parseForm(InputStream input)
            throws IOException {

        String data = new String(
                input.readAllBytes(), StandardCharsets.UTF_8
        );

        Map<String, String> map = new HashMap<>();

        for (String pair : data.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                    : "";

            map.put(key, value);
        }

        return map;
    }

// Add Customer
    private static void addCustomer(Map<String, String> p)
            throws SQLException {

        String sql = "INSERT INTO customers "
                + "(customer_code, customer_name, email, phone, "
                + "gender, address, city) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.get("customer_code"));
            ps.setString(2, p.get("customer_name"));
            ps.setString(3, p.get("email"));
            ps.setString(4, p.get("phone"));
            ps.setString(5, p.get("gender"));
            ps.setString(6, p.get("address"));
            ps.setString(7, p.get("city"));

            validateCustomer(p);

            ps.executeUpdate();
        }
    }
// Update Customer
    private static void updateCustomer(Map<String, String> p)
            throws SQLException {

        validateCustomer(p);

        String sql = "UPDATE customers SET "
                + "customer_name=?, email=?, phone=?, "
                + "gender=?, address=?, city=? "
                + "WHERE customer_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.get("customer_name"));
            ps.setString(2, p.get("email"));
            ps.setString(3, p.get("phone"));
            ps.setString(4, p.get("gender"));
            ps.setString(5, p.get("address"));
            ps.setString(6, p.get("city"));
            ps.setInt(7, Integer.parseInt(p.get("customer_id")));

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new IllegalArgumentException("Customer not found.");
            }
        }
    }
// Validate Customer Details
    private static void validateCustomer(Map<String, String> p) {

        String code = p.getOrDefault("customer_code", "").trim();
        String name = p.getOrDefault("customer_name", "").trim();
        String email = p.getOrDefault("email", "").trim();
        String phone = p.getOrDefault("phone", "").trim();

        if (name.isEmpty() || phone.isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer name and phone are required."
            );
        }

        if (!phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Enter a valid 10-digit phone number."
            );
        }

        if (!email.isEmpty()
                && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }

        if (p.containsKey("customer_code") && code.isEmpty()) {
            throw new IllegalArgumentException("Customer code is required.");
        }
    }

    // Delete Customer
    private static void deleteCustomer(Map<String, String> p)
            throws SQLException {

        String sql = "DELETE FROM customers WHERE customer_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(p.get("customer_id")));

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new IllegalArgumentException("Customer not found.");
            }
        }
    }


// Search Customers
    private static List<Map<String, String>> searchCustomers(String keyword)
            throws SQLException {

        List<Map<String, String>> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers "
                + "WHERE customer_name LIKE ? "
                + "OR customer_code LIKE ? "
                + "OR phone LIKE ? "
                + "OR CAST(customer_id AS CHAR) = ? "
                + "ORDER BY customer_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, keyword);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, String> customer = new HashMap<>();

                    customer.put("id", rs.getString("customer_id"));
                    customer.put("code", rs.getString("customer_code"));
                    customer.put("name", rs.getString("customer_name"));
                    customer.put("email", rs.getString("email"));
                    customer.put("phone", rs.getString("phone"));
                    customer.put("gender", rs.getString("gender"));
                    customer.put("address", rs.getString("address"));
                    customer.put("city", rs.getString("city"));

                    customers.add(customer);
                }
            }
        }

        return customers;
    }

// Build HTML Page
    private static String buildPage(String keyword, String message)
            throws SQLException {

        List<Map<String, String>> customers =
                searchCustomers(keyword == null ? "" : keyword);

        StringBuilder html = new StringBuilder();

        html.append("""
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Customer Record Management</title>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <style>
                        * { box-sizing: border-box; }

                        body {
                            font-family: Arial, sans-serif;
                            background: #f2f4f8;
                            margin: 0;
                            padding: 25px;
                        }

                        .container {
                            max-width: 1100px;
                            margin: auto;
                        }

                        h1 {
                            text-align: center;
                            color: #243b55;
                        }

                        .card {
                            background: white;
                            padding: 22px;
                            margin: 20px 0;
                            border-radius: 10px;
                            box-shadow: 0 2px 8px #00000015;
                        }

                        .form-grid {
                            display: grid;
                            grid-template-columns: repeat(2, 1fr);
                            gap: 12px;
                        }

                        input, select {
                            width: 100%;
                            padding: 11px;
                            border: 1px solid #ccc;
                            border-radius: 5px;
                        }

                        button {
                            background: #2563eb;
                            color: white;
                            border: none;
                            padding: 10px 16px;
                            border-radius: 5px;
                            cursor: pointer;
                        }

                        .delete {
                            background: #dc2626;
                        }

                        .update {
                            background: #15803d;
                        }

                        table {
                            width: 100%;
                            border-collapse: collapse;
                            margin-top: 15px;
                            background: white;
                        }

                        th, td {
                            border: 1px solid #ddd;
                            padding: 10px;
                            text-align: left;
                        }

                        th {
                            background: #243b55;
                            color: white;
                        }
.message {
                            background: #dcfce7;
                            color: #166534;
                            padding: 12px;
                            border-radius: 5px;
                        }

                        .actions form {
                            display: inline-block;
                        }

                        @media(max-width: 700px) {
                            body { padding: 10px; }
                            .form-grid { grid-template-columns: 1fr; }
                            .table-wrapper { overflow-x: auto; }
                        }
                    </style>
                </head>

                <body>
                <div class="container">

                    <h1>Customer Record Management System</h1>
                """);

        if (message != null && !message.isBlank()) {
            html.append("<p class='message'>")
                    .append(escape(message))
                    .append("</p>");
        }
html.append("""
                    <div class="card">
                        <h2>Add New Customer</h2>

                        <form action="/add" method="post">
                            <div class="form-grid">

                                <input name="customer_code"
                                       placeholder="Customer Code"
                                       required>

                                <input name="customer_name"
                                       placeholder="Customer Name"
                                       required>

                                <input name="email"
                                       type="email"
                                       placeholder="Email">

                                <input name="phone"
                                       placeholder="10-digit Phone Number"
                                       pattern="[0-9]{10}"
                                       maxlength="10"
                                       required>

                                <select name="gender">
                                    <option value="">Select Gender</option>
                                    <option>Male</option>
                                    <option>Female</option>
                                    <option>Other</option>
                                </select>

                                <input name="address"
                                       placeholder="Address">

                                <input name="city"
                                       placeholder="City">

                            </div>

                            <br>
                            <button type="submit">Add Customer</button>
                        </form>
                    </div>
<div class="card">
                        <h2>Search Customer</h2>

                        <form action="/search" method="get">
                            <input name="keyword"
                                   placeholder="Search by ID, Name, Code or Phone"
                                   style="width:75%"
                                   value="
                """);

        html.append(escape(keyword == null ? "" : keyword));

        html.append("""
                ">
                            <button type="submit">Search</button>
                            <a href="/" style="margin-left:10px">View All</a>
                        </form>
                    </div>

                    <div class="card">
                        <h2>Customer Records</h2>
                        <p>Total Records: 
                """);

        html.append(customers.size());

        html.append("""
                        </p>

                        <div class="table-wrapper">
                        <table>
                            <tr>
                                <th>ID</th>
                                <th>Code</th>
                                <th>Name</th>
                                <th>Email</th>
                                <th>Phone</th>
                                <th>Gender</th>
                                <th>Address</th>
                                <th>City</th>
                                <th>Actions</th>
                            </tr>
                """);

        for (Map<String, String> c : customers) {

            html.append("<tr>");

            html.append("<td>").append(escape(c.get("id"))).append("</td>");
            html.append("<td>").append(escape(c.get("code"))).append("</td>");
            html.append("<td>").append(escape(c.get("name"))).append("</td>");
            html.append("<td>").append(escape(c.get("email"))).append("</td>");
            html.append("<td>").append(escape(c.get("phone"))).append("</td>");
            html.append("<td>").append(escape(c.get("gender"))).append("</td>");
            html.append("<td>").append(escape(c.get("address"))).append("</td>");
            html.append("<td>").append(escape(c.get("city"))).append("</td>");

            html.append("<td class='actions'>");

            html.append("<form action='/delete' method='post' "
                    + "onsubmit=\"return confirm('Delete this customer?')\">");

            html.append("<input type='hidden' name='customer_id' value='")
                    .append(escape(c.get("id"))).append("'>");

            html.append("<button class='delete' type='submit'>Delete</button>");
            html.append("</form>");

            html.append("</td></tr>");
        }

        if (customers.isEmpty()) {
            html.append("<tr><td colspan='9'>No Customer Records Found</td></tr>");
        }
html.append("""
                        </table>
                        </div>
                    </div>

                    <div class="card">
                        <h2>Update Customer Details</h2>

                        <form action="/update" method="post">
                            <div class="form-grid">

                                <input name="customer_id"
                                       type="number"
                                       placeholder="Customer ID"
                                       min="1"
                                       required>

                                <input name="customer_name"
                                       placeholder="New Customer Name"
                                       required>

                                <input name="email"
                                       type="email"
                                       placeholder="New Email">

                                <input name="phone"
                                       placeholder="New Phone Number"
                                       pattern="[0-9]{10}"
                                       maxlength="10"
                                       required>

                                <select name="gender">
                                    <option value="">Select Gender</option>
                                    <option>Male</option>
                                    <option>Female</option>
                                    <option>Other</option>
                                </select>

                                <input name="address"
                                       placeholder="New Address">

                                <input name="city"
                                       placeholder="New City">

                            </div>

                            <br>
                            <button class="update" type="submit">
                                Update Customer
                            </button>
                        </form>
                    </div>

                </div>
                </body>
                </html>
                """);

        return html.toString();
    }

// Escape HTML to prevent HTML injection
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

    // Send HTML Response
    private static void sendHtml(HttpExchange exchange, String html)
            throws IOException {

        byte[] response = html.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, response.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }

    // Redirect after Form Submission
    private static void redirect(HttpExchange exchange, String location)
            throws IOException {

        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    // Read Query Parameter
    private static String getQueryParam(String query, String key) {

        if (query == null) {
            return "";
        }

        for (String pair : query.split("&")) {

            String[] parts = pair.split("=", 2);

            String name = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8
            );

            if (name.equals(key)) {

                return parts.length > 1
                        ? URLDecoder.decode(
                                parts[1], StandardCharsets.UTF_8
                        )
                        : "";
            }
        }

        return "";
    }
}