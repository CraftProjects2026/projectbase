const contextPath = window.location.pathname.substring(
    0,
    window.location.pathname.lastIndexOf("/")
);

const apiUrl = contextPath + "/exam";

let questions = [];

let studentDetails = {};

const registrationSection =
    document.getElementById("registrationSection");

const examSection =
    document.getElementById("examSection");

const resultSection =
    document.getElementById("resultSection");

const questionsContainer =
    document.getElementById("questionsContainer");

// STUDENT REGISTRATION
document.getElementById("registrationForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        studentDetails = {

            studentName:
                document.getElementById("studentName").value.trim(),

            registerNumber:
                document.getElementById("registerNumber").value.trim(),

            email:
                document.getElementById("email").value.trim()

        };

        if (!studentDetails.studentName
                || !studentDetails.registerNumber) {

            alert("Please enter all required details.");
            return;
        }

        try {

            const response = await fetch(apiUrl + "/questions");

            if (!response.ok) {
                throw new Error("Unable to load examination questions.");
            }

            questions = await response.json();

            if (!Array.isArray(questions) || questions.length === 0) {
                throw new Error("No examination questions available.");
            }

            displayQuestions();

            registrationSection.classList.add("hidden");

            examSection.classList.remove("hidden");

        } catch (error) {

            alert(error.message);

        }

    });

// DISPLAY QUESTIONS
function displayQuestions() {

    questionsContainer.innerHTML = "";

    questions.forEach((question, index) => {

        const div = document.createElement("div");

        div.className = "question-card";

        const heading = document.createElement("h3");

        heading.textContent =
            `${index + 1}. ${question.question} (${question.marks} Mark)`;

        div.appendChild(heading);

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

            div.appendChild(label);

        });

        questionsContainer.appendChild(div);

    });

    document.getElementById("questionCount").textContent =
        "Total Questions: " + questions.length;

}

// SUBMIT EXAMINATION
document.getElementById("examForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const confirmed = confirm(
            "Are you sure you want to submit the examination?"
        );

        if (!confirmed) {
            return;
        }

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

                    studentName: studentDetails.studentName,

                    registerNumber: studentDetails.registerNumber,

                    email: studentDetails.email,

                    answers: answers

                })

            });

            const result = await response.json();

            if (!response.ok) {

                throw new Error(
                    result.error || "Examination submission failed."
                );

            }

            displayResult(result);

            examSection.classList.add("hidden");

            resultSection.classList.remove("hidden");

        } catch (error) {

            alert(error.message);

        } finally {

            submitBtn.disabled = false;

            submitBtn.textContent = "Submit Examination";

        }

    });

// DISPLAY RESULT
function displayResult(result) {

    const container = document.getElementById("resultDetails");

    container.innerHTML = "";

    const box = document.createElement("div");

    box.className = "result-box";

    const details = [

        ["Student Name", result.studentName],

        ["Register Number", result.registerNumber],

        ["Examination ID", result.attemptId],

        ["Total Questions", result.totalQuestions],

        ["Attempted Questions", result.attemptedQuestions],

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

    container.appendChild(box);

    displayReview(result.review);

}

// ANSWER REVIEW
function displayReview(review) {

    const container = document.getElementById("answerReview");

    container.innerHTML = "<h3>Answer Review</h3>";

    review.forEach((item, index) => {

        const div = document.createElement("div");

        div.className = "review-item";

        const heading = document.createElement("p");

        heading.textContent = "Question " + (index + 1);

        const selected = document.createElement("p");

        selected.textContent =
            "Your Answer: " + item.selectedOption;

        const correct = document.createElement("p");

        correct.textContent =
            "Correct Answer: " + item.correctOption;

        const status = document.createElement("p");

        status.textContent =
            item.isCorrect ? "Correct" : "Incorrect";

        status.className =
            item.isCorrect ? "correct" : "wrong";

        div.appendChild(heading);

        div.appendChild(selected);

        div.appendChild(correct);

        div.appendChild(status);

        container.appendChild(div);

    });

}

// RESTART EXAMINATION
document.getElementById("restartBtn")
    .addEventListener("click", () => {

        document.getElementById("registrationForm").reset();

        document.getElementById("examForm").reset();

        questionsContainer.innerHTML = "";

        questions = [];

        studentDetails = {};

        resultSection.classList.add("hidden");

        examSection.classList.add("hidden");

        registrationSection.classList.remove("hidden");

    });

// LOAD PREVIOUS EXAMINATION RESULTS
document.getElementById("loadResultsBtn")
    .addEventListener("click", async () => {

        const container =
            document.getElementById("previousResults");

        container.textContent = "Loading results...";

        try {

            const response = await fetch(apiUrl + "/results");

            if (!response.ok) {
                throw new Error("Unable to load previous results.");
            }

            const results = await response.json();

            container.innerHTML = "";

            if (results.length === 0) {

                container.textContent =
                    "No Previous Examination Results Found.";

                return;

            }

            const wrapper = document.createElement("div");

            wrapper.className = "table-wrapper";

            const table = document.createElement("table");

            const headers = [

                "Exam ID",

                "Student Name",

                "Register Number",

                "Total Marks",

                "Obtained Marks",

                "Correct",

                "Wrong",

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

                    result.registerNumber,

                    result.totalMarks,

                    result.obtainedMarks,

                    result.correctAnswers,

                    result.wrongAnswers,

                    result.examDate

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