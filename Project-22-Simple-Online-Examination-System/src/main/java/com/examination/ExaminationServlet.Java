package com.examination;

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

@WebServlet("/exam/*")
public class ExaminationServlet extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();

    // GET REQUESTS
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if ("/questions".equals(path)) {

            getQuestions(response);

        } else if ("/results".equals(path)) {

            getResults(response);

        } else {

            response.setStatus(404);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Endpoint not found")
            );
        }
    }

    // POST REQUESTS
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if ("/submit".equals(path)) {

            submitExam(request, response);

        } else {

            response.setStatus(404);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Endpoint not found")
            );
        }
    }

    // LOAD QUESTIONS
    private void getQuestions(HttpServletResponse response)
            throws IOException {

        String sql = "SELECT question_id, question_text, "
                + "option_a, option_b, option_c, option_d, marks "
                + "FROM exam_questions ORDER BY question_id";

        List<Map<String, Object>> questions = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> question = new LinkedHashMap<>();

                question.put("questionId", rs.getInt("question_id"));

                question.put(
                        "question",
                        rs.getString("question_text")
                );

                Map<String, String> options = new LinkedHashMap<>();

                options.put("A", rs.getString("option_a"));
                options.put("B", rs.getString("option_b"));
                options.put("C", rs.getString("option_c"));
                options.put("D", rs.getString("option_d"));

                question.put("options", options);
                question.put("marks", rs.getInt("marks"));

                questions.add(question);
            }

            mapper.writeValue(
                    response.getOutputStream(),
                    questions
            );

        } catch (SQLException e) {

            e.printStackTrace();

            response.setStatus(500);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Unable to load examination questions")
            );
        }
    }

    // SUBMIT EXAMINATION
    private void submitExam(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        JsonNode data = mapper.readTree(request.getInputStream());

        String studentName = data.path("studentName")
                .asText("")
                .trim();

        String registerNumber = data.path("registerNumber")
                .asText("")
                .trim();

        String email = data.path("email")
                .asText("")
                .trim();

        JsonNode answers = data.path("answers");

        if (studentName.isEmpty()
                || registerNumber.isEmpty()
                || studentName.length() > 100
                || registerNumber.length() > 30
                || email.length() > 100
                || !answers.isArray()) {

            response.setStatus(400);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Please provide valid student details")
            );

            return;
        }

        if (!email.isEmpty()
                && !email.matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            response.setStatus(400);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Invalid email address")
            );

            return;
        }

        Map<Integer, String> submittedAnswers = new HashMap<>();

        for (JsonNode answer : answers) {

            if (!answer.hasNonNull("questionId")
                    || !answer.hasNonNull("selectedOption")) {

                response.setStatus(400);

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
                    || submittedAnswers.putIfAbsent(
                            questionId, selected) != null) {

                response.setStatus(400);

                mapper.writeValue(
                        response.getOutputStream(),
                        Map.of("error", "Invalid or duplicate answer")
                );

                return;
            }
        }
String questionSql =
                "SELECT question_id, correct_option, marks "
                + "FROM exam_questions ORDER BY question_id";

        String studentSql =
                "INSERT INTO students "
                + "(student_name, register_number, email) "
                + "VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "student_name=VALUES(student_name), "
                + "email=VALUES(email)";

        String findStudentSql =
                "SELECT student_id FROM students WHERE register_number=?";

        String attemptSql =
                "INSERT INTO exam_attempts "
                + "(student_id, total_questions, attempted_questions, "
                + "correct_answers, wrong_answers, total_marks, obtained_marks) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String answerSql =
                "INSERT INTO exam_answers "
                + "(attempt_id, question_id, selected_option, "
                + "correct_option, is_correct) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int studentId;

                // SAVE STUDENT
                try (PreparedStatement ps =
                             con.prepareStatement(studentSql)) {

                    ps.setString(1, studentName);
                    ps.setString(2, registerNumber);

                    if (email.isEmpty()) {
                        ps.setNull(3, Types.VARCHAR);
                    } else {
                        ps.setString(3, email);
                    }

                    ps.executeUpdate();
                }

                // GET STUDENT ID
                try (PreparedStatement ps =
                             con.prepareStatement(findStudentSql)) {

                    ps.setString(1, registerNumber);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Student not found");
                        }

                        studentId = rs.getInt("student_id");
                    }
                }

                Map<Integer, String> correctOptions = new LinkedHashMap<>();
                Map<Integer, Integer> marksMap = new HashMap<>();

                // LOAD CORRECT ANSWERS FROM DATABASE
                try (PreparedStatement ps =
                             con.prepareStatement(questionSql);
                     ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        int id = rs.getInt("question_id");

                        correctOptions.put(
                                id,
                                rs.getString("correct_option")
                        );

                        marksMap.put(
                                id,
                                rs.getInt("marks")
                        );
                    }
                }

                if (correctOptions.isEmpty()
                        || !correctOptions.keySet().containsAll(
                                submittedAnswers.keySet())) {

                    throw new IllegalArgumentException(
                            "Invalid questions or no questions available"
                    );
                }
