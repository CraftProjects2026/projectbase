
from flask import Flask, render_template, request, redirect, url_for, flash
import mysql.connector
from mysql.connector import Error
from datetime import date

app = Flask(__name__)
app.secret_key = "habit_tracker_demo_key"


# Database Connection
def get_connection():

    try:
        return mysql.connector.connect(
            host="localhost",
            user="root",
            password="namesql@123",
            database="habit_tracker_db"
        )

    except Error as e:
        print("Database Connection Error:", e)
        return None


# Home Page - View Habits
@app.route("/")
def index():

    connection = get_connection()

    if connection is None:
        return "Database connection failed. Check MySQL configuration."

    cursor = connection.cursor(dictionary=True)

    try:

        today = date.today()

        query = """
        SELECT
            h.habit_id,
            h.habit_name,
            h.description,
            COALESCE(hl.status, 'Pending') AS status
        FROM habits h
        LEFT JOIN habit_logs hl
            ON h.habit_id = hl.habit_id
            AND hl.habit_date = %s
        ORDER BY h.habit_id DESC
        """

        cursor.execute(query, (today,))
        habits = cursor.fetchall()

        completed = sum(
            1 for habit in habits
            if habit["status"] == "Completed"
        )

        total = len(habits)

        pending = total - completed

        progress = round(
            (completed / total) * 100, 1
        ) if total else 0

        return render_template(
            "index.html",
            habits=habits,
            total=total,
            completed=completed,
            pending=pending,
            progress=progress
        )

    finally:
        cursor.close()
        connection.close()


# Add Habit
@app.route("/add", methods=["POST"])
def add_habit():

    habit_name = request.form.get("habit_name", "").strip()
    description = request.form.get("description", "").strip()

    if not habit_name:
        flash("Habit name is required!")
        return redirect(url_for("index"))

    connection = get_connection()

    if connection is None:
        return "Database connection failed."

    cursor = connection.cursor()

    try:

        query = """
        INSERT INTO habits (habit_name, description)
        VALUES (%s, %s)
        """

        cursor.execute(query, (habit_name, description))
        connection.commit()

        flash("Habit added successfully!")

    except Error as e:

        connection.rollback()
        flash("Error adding habit: " + str(e))

    finally:

        cursor.close()
        connection.close()

    return redirect(url_for("index"))


# Mark Habit Completed
@app.route("/complete/<int:habit_id>", methods=["POST"])
def complete_habit(habit_id):

    connection = get_connection()

    if connection is None:
        return "Database connection failed."

    cursor = connection.cursor()

    try:

        today = date.today()

        query = """
        INSERT INTO habit_logs (habit_id, habit_date, status)
        VALUES (%s, %s, 'Completed')
        ON DUPLICATE KEY UPDATE status = 'Completed'
        """

        cursor.execute(query, (habit_id, today))
        connection.commit()

        flash("Habit marked as completed!")

    except Error as e:

        connection.rollback()
        flash("Error: " + str(e))

    finally:

        cursor.close()
        connection.close()

    return redirect(url_for("index"))


# Mark Habit Pending
@app.route("/pending/<int:habit_id>", methods=["POST"])
def pending_habit(habit_id):

    connection = get_connection()

    if connection is None:
        return "Database connection failed."

    cursor = connection.cursor()

    try:

        today = date.today()

        query = """
        INSERT INTO habit_logs (habit_id, habit_date, status)
        VALUES (%s, %s, 'Pending')
        ON DUPLICATE KEY UPDATE status = 'Pending'
        """

        cursor.execute(query, (habit_id, today))
        connection.commit()

        flash("Habit marked as pending!")

    except Error as e:

        connection.rollback()
        flash("Error: " + str(e))

    finally:

        cursor.close()
        connection.close()

    return redirect(url_for("index"))


# Update Habit
@app.route("/update/<int:habit_id>", methods=["POST"])
def update_habit(habit_id):

    name = request.form.get("habit_name", "").strip()
    description = request.form.get("description", "").strip()

    if not name:
        flash("Habit name is required!")
        return redirect(url_for("index"))

    connection = get_connection()

    if connection is None:
        return "Database connection failed."

    cursor = connection.cursor()

    try:

        query = """
        UPDATE habits
        SET habit_name = %s, description = %s
        WHERE habit_id = %s
        """

        cursor.execute(query, (name, description, habit_id))
        connection.commit()

        if cursor.rowcount > 0:
            flash("Habit updated successfully!")
        else:
            flash("Habit not found or no changes made.")

    except Error as e:

        connection.rollback()
        flash("Error: " + str(e))

    finally:

        cursor.close()
        connection.close()

    return redirect(url_for("index"))


# Delete Habit
@app.route("/delete/<int:habit_id>", methods=["POST"])
def delete_habit(habit_id):

    connection = get_connection()

    if connection is None:
        return "Database connection failed."

    cursor = connection.cursor()

    try:

        cursor.execute(
            "DELETE FROM habits WHERE habit_id = %s",
            (habit_id,)
        )

        connection.commit()

        if cursor.rowcount > 0:
            flash("Habit deleted successfully!")
        else:
            flash("Habit not found.")

    except Error as e:

        connection.rollback()
        flash("Error: " + str(e))

    finally:

        cursor.close()
        connection.close()

    return redirect(url_for("index"))


# Habit History

# Habit History
@app.route("/history")
def history():

    connection = get_connection()

    if connection is None:
        return "Database connection failed."

    cursor = connection.cursor(dictionary=True)

    try:

        query = """
        SELECT
            h.habit_name,
            hl.habit_date,
            hl.status
        FROM habit_logs hl
        INNER JOIN habits h
            ON hl.habit_id = h.habit_id
        ORDER BY hl.habit_date DESC, h.habit_name
        """

        cursor.execute(query)
        records = cursor.fetchall()

        return render_template(
            "history.html",
            records=records
        )

    finally:

        cursor.close()
        connection.close()

if __name__ == "__main__":

    app.run(debug=True)
