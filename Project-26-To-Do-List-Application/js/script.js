let tasks = JSON.parse(localStorage.getItem("tasks")) || [];

let currentFilter = "all";
let editTaskId = null;

// Save tasks in Local Storage
function saveTasks() {
    localStorage.setItem("tasks", JSON.stringify(tasks));
}

// Add or update task
function addTask() {

    const input = document.getElementById("taskInput");
    const taskName = input.value.trim();

    if (taskName === "") {
        alert("Please enter a task!");
        return;
    }

    if (editTaskId !== null) {

        const task = tasks.find(t => t.id === editTaskId);

        if (task) {
            task.name = taskName;
        }

        editTaskId = null;

        document.getElementById("addButton").innerText = "Add Task";

    } else {

        const task = {
            id: Date.now(),
            name: taskName,
            completed: false
        };

        tasks.push(task);
    }

    input.value = "";

    saveTasks();
    displayTasks();
}

// Display tasks
function displayTasks() {

    const taskList = document.getElementById("taskList");

    taskList.innerHTML = "";

    const filteredTasks = tasks.filter(task => {

        if (currentFilter === "pending") {
            return !task.completed;
        }

        if (currentFilter === "completed") {
            return task.completed;
        }

        return true;
    });

    filteredTasks.forEach(task => {

        const li = document.createElement("li");

        li.className = "task-item";

        const checkbox = document.createElement("input");

        checkbox.type = "checkbox";
        checkbox.checked = task.completed;

        checkbox.addEventListener("change", function () {
            toggleTask(task.id);
        });

        const span = document.createElement("span");

        span.className = "task-text";

        if (task.completed) {
            span.classList.add("completed");
        }

        span.textContent = task.name;

        const editButton = document.createElement("button");

        editButton.innerText = "Edit";
        editButton.className = "edit-btn";

        editButton.addEventListener("click", function () {
            editTask(task.id);
        });

        const deleteButton = document.createElement("button");

        deleteButton.innerText = "Delete";
        deleteButton.className = "delete-btn";

        deleteButton.addEventListener("click", function () {
            deleteTask(task.id);
        });

        li.appendChild(checkbox);
        li.appendChild(span);
        li.appendChild(editButton);
        li.appendChild(deleteButton);

        taskList.appendChild(li);
    });

    document.getElementById("emptyMessage").style.display =
        filteredTasks.length === 0 ? "block" : "none";

    updateStatistics();
}

// Edit task
function editTask(id) {

    const task = tasks.find(t => t.id === id);

    if (!task) return;

    document.getElementById("taskInput").value = task.name;

    editTaskId = id;

    document.getElementById("addButton").innerText = "Update Task";

    document.getElementById("taskInput").focus();
}

// Delete task
function deleteTask(id) {

    if (!confirm("Are you sure you want to delete this task?")) {
        return;
    }

    tasks = tasks.filter(task => task.id !== id);

    if (editTaskId === id) {
        editTaskId = null;
        document.getElementById("taskInput").value = "";
        document.getElementById("addButton").innerText = "Add Task";
    }

    saveTasks();
    displayTasks();
}

// Mark task completed or pending
function toggleTask(id) {

    const task = tasks.find(t => t.id === id);

    if (task) {
        task.completed = !task.completed;
    }

    saveTasks();
    displayTasks();
}

// Filter tasks
function filterTasks(filter, button) {

    currentFilter = filter;

    document.querySelectorAll(".filter").forEach(btn => {
        btn.classList.remove("active");
    });

    button.classList.add("active");

    displayTasks();
}

// Update task statistics
function updateStatistics() {

    const total = tasks.length;

    const completed = tasks.filter(task => task.completed).length;

    const pending = total - completed;

    document.getElementById("totalCount").innerText = total;

    document.getElementById("pendingCount").innerText = pending;

    document.getElementById("completedCount").innerText = completed;
}

// Allow Enter key to add or update task
document.getElementById("taskInput").addEventListener("keydown", function (event) {

    if (event.key === "Enter") {
        addTask();
    }

});

// Load saved tasks when application starts
displayTasks();