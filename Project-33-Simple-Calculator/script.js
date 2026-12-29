const display = document.getElementById("display");

let expression = "";

function appendValue(value) {

    if (expression === "Error") {
        expression = "";
    }

    expression += value;
    display.value = expression;
}

function clearDisplay() {

    expression = "";
    display.value = "0";
}

function deleteLast() {

    expression = expression.slice(0, -1);

    display.value = expression || "0";
}

function calculate() {

    try {

        if (!expression.trim()) {
            return;
        }

        // Allow only calculator characters
        if (!/^[0-9+\-*/%.()\s]+$/.test(expression)) {
            throw new Error("Invalid expression");
        }

        // Evaluate mathematical expression
        const result = Function(
            '"use strict"; return (' + expression + ')'
        )();

        if (!Number.isFinite(result)) {
            throw new Error("Invalid calculation");
        }

        expression = String(
            Number(result.toPrecision(12))
        );

        display.value = expression;

    } catch (error) {

        display.value = "Error";
        expression = "Error";
    }
}

// Keyboard support
document.addEventListener("keydown", function(event) {

    if (/^[0-9.+\-*/%()]$/.test(event.key)) {

        appendValue(event.key);

    } else if (event.key === "Enter" || event.key === "=") {

        event.preventDefault();
        calculate();

    } else if (event.key === "Backspace") {

        deleteLast();

    } else if (event.key === "Escape") {

        clearDisplay();
    }
});