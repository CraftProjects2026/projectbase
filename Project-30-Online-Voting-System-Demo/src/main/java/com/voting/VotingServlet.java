
package com.voting;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/voting/*")
public class VotingServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if ("/results".equals(path)) {
           showResults(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        castVote(request, response);
    }

    // Cast Vote
    private void castVote(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        String voterName = request.getParameter("voterName");
        String voterId = request.getParameter("voterId");
        String candidateValue = request.getParameter("candidateId");

        if (voterName == null || voterName.isBlank()
                || voterId == null || voterId.isBlank()
                || candidateValue == null || candidateValue.isBlank()) {

            sendMessage(response, "Please fill all the required fields.");
            return;
        }

        voterName = voterName.trim();
        voterId = voterId.trim();

        if (voterName.length() > 100 || voterId.length() > 50) {
            sendMessage(response, "Invalid voter details.");
            return;
        }

        int candidateId;

        try {
            candidateId = Integer.parseInt(candidateValue);
        } catch (NumberFormatException e) {
            sendMessage(response, "Invalid candidate selection.");
            return;
        }

        String checkSql =
                "SELECT candidate_id FROM candidates " +
                "WHERE candidate_id = ? AND status = 'Active'";

        String insertSql = """
                INSERT INTO votes
                (voter_name, voter_id, candidate_id)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection()) {

            // Check candidate
            try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                check.setInt(1, candidateId);

                try (ResultSet rs = check.executeQuery()) {

                    if (!rs.next()) {
                        sendMessage(response,
                                "Selected candidate is not available.");
                        return;
                    }
                }
            }

            // Insert vote
            try (PreparedStatement ps =
                         con.prepareStatement(insertSql)) {

                ps.setString(1, voterName);
                ps.setString(2, voterId);
                ps.setInt(3, candidateId);

                ps.executeUpdate();
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/index.html?success=1");

        } catch (SQLIntegrityConstraintViolationException e) {

            sendMessage(response,
                    "You have already voted. Only one vote is allowed per voter ID.");

        } catch (SQLException e) {

            throw new IOException(
                    "Unable to submit vote: " + e.getMessage(), e);
        }
    }

    // Show Results
    
private void showResults(HttpServletRequest request,
                         HttpServletResponse response)
        throws IOException {

    response.setContentType("text/html;charset=UTF-8");

    String sql = """
            SELECT c.candidate_id,
                   c.candidate_name,
                   COUNT(v.candidate_id) AS total_votes
            FROM candidates c
            LEFT JOIN votes v
            ON c.candidate_id = v.candidate_id
            GROUP BY c.candidate_id, c.candidate_name
            ORDER BY total_votes DESC
            """;

    int totalVotes = 0;
    int highestVotes = -1;
    StringBuilder leaders = new StringBuilder();

    String cssPath = request.getContextPath() + "/style.css";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery();
         PrintWriter out = response.getWriter()) {

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Voting Results</title>");
        out.println("<link rel='stylesheet' href='" + escape(cssPath) + "'>");
        out.println("</head>");
        out.println("<body>");

        out.println("<div class='container'>");

        out.println("<h1>Voting Results</h1>");

        out.println("<p class='subtitle'>Student Council Election - Results</p>");

        out.println("<div class='table-wrapper'>");
        out.println("<table>");

        out.println("""
                <tr>
                    <th>Candidate ID</th>
                    <th>Candidate Name</th>
                    <th>Total Votes</th>
                </tr>
                """);

        while (rs.next()) {

            int candidateId = rs.getInt("candidate_id");
            String candidateName = rs.getString("candidate_name");
            int votes = rs.getInt("total_votes");

            totalVotes += votes;

            if (votes > highestVotes) {

                highestVotes = votes;

                leaders.setLength(0);
                leaders.append(candidateName);

            } else if (votes == highestVotes && votes > 0) {

                leaders.append(", ").append(candidateName);
            }

            out.println("<tr>");

            out.println("<td>" + candidateId + "</td>");

            out.println("<td>" + escape(candidateName) + "</td>");

            out.println("<td>" + votes + "</td>");

            out.println("</tr>");
        }

        out.println("</table>");
        out.println("</div>");

        out.println("<div class='result-summary'>");

        out.println("<h2>Total Votes: " + totalVotes + "</h2>");

        if (totalVotes == 0) {

            out.println("<p>No votes have been submitted yet.</p>");

        } else {

            out.println("<h3>Leading Candidate: "
                    + escape(leaders.toString()) + "</h3>");
        }

        out.println("</div>");

        out.println("""
                <a href='%s/index.html' class='back-btn'>
                    Back to Voting Page
                </a>
                """.formatted(escape(request.getContextPath())));

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");

    } catch (SQLException e) {

        response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

        response.getWriter().println("Database error occurred.");
    }
}


    // Display message
    private void sendMessage(HttpServletResponse response,
                             String message) throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            out.println("""
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>Voting Message</title>
                        <link rel='stylesheet' href='style.css'>
                    </head>
                    <body>
                    <div class='container'>
                    """);

            out.println("<h2>" + escape(message) + "</h2>");

            out.println("""
                    <a href='index.html' class='back-btn'>
                        Back to Voting Page
                    </a>
                    </div>
                    </body>
                    </html>
                    """);
        }
    }

    // HTML escaping
    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
