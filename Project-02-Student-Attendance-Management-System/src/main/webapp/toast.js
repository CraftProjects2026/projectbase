
// =====================================
// STUDENT ATTENDANCE SUCCESS TOAST
// =====================================

function showToast(title, message) {

    // Remove existing toast
    const existingToast = document.querySelector(".toast");

    if (existingToast) {
        existingToast.remove();
    }

    // Create toast
    const toast = document.createElement("div");

    toast.className = "toast";

    toast.innerHTML = `
        <div class="toast-icon">&#10003;</div>

        <div class="toast-content">
            <div class="toast-title">${title}</div>
            <div class="toast-message">${message}</div>
        </div>

        <button class="toast-close"
                type="button"
                aria-label="Close notification">
            &times;
        </button>
    `;

    document.body.appendChild(toast);

    // Show notification
    requestAnimationFrame(() => {
        toast.classList.add("show");
    });

    // Close button
    toast.querySelector(".toast-close").addEventListener("click", () => {
        toast.classList.remove("show");

        setTimeout(() => toast.remove(), 400);
    });

    // Automatically hide after 4 seconds
    setTimeout(() => {

        toast.classList.remove("show");

        setTimeout(() => toast.remove(), 400);

    }, 4000);
}


// =====================================
// CHECK SUCCESS RESPONSE
// =====================================

document.addEventListener("DOMContentLoaded", function () {

    const params = new URLSearchParams(window.location.search);

    const success = params.get("success");

    if (success === "student") {

        showToast(
            "Student Registered Successfully!",
            "The student has been registered successfully."
        );

    }

    else if (success === "attendance") {

        showToast(
            "Attendance Marked Successfully!",
            "The attendance record has been saved."
        );

    }

    // Remove success parameter to prevent
    // notification appearing again on refresh

    if (success === "student" || success === "attendance") {

        window.history.replaceState(
            {},
            document.title,
            window.location.pathname
        );

    }

});
