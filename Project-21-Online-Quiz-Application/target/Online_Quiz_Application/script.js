const contextPath = window.location.pathname.substring(
    0,
    window.location.pathname.lastIndexOf("/")
);

const apiUrl = contextPath + "/api";

const startSection = document.getElementById("startSection");
const quizSection = document.getElementById("quizSection");
const resultSection = document.getElementById("resultSection");

const studentName = document.getElementById("studentName");
const questionsContainer = document.getElementById("questionsContainer");

const quizForm = document.getElementById("quizForm");

let questions = [];
let currentStudent = "";

// Start Quiz
document.getElementById("startBtn").addEventListener("click", async () => {

    const name = studentName.value.trim();

    if (name === "") {
        alert("Please enter your name!");
        return;
    }

    if (name.length > 100) {
        alert("Name cannot exceed 100 characters.");
        return;
    }

    currentStudent = name;

    try {

        const response = await fetch(apiUrl + "/questions");

        if (!response.ok) {
            throw new Error("Unable to load quiz questions.");
        }

        questions = await response.json();

        if (!Array.isArray(questions) || questions.length === 0) {
            throw new Error("No questions are available.");
        }

        displayQuestions();

        startSection.classList.add("hidden");
        resultSection.classList.add("hidden");
        quizSection.classList.remove("hidden");

    } catch (error) {

        alert(error.message);

    }

});

// Display Questions
function displayQuestions() {

    questionsContainer.innerHTML = "";

    questions.forEach((question, index) => {

        const questionDiv = document.createElement("div");

        questionDiv.className = "question-card";

        const heading = document.createElement("h3");

        heading.textContent =
            `${index + 1}. ${question.question}`;

        questionDiv.appendChild(heading);

        Object.entries(question.options).forEach(([key, value]) => {

            const label = document.createElement("label");

            label.className = "option";

            const radio = document.createElement("input");

            radio.type = "radio";
            radio.name = `question_${question.questionId}`;
            radio.value = key;

            const text = document.createTextNode(
                `${key}. ${value}`
            );

            label.appendChild(radio);
            label.appendChild(text);

            questionDiv.appendChild(label);

        });

        questionsContainer.appendChild(questionDiv);

    });

    document.getElementById("progress").textContent =
        `${questions.length} Questions`;
}

// Submit Quiz
quizForm.addEventListener("submit", async (event) => {

    event.preventDefault();

    const answers = [];

    questions.forEach(question => {

        const selected = document.querySelector(
            `input[name="question_${question.questionId}"]:checked`
        );

        if (selected) {

            answers.push({
                questionId: question.questionId,
                selectedOption: selected.value
            });

        }

    });

    const submitBtn = document.getElementById("submitBtn");

    submitBtn.disabled = true;
    submitBtn.textContent = "Submitting...";

    try {

        const response = await fetch(apiUrl + "/submit", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                studentName: currentStudent,
                answers: answers
            })

        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Quiz submission failed.");
        }

        displayResult(result);

        quizSection.classList.add("hidden");
        resultSection.classList.remove("hidden");

    } catch (error) {

        alert(error.message);

    } finally {

        submitBtn.disabled = false;
        submitBtn.textContent = "Submit Quiz";

    }

});

// Display Result
function displayResult(result) {

    const resultDetails = document.getElementById("resultDetails");

    resultDetails.innerHTML = "";

    const box = document.createElement("div");

    box.className = "result-box";

    const details = [
        ["Student Name", result.studentName],
        ["Attempt ID", result.attemptId],
        ["Total Questions", result.totalQuestions],
        ["Correct Answers", result.correctAnswers],
        ["Wrong Answers", result.wrongAnswers],
        ["Total Marks", result.totalMarks],
        ["Obtained Marks", result.obtainedMarks]
    ];

    details.forEach(([label, value]) => {

        const p = document.createElement("p");

        const strong = document.createElement("strong");

        strong.textContent = label + ": ";

        p.appendChild(strong);
        p.appendChild(document.createTextNode(String(value)));

        box.appendChild(p);

    });

    resultDetails.appendChild(box);

    displayReview(result.review);
}

// Display Answer Review
function displayReview(review) {

    const container = document.getElementById("reviewContainer");

    container.innerHTML = "<h3>Answer Review</h3>";

    review.forEach((item, index) => {

        const div = document.createElement("div");

        div.className = "review-item";

        const p = document.createElement("p");

        p.textContent = `Question ${index + 1}`;

        const selected = document.createElement("p");

        selected.textContent =
            "Your Answer: " + item.selectedOption;

        const correct = document.createElement("p");

        correct.textContent =
            "Correct Answer: " + item.correctOption;

        const status = document.createElement("p");

        status.textContent = item.isCorrect ? "Correct" : "Incorrect";

        status.className = item.isCorrect ? "correct" : "wrong";

        div.appendChild(p);
        div.appendChild(selected);
        div.appendChild(correct);
        div.appendChild(status);

        container.appendChild(div);

    });

}

// Restart Quiz
document.getElementById("restartBtn").addEventListener("click", () => {

    quizForm.reset();

    questionsContainer.innerHTML = "";

    resultSection.classList.add("hidden");
    quizSection.classList.add("hidden");
    startSection.classList.remove("hidden");

});

// Load Previous Results
document.getElementById("loadResultsBtn")
    .addEventListener("click", async () => {

        const container = document.getElementById("previousResults");

        container.textContent = "Loading results...";

        try {

            const response = await fetch(apiUrl + "/results");

            if (!response.ok) {
                throw new Error("Unable to load previous results.");
            }

            const results = await response.json();

            container.innerHTML = "";

            if (results.length === 0) {

                container.textContent = "No Previous Results Found.";
                return;

            }

            const wrapper = document.createElement("div");

            wrapper.className = "table-wrapper";

            const table = document.createElement("table");

            const headers = [
                "Attempt ID",
                "Student Name",
                "Total Questions",
                "Correct",
                "Wrong",
                "Obtained Marks",
                "Date"
            ];

            const thead = document.createElement("thead");
            const headerRow = document.createElement("tr");

            headers.forEach(header => {

                const th = document.createElement("th");
                th.textContent = header;
                headerRow.appendChild(th);

            });

            thead.appendChild(headerRow);

            const tbody = document.createElement("tbody");

            results.forEach(result => {

                const row = document.createElement("tr");

                const values = [
                    result.attemptId,
                    result.studentName,
                    result.totalQuestions,
                    result.correctAnswers,
                    result.wrongAnswers,
                    result.obtainedMarks,
                    result.attemptedAt
                ];

                values.forEach(value => {

                    const td = document.createElement("td");

                    td.textContent = value ?? "";

                    row.appendChild(td);

                });

                tbody.appendChild(row);

            });

            table.appendChild(thead);
            table.appendChild(tbody);

            wrapper.appendChild(table);

            container.appendChild(wrapper);

        } catch (error) {

            container.textContent = error.message;

        }

    });