int totalQuestions = 0;
                int attemptedQuestions = 0;
                int correctAnswers = 0;
                int wrongAnswers = 0;
                int totalMarks = 0;
                int obtainedMarks = 0;

                List<Map<String, Object>> review = new ArrayList<>();

                // CHECK ANSWERS
                for (Map.Entry<Integer, String> entry
                        : correctOptions.entrySet()) {

                    int questionId = entry.getKey();

                    String correct = entry.getValue();

                    String selected = submittedAnswers.get(questionId);

                    int marks = marksMap.get(questionId);

                    totalQuestions++;
                    totalMarks += marks;

                    boolean isCorrect = correct.equals(selected);

                    if (selected != null) {

                        attemptedQuestions++;

                        if (isCorrect) {
                            correctAnswers++;
                            obtainedMarks += marks;
                        } else {
                            wrongAnswers++;
                        }
                    }

                    Map<String, Object> item = new LinkedHashMap<>();

                    item.put("questionId", questionId);

                    item.put(
                            "selectedOption",
                            selected == null ? "Not Answered" : selected
                    );

                    item.put("correctOption", correct);

                    item.put("isCorrect", isCorrect);

                    review.add(item);
                }

                int attemptId;

                // SAVE EXAMINATION RESULT
                try (PreparedStatement ps = con.prepareStatement(
                        attemptSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, totalQuestions);
                    ps.setInt(3, attemptedQuestions);
                    ps.setInt(4, correctAnswers);
                    ps.setInt(5, wrongAnswers);
                    ps.setInt(6, totalMarks);
                    ps.setInt(7, obtainedMarks);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Unable to generate examination ID"
                            );
                        }

                        attemptId = keys.getInt(1);
                    }
                }
// SAVE STUDENT ANSWERS
                try (PreparedStatement ps =
                             con.prepareStatement(answerSql)) {

                    for (Map.Entry<Integer, String> entry
                            : correctOptions.entrySet()) {

                        int questionId = entry.getKey();

                        String correct = entry.getValue();

                        String selected = submittedAnswers.get(questionId);

                        ps.setInt(1, attemptId);
                        ps.setInt(2, questionId);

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
                result.put("registerNumber", registerNumber);
                result.put("totalQuestions", totalQuestions);
                result.put("attemptedQuestions", attemptedQuestions);
                result.put("correctAnswers", correctAnswers);
                result.put("wrongAnswers", wrongAnswers);
                result.put("totalMarks", totalMarks);
                result.put("obtainedMarks", obtainedMarks);
                result.put("review", review);

                mapper.writeValue(
                        response.getOutputStream(),
                        result
                );

            } catch (Exception e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                    e instanceof IllegalArgumentException ? 400 : 500
            );

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Unable to submit examination")
            );
        }
    }

    // VIEW PREVIOUS RESULTS
    private void getResults(HttpServletResponse response)
            throws IOException {

        String sql = "SELECT a.attempt_id, s.student_name, "
                + "s.register_number, a.total_questions, "
                + "a.attempted_questions, a.correct_answers, "
                + "a.wrong_answers, a.total_marks, "
                + "a.obtained_marks, a.exam_date "
                + "FROM exam_attempts a "
                + "JOIN students s ON a.student_id=s.student_id "
                + "ORDER BY a.attempt_id DESC";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> result = new LinkedHashMap<>();

                result.put("attemptId", rs.getInt("attempt_id"));
                result.put("studentName", rs.getString("student_name"));
                result.put("registerNumber", rs.getString("register_number"));
                result.put("totalQuestions", rs.getInt("total_questions"));
                result.put("attemptedQuestions",
                        rs.getInt("attempted_questions"));
                result.put("correctAnswers", rs.getInt("correct_answers"));
                result.put("wrongAnswers", rs.getInt("wrong_answers"));
                result.put("totalMarks", rs.getInt("total_marks"));
                result.put("obtainedMarks", rs.getInt("obtained_marks"));
                result.put("examDate", rs.getTimestamp("exam_date"));

                results.add(result);
            }

            mapper.writeValue(
                    response.getOutputStream(),
                    results
            );

        } catch (SQLException e) {

            e.printStackTrace();

            response.setStatus(500);

            mapper.writeValue(
                    response.getOutputStream(),
                    Map.of("error", "Unable to load examination results")
            );
        }
    }
}