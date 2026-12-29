
import mysql.connector
from mysql.connector import Error
from datetime import datetime


# Database Connection
def get_connection():

    try:

        connection = mysql.connector.connect(
            host="localhost",
            user="root",
            password="namesql@123",
            database="digital_diary"
        )

        return connection

    except Error as e:

        print("Database Connection Error:", e)

        return None


# Add Diary Entry
def add_entry():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        title = input("Enter title: ")

        date = input("Enter date (YYYY-MM-DD): ")

        datetime.strptime(date, "%Y-%m-%d")

        mood = input("Enter your mood: ")

        content = input("Write your diary entry: ")

        query = """
        INSERT INTO diary_entries
        (title, entry_date, mood, content)
        VALUES (%s, %s, %s, %s)
        """

        values = (title, date, mood, content)

        cursor.execute(query, values)

        connection.commit()

        print("Diary entry added successfully!")

    except ValueError:

        print("Invalid date format!")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# View All Entries
def view_entries():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        cursor.execute(
            "SELECT * FROM diary_entries ORDER BY entry_date DESC"
        )

        records = cursor.fetchall()

        print("\n========== MY DIGITAL DIARY ==========")

        if not records:
            print("No diary entries found.")

        for row in records:

            print("\nEntry ID:", row[0])
            print("Title:", row[1])
            print("Date:", row[2])
            print("Mood:", row[3])
            print("Content:", row[4])

            print("----------------------------------")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Search Entry by Date
def search_by_date():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        date = input("Enter date (YYYY-MM-DD): ")

        datetime.strptime(date, "%Y-%m-%d")

        query = """
        SELECT * FROM diary_entries
        WHERE entry_date = %s
        """

        cursor.execute(query, (date,))

        records = cursor.fetchall()

        if not records:
            print("No entries found.")

        for row in records:

            print("\nEntry ID:", row[0])
            print("Title:", row[1])
            print("Mood:", row[3])
            print("Content:", row[4])

    except ValueError:

        print("Invalid date format!")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Search by Title
def search_by_title():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        title = input("Enter title: ")

        query = """
        SELECT * FROM diary_entries
        WHERE title LIKE %s
        """

        cursor.execute(query, ("%" + title + "%",))

        records = cursor.fetchall()

        if not records:
            print("No matching entries found.")

        for row in records:

            print("\nEntry ID:", row[0])
            print("Title:", row[1])
            print("Date:", row[2])
            print("Mood:", row[3])
            print("Content:", row[4])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Update Diary Entry
def update_entry():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        entry_id = int(input("Enter entry ID: "))

        title = input("Enter new title: ")

        date = input("Enter new date (YYYY-MM-DD): ")

        datetime.strptime(date, "%Y-%m-%d")

        mood = input("Enter new mood: ")

        content = input("Enter new content: ")

        query = """
        UPDATE diary_entries
        SET title=%s, entry_date=%s, mood=%s, content=%s
        WHERE entry_id=%s
        """

        values = (title, date, mood, content, entry_id)

        cursor.execute(query, values)

        connection.commit()

        if cursor.rowcount > 0:
            print("Diary entry updated successfully!")
        else:
            print("Entry ID not found or no changes made.")

    except ValueError:

        print("Invalid ID or date format!")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Delete Diary Entry
def delete_entry():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        entry_id = int(input("Enter entry ID: "))

        query = """
        DELETE FROM diary_entries
        WHERE entry_id=%s
        """

        cursor.execute(query, (entry_id,))

        connection.commit()

        if cursor.rowcount > 0:
            print("Diary entry deleted successfully!")
        else:
            print("Entry not found.")

    except ValueError:

        print("Please enter a valid ID.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Monthly Report
def monthly_report():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        year = int(input("Enter year (YYYY): "))

        month = int(input("Enter month (1-12): "))

        if month < 1 or month > 12:
            print("Invalid month.")
            return

        query = """
        SELECT COUNT(*) FROM diary_entries
        WHERE YEAR(entry_date)=%s
        AND MONTH(entry_date)=%s
        """

        cursor.execute(query, (year, month))

        result = cursor.fetchone()

        print("Total diary entries:", result[0])

    except ValueError:

        print("Enter valid numbers.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Total Entries
def total_entries():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        cursor.execute(
            "SELECT COUNT(*) FROM diary_entries"
        )

        result = cursor.fetchone()

        print("Total Diary Entries:", result[0])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Main Menu
def main():

    while True:

        print("\n==================================")
        print("       DIGITAL DIARY APPLICATION")
        print("==================================")

        print("1. Add New Diary Entry")
        print("2. View All Diary Entries")
        print("3. Search Entry by Date")
        print("4. Search Entry by Title")
        print("5. Update Diary Entry")
        print("6. Delete Diary Entry")
        print("7. Monthly Entry Report")
        print("8. Total Diary Entries")
        print("9. Exit")

        choice = input("\nEnter your choice: ")

        if choice == "1":
            add_entry()

        elif choice == "2":
            view_entries()

        elif choice == "3":
            search_by_date()

        elif choice == "4":
            search_by_title()

        elif choice == "5":
            update_entry()

        elif choice == "6":
            delete_entry()

        elif choice == "7":
            monthly_report()

        elif choice == "8":
            total_entries()

        elif choice == "9":
            print("Thank you for using Digital Diary!")
            break

        else:
            print("Invalid choice! Please try again.")


if __name__ == "__main__":
    main()