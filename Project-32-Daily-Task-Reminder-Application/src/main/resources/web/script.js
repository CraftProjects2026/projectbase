let allTasks = [];
let currentFilter = "all";
let editId = null;

// Load tasks from Java server
async function loadTasks(filter = currentFilter) {

    currentFilter = filter;

    const response = await fetch("/tasks");
    allTasks = await response.json();

    displayTasks();
}

// Add or Update Task
async function addTask() {

    const title = document.getElementById("title").value.trim();
    const description = document.getElementById("description").value.trim();
    const date = document.getElementById("date").value;
    const time = document.getElementById("time").value;

    if (!title || !date || !time) {
        alert("Please enter task title, date and time!");
        return;
    }

    const data = new URLSearchParams({
        title,
        description,
        date,
        time
    });

    if (editId) {
        data.append("id", editId);

        await fetch("/update", {
            method: "POST",
            body: data
        });

        editId = null;
        document.querySelector(".form button").textContent = "Add Task";

    } else {

        await fetch("/add", {
            method: "POST",
            body: data
        });
    }

    clearForm();
    loadTasks();
}

// Display Tasks
function displayTasks() {

    const taskList = document.getElementById("taskList");
    const search = document.getElementById("search").value.toLowerCase();

    taskList.innerHTML = "";

    let filtered = allTasks.filter(task => {

        const matchesSearch =
            task.title.toLowerCase().includes(search);

        const matchesFilter =
            currentFilter === "all" ||
            (currentFilter === "pending" && !task.completed) ||
            (currentFilter === "completed" && task.completed);

        return matchesSearch && matchesFilter;
    });

    if (filtered.length === 0) {
        taskList.innerHTML = "<p>No tasks found.</p>";
        return;
    }

    filtered.forEach(task => {

        const div = document.createElement("div");

        div.className = task.completed ? "task completed" : "task";

        const heading = document.createElement("h3");
        heading.textContent = task.title;

        const description = document.createElement("p");
        description.textContent = task.description;

        const details = document.createElement("p");
        details.textContent =
            "Date: " + task.date + " | Time: " + task.time;

        const status = document.createElement("p");
        status.textContent =
            task.completed ? "Status: Completed" : "Status: Pending";

        div.append(heading, description, details, status);

        if (!task.completed) {

            const completeBtn = document.createElement("button");
            completeBtn.textContent = "Complete";
            completeBtn.className = "complete";

            completeBtn.onclick = () => completeTask(task.id);

            const editBtn = document.createElement("button");
            editBtn.textContent = "Edit";
            editBtn.className = "edit";

            editBtn.onclick = () => editTask(task);

            div.append(completeBtn, editBtn);
        }

        const deleteBtn = document.createElement("button");
        deleteBtn.textContent = "Delete";
        deleteBtn.className = "delete";

        deleteBtn.onclick = () => deleteTask(task.id);

        div.append(deleteBtn);

        taskList.appendChild(div);
    });
}

// Edit Task
function editTask(task) {

    editId = task.id;

    document.getElementById("title").value = task.title;
    document.getElementById("description").value = task.description;
    document.getElementById("date").value = task.date;
    document.getElementById("time").value = task.time;

    document.querySelector(".form button").textContent = "Update Task";

    window.scrollTo(0, 0);
}

// Delete Task
async function deleteTask(id) {

    if (!confirm("Are you sure you want to delete this task?")) {
        return;
    }

    await fetch("/delete", {
        method: "POST",
        body: new URLSearchParams({ id })
    });

    loadTasks();
}

// Mark Task Completed
async function completeTask(id) {

    await fetch("/complete", {
        method: "POST",
        body: new URLSearchParams({ id })
    });

    loadTasks();
}

// Clear Form
function clearForm() {

    document.getElementById("title").value = "";
    document.getElementById("description").value = "";
    document.getElementById("date").value = "";
    document.getElementById("time").value = "";
}
// Reminder Notifications
function checkReminders() {

    const now = new Date();

    allTasks.forEach(task => {

        if (task.completed) return;

        const reminder = new Date(task.date + "T" + task.time);

        if (now >= reminder &&
            now < new Date(reminder.getTime() + 60000)) {

            const key = "reminded_" + task.id;

            if (!localStorage.getItem(key)) {

                alert("Reminder: " + task.title);

                localStorage.setItem(key, "yes");
            }
        }
    });
}

// Refresh and check reminders every 10 seconds
setInterval(async () => {

    await loadTasks();

    checkReminders();

}, 10000);

// Initial load
loadTasks();

if ("Notification" in window) {

    Notification.requestPermission();
}
