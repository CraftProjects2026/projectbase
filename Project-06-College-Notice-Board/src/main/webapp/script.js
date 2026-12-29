document.addEventListener("DOMContentLoaded", function () {

    const params = new URLSearchParams(window.location.search);

    const error = document.getElementById("login-error");

    if (error && params.has("error")) {
        error.hidden = false;
    }

});