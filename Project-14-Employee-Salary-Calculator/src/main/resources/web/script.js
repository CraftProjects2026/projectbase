document.addEventListener("DOMContentLoaded", function () {

    const form = document.getElementById("salaryForm");

    form.addEventListener("submit", async function (event) {

        event.preventDefault();

        const employeeId =
            document.getElementById("employeeId").value.trim();

        const employeeName =
            document.getElementById("employeeName").value.trim();

        const basic =
            document.getElementById("basic").value;

        const error = document.getElementById("error");
        const result = document.getElementById("result");

        error.textContent = "";
        result.classList.add("hidden");

        const params = new URLSearchParams();

        params.append("employeeId", employeeId);
        params.append("employeeName", employeeName);
        params.append("basic", basic);

        try {

            const response = await fetch("/calculate", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: params.toString()
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.error || "Salary calculation failed.");
            }

            const money = function (value) {
                return "₹" + Number(value).toLocaleString("en-IN", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2
                });
            };

            document.getElementById("rId").textContent =
                data.employeeId;

            document.getElementById("rName").textContent =
                data.employeeName;

            document.getElementById("rBasic").textContent =
                money(data.basic);

            document.getElementById("rHra").textContent =
                money(data.hra);

            document.getElementById("rDa").textContent =
                money(data.da);

            document.getElementById("rPf").textContent =
                money(data.pf);

            document.getElementById("rTax").textContent =
                money(data.professionalTax);

            document.getElementById("rGross").textContent =
                money(data.gross);

            document.getElementById("rDeductions").textContent =
                money(data.deductions);

            document.getElementById("rNet").textContent =
                money(data.net);

            result.classList.remove("hidden");

            result.scrollIntoView({
                behavior: "smooth",
                block: "start"
            });

        } catch (err) {

            error.textContent = err.message;
        }
    });

});