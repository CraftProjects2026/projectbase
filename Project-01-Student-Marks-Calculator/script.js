const marksForm = document.getElementById("marksForm");
const errorMessage = document.getElementById("errorMessage");
const emptyState = document.getElementById("emptyState");
const resultContent = document.getElementById("resultContent");

const subjectNames = [
    "Subject 01",
    "Subject 02",
    "Subject 03",
    "Subject 04",
    "Subject 05"
];

marksForm.addEventListener("submit", function (event) {
    event.preventDefault();

    errorMessage.textContent = "";
    errorMessage.classList.remove("show");

    const name = document.getElementById("name").value.trim();
    const regno = document.getElementById("regno").value.trim();

    if (!name || !regno) {
        showError("Please enter the student's name and register number.");
        return;
    }

    const marks = [];

    for (let i = 1; i <= 5; i++) {
        const input = document.getElementById("m" + i);
        const value = input.value.trim();

        if (value === "") {
            showError("Please enter marks for all five subjects.");
            input.focus();
            return;
        }

        const mark = Number(value);

        if (!Number.isFinite(mark) || mark < 0 || mark > 100) {
            showError("Marks must be between 0 and 100.");
            input.focus();
            return;
        }

        marks.push(mark);
    }

    const total = marks.reduce((sum, mark) => sum + mark, 0);
    const percentage = total / marks.length;
    const passedSubjects = marks.filter(mark => mark >= 35).length;
    const result = passedSubjects === 5 ? "PASS" : "FAIL";

    // Grade is based on percentage. Fail status takes priority.
    let grade;

    if (result === "FAIL") {
        grade = "F";
    } else if (percentage >= 90) {
        grade = "A+";
    } else if (percentage >= 80) {
        grade = "A";
    } else if (percentage >= 70) {
        grade = "B";
    } else if (percentage >= 60) {
        grade = "C";
    } else if (percentage >= 50) {
        grade = "D";
    } else {
        grade = "E";
    }

    displayResult({
        name,
        regno,
        marks,
        total,
        percentage,
        passedSubjects,
        result,
        grade
    });
});

function showError(message) {
    errorMessage.textContent = message;
    errorMessage.classList.add("show");
}

function displayResult(student) {
    emptyState.hidden = true;
    resultContent.hidden = false;

    document.getElementById("studentAvatar").textContent =
        student.name.charAt(0).toUpperCase();

    document.getElementById("resultName").textContent = student.name;
    document.getElementById("resultRegno").textContent =
        "Register No: " + student.regno;

    document.getElementById("resultBadge").textContent = student.result;
    document.getElementById("resultBadge").classList.toggle(
        "fail",
        student.result === "FAIL"
    );

    document.getElementById("percentage").textContent =
        student.percentage.toFixed(2) + "%";

    document.getElementById("progressBar").style.width =
        student.percentage + "%";

    document.getElementById("gradeText").textContent =
        "Grade: " + student.grade;

    document.getElementById("totalMarks").innerHTML =
        student.total + ' <small>/ 500</small>';

    document.getElementById("subjectsPassed").innerHTML =
        student.passedSubjects + ' <small>/ 5</small>';

    const subjectList = document.getElementById("subjectList");
    subjectList.replaceChildren();

    student.marks.forEach((mark, index) => {
        const passed = mark >= 35;

        const row = document.createElement("div");
        row.className = "subject-row";

        const subjectName = document.createElement("span");
        subjectName.className = "subject-name";
        subjectName.textContent = subjectNames[index];

        const scoreContainer = document.createElement("div");
        scoreContainer.className = "subject-score";

        const score = document.createElement("span");
score.textContent = mark + " / 100";

const status = document.createElement("span");
status.className = "subject-status " + (passed ? "pass" : "fail");
status.textContent = passed ? "PASS" : "FAIL";

scoreContainer.append(score, status);
row.append(subjectName, scoreContainer);
subjectList.appendChild(row);

});
}

document.getElementById("resetBtn").addEventListener("click", function () {
    errorMessage.textContent = "";
    errorMessage.classList.remove("show");

    resultContent.hidden = true;
    emptyState.hidden = false;
});

document.getElementById("printBtn").addEventListener("click", function () {
    window.print();
});
