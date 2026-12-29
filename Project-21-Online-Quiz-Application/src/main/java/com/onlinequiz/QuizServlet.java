package com.onlinequiz;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.*;
import java.util.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/api/*")
public class QuizServlet extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();

    // Handle GET Requests
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if ("/questions".equals(path)) {

            getQuestions(response);

        } else if ("/results".equals(path)) {

            getResults(response);

        } else {

            response.setStatus(HttpServletResponse.SC_NOT_FOUND);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "API endpoint not found")
            );
        }
    }

    // Handle POST Requests
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if ("/submit".equals(path)) {

            submitQuiz(request, response);

        } else {

            response.setStatus(HttpServletResponse.SC_NOT_FOUND);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "API endpoint not found")
            );
        }
    }

    // Get Questions
    private void getQuestions(HttpServletResponse response)
            throws IOException {

        String sql = "SELECT question_id, question_text, "
                + "option_a, option_b, option_c, option_d, marks "
                + "FROM questions ORDER BY question_id";

        List<Map<String, Object>> questions = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> q = new LinkedHashMap<>();

                q.put("questionId", rs.getInt("question_id"));
                q.put("question", rs.getString("question_text"));

                Map<String, String> options = new LinkedHashMap<>();

                options.put("A", rs.getString("option_a"));
                options.put("B", rs.getString("option_b"));
                options.put("C", rs.getString("option_c"));
                options.put("D", rs.getString("option_d"));

                q.put("options", options);
                q.put("marks", rs.getInt("marks"));

                questions.add(q);
            }

            mapper.writeValue(response.getOutputStream(), questions);

        } catch (SQLException e) {

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Unable to load questions")
            );

            e.printStackTrace();
        }
    }

    // Submit Quiz
    private void submitQuiz(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        JsonNode data = mapper.readTree(request.getInputStream());

        String studentName = data.path("studentName")
                .asText("")
                .trim();


JsonNode answers = data.path("answers");

        if (studentName.isEmpty() || studentName.length() > 100
                || !answers.isArray()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Invalid student name or answers")
            );

            return;
        }

        Map<Integer, String> submittedAnswers = new HashMap<>();

        for (JsonNode answer : answers) {

            if (!answer.hasNonNull("questionId")
                    || !answer.hasNonNull("selectedOption")) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

                mapper.writeValue(
                        response.getOutputStream(),
                        Map.of("error", "Invalid answer format")
                );

                return;
            }
int questionId = answer.get("questionId").asInt(-1);

            String selected = answer.get("selectedOption")
                    .asText("")
                    .toUpperCase(Locale.ROOT);

            if (questionId <= 0
                    || !Arrays.asList("A", "B", "C", "D").contains(selected)
                    || submittedAnswers.putIfAbsent(questionId, selected) != null) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

                mapper.writeValue(
                        response.getOutputStream(),
                        Map.of("error", "Invalid or duplicate answer")
                );

                return;
            }
        }

        String questionSql =
                "SELECT question_id, correct_option, marks "
                + "FROM questions ORDER BY question_id";

        String attemptSql =
                "INSERT INTO quiz_attempts "
                + "(student_name, total_questions, correct_answers, "
                + "wrong_answers, total_marks, obtained_marks) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        String answerSql =
                "INSERT INTO student_answers "
                + "(attempt_id, question_id, selected_option, "
                + "correct_option, is_correct) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int totalQuestions = 0;
                int correctAnswers = 0;
                int wrongAnswers = 0;
                int totalMarks = 0;
                int obtainedMarks = 0;

                List<Map<String, Object>> review = new ArrayList<>();
Map<Integer, String> correctOptions = new HashMap<>();
                Map<Integer, Integer> marksMap = new HashMap<>();

                try (PreparedStatement ps =
                             con.prepareStatement(questionSql);
                     ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        int id = rs.getInt("question_id");
                        String correct = rs.getString("correct_option");
                        int marks = rs.getInt("marks");

                        correctOptions.put(id, correct);
                        marksMap.put(id, marks);
                    }
                }

                if (correctOptions.isEmpty()
                        || !correctOptions.keySet().containsAll(
                                submittedAnswers.keySet())) {

                    throw new IllegalArgumentException(
                            "Invalid question IDs or no questions available."
                    );
                }

                for (Map.Entry<Integer, String> entry
                        : correctOptions.entrySet()) {

                    int id = entry.getKey();
                    String correct = entry.getValue();

                    String selected = submittedAnswers.get(id);
                    int marks = marksMap.get(id);

                    totalQuestions++;
                    totalMarks += marks;

                    boolean isCorrect =
                            correct.equals(selected);

                    if (isCorrect) {
                        correctAnswers++;
                        obtainedMarks += marks;
                    } else {
                        wrongAnswers++;
                    }

                    Map<String, Object> item = new LinkedHashMap<>();

                    item.put("questionId", id);
                    item.put("selectedOption",
                            selected == null ? "Not Answered" : selected);
                    item.put("correctOption", correct);
                    item.put("isCorrect", isCorrect);

                    review.add(item);
                }

                int attemptId;

                try (PreparedStatement ps = con.prepareStatement(
                        attemptSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, studentName);
                    ps.setInt(2, totalQuestions);
                    ps.setInt(3, correctAnswers);
                    ps.setInt(4, wrongAnswers);
                    ps.setInt(5, totalMarks);
                    ps.setInt(6, obtainedMarks);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not generate attempt ID."
                            );
                        }

                        attemptId = keys.getInt(1);
                    }
                }
try (PreparedStatement ps =
                             con.prepareStatement(answerSql)) {

                    for (Map.Entry<Integer, String> entry
                            : correctOptions.entrySet()) {

                        int id = entry.getKey();

                        String correct = entry.getValue();
                        String selected = submittedAnswers.get(id);

                        ps.setInt(1, attemptId);
                        ps.setInt(2, id);

                        if (selected == null) {
                            ps.setNull(3, Types.CHAR);
                        } else {
                            ps.setString(3, selected);
                        }

                        ps.setString(4, correct);
                        ps.setBoolean(5, correct.equals(selected));

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();

                Map<String, Object> result = new LinkedHashMap<>();

                result.put("attemptId", attemptId);
                result.put("studentName", studentName);
                result.put("totalQuestions", totalQuestions);
                result.put("correctAnswers", correctAnswers);
                result.put("wrongAnswers", wrongAnswers);
                result.put("totalMarks", totalMarks);
                result.put("obtainedMarks", obtainedMarks);
                result.put("review", review);

                mapper.writeValue(response.getOutputStream(), result);

            } catch (Exception e) {

                con.rollback();

                if (e instanceof IllegalArgumentException) {
                    response.setStatus(
                            HttpServletResponse.SC_BAD_REQUEST
                    );
                } else {
                    response.setStatus(
                            HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                    );
                }

                throw e;

            } finally {

                con.setAutoCommit(true);
            }

        }

catch (Exception e) {

            e.printStackTrace();

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Unable to submit quiz")
            );
        }
    }

    // View Previous Results
    private void getResults(HttpServletResponse response)
            throws IOException {

        String sql = "SELECT attempt_id, student_name, "
                + "total_questions, correct_answers, wrong_answers, "
                + "total_marks, obtained_marks, attempted_at "
                + "FROM quiz_attempts ORDER BY attempt_id DESC";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> result = new LinkedHashMap<>();

                result.put("attemptId", rs.getInt("attempt_id"));
                result.put("studentName", rs.getString("student_name"));
                result.put("totalQuestions", rs.getInt("total_questions"));
                result.put("correctAnswers", rs.getInt("correct_answers"));
                result.put("wrongAnswers", rs.getInt("wrong_answers"));
                result.put("totalMarks", rs.getInt("total_marks"));
                result.put("obtainedMarks", rs.getInt("obtained_marks"));
                result.put("attemptedAt", rs.getTimestamp("attempted_at"));

                results.add(result);
            }

            mapper.writeValue(response.getOutputStream(), results);

        } catch (SQLException e) {

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Unable to load previous results")
            );

            e.printStackTrace();
        }
    }
}