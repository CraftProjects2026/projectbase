document.addEventListener("DOMContentLoaded", function () {

    const forms = document.querySelectorAll("form");

    forms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const title = form.querySelector(
                'input[name="title"]'
            );

            const description = form.querySelector(
                'textarea[name="description"]'
            );

            if (title && title.value.trim() === "") {

                alert("Please enter announcement title.");

                event.preventDefault();

                return;
            }

            if (description &&
                description.value.trim() === "") {

                alert("Please enter announcement description.");

                event.preventDefault();
            }

        });

    });

});