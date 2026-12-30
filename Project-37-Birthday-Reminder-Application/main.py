
import mysql.connector
from mysql.connector import Error


# Database Connection
def get_connection():

    try:

        connection = mysql.connector.connect(
            host="localhost",
            user="root",
            password="namesql@123",
            database="notes_db"
        )

        return connection

    except Error as e:

        print("Database Connection Error:", e)
        return None


# Add New Note
def add_note():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        print("\n========== ADD NEW NOTE ==========")

        title = input("Enter note title: ").strip()

        category = input("Enter category: ").strip()

        content = input("Enter note content: ").strip()

        if not title or not content:
            print("Title and content are required.")
            return

        query = """
        INSERT INTO notes (title, category, content)
        VALUES (%s, %s, %s)
        """

        values = (title, category, content)

        cursor.execute(query, values)

        connection.commit()

        print("Note added successfully!")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# View All Notes
def view_notes():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        query = """
        SELECT * FROM notes
        ORDER BY created_at DESC
        """

        cursor.execute(query)

        records = cursor.fetchall()

        print("\n========== ALL NOTES ==========")

        if not records:
            print("No notes found.")

        for row in records:

            print("\nNote ID:", row[0])
            print("Title:", row[1])
            print("Category:", row[2])
            print("Content:", row[3])
            print("Created At:", row[4])
            print("Updated At:", row[5])

            print("--------------------------------")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Search Note by Title
def search_by_title():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        title = input("Enter note title: ").strip()

        query = """
        SELECT * FROM notes
        WHERE title LIKE %s
        """

        cursor.execute(query, ("%" + title + "%",))

        records = cursor.fetchall()

        if not records:
            print("No matching notes found.")

        for row in records:

            print("\nNote ID:", row[0])
            print("Title:", row[1])
            print("Category:", row[2])
            print("Content:", row[3])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Search Note by Category
def search_by_category():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        category = input("Enter category: ").strip()

        query = """
        SELECT * FROM notes
        WHERE category LIKE %s
        """

        cursor.execute(query, ("%" + category + "%",))

        records = cursor.fetchall()

        if not records:
            print("No notes found in this category.")

        for row in records:

            print("\nNote ID:", row[0])
            print("Title:", row[1])
            print("Category:", row[2])
            print("Content:", row[3])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Update Note
def update_note():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        note_id = int(input("Enter note ID: "))

        title = input("Enter new title: ").strip()

        category = input("Enter new category: ").strip()

        content = input("Enter new content: ").strip()

        if not title or not content:
            print("Title and content are required.")
            return

        query = """
        UPDATE notes
        SET title=%s, category=%s, content=%s
        WHERE note_id=%s
        """

        values = (title, category, content, note_id)

        cursor.execute(query, values)

        connection.commit()

        if cursor.rowcount > 0:
            print("Note updated successfully!")
        else:
            print("Note not found or no changes made.")

    except ValueError:

        print("Please enter a valid note ID.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Delete Note
def delete_note():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        note_id = int(input("Enter note ID: "))

        confirm = input("Are you sure you want to delete? (yes/no): ")

        if confirm.lower() != "yes":
            print("Deletion cancelled.")
            return

        query = """
        DELETE FROM notes
        WHERE note_id=%s
        """

        cursor.execute(query, (note_id,))

        connection.commit()

        if cursor.rowcount > 0:
            print("Note deleted successfully!")
        else:
            print("Note not found.")

    except ValueError:

        print("Please enter a valid note ID.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Total Notes
def total_notes():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        cursor.execute("SELECT COUNT(*) FROM notes")

        result = cursor.fetchone()

        print("\nTotal Notes:", result[0])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# View Notes by Date
def notes_by_date():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        date = input("Enter date (YYYY-MM-DD): ").strip()

        query = """
        SELECT * FROM notes
        WHERE DATE(created_at) = %s
        """

        cursor.execute(query, (date,))

        records = cursor.fetchall()

        if not records:
            print("No notes found for this date.")

        for row in records:

            print("\nNote ID:", row[0])
            print("Title:", row[1])
            print("Category:", row[2])
            print("Content:", row[3])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Main Menu
def main():

    while True:

        print("\n====================================")
        print("      NOTES MANAGEMENT APPLICATION")
        print("====================================")

        print("1. Add New Note")
        print("2. View All Notes")
        print("3. Search Note by Title")
        print("4. Search Note by Category")
        print("5. Update Note")
        print("6. Delete Note")
        print("7. View Total Notes")
        print("8. View Notes by Date")
        print("9. Exit")

        choice = input("\nEnter your choice: ")

        if choice == "1":
            add_note()

        elif choice == "2":
            view_notes()

        elif choice == "3":
            search_by_title()

        elif choice == "4":
            search_by_category()

        elif choice == "5":
            update_note()

        elif choice == "6":
            delete_note()

        elif choice == "7":
            total_notes()

        elif choice == "8":
            notes_by_date()

        elif choice == "9":
            print("Thank you for using Notes Management Application!")
            break

        else:
            print("Invalid choice! Please try again.")


if __name__ == "__main__":
    main()
