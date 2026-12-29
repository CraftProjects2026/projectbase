document.addEventListener("DOMContentLoaded", function () {

    const form = document.getElementById("timetableForm");

    form.addEventListener("submit", function (event) {

        const start = document.querySelector(
            "input[name='start']"
        ).value;

        const end = document.querySelector(
            "input[name='end']"
        ).value;

        if (start >= end) {

            alert("End time must be later than start time.");

            event.preventDefault();
        }

    });

});