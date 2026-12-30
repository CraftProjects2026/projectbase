
import mysql.connector
from mysql.connector import Error
from datetime import date, datetime


# Database Connection
def get_connection():

    try:

        connection = mysql.connector.connect(
            host="localhost",
            user="root",
            password="namesql@123",
            database="birthday_db"
        )

        return connection

    except Error as e:

        print("Database Connection Error:", e)
        return None


# Add Birthday
def add_birthday():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        print("\n========== ADD BIRTHDAY ==========")

        name = input("Enter person name: ").strip()
        phone = input("Enter phone number: ").strip()
        email = input("Enter email: ").strip()
        birth_date = input("Enter birth date (YYYY-MM-DD): ").strip()
        relation = input("Enter relationship: ").strip()

        if not name or not birth_date:
            print("Name and birth date are required.")
            return

        parsed_date = datetime.strptime(
            birth_date, "%Y-%m-%d"
        ).date()

        if parsed_date > date.today():
            print("Birth date cannot be in the future.")
            return

        query = """
        INSERT INTO birthdays
        (person_name, phone, email, birth_date, relation)
        VALUES (%s, %s, %s, %s, %s)
        """

        values = (name, phone, email, birth_date, relation)

        cursor.execute(query, values)

        connection.commit()

        print("Birthday details added successfully!")

    except ValueError:

        print("Invalid date! Use YYYY-MM-DD.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# View All Birthdays
def view_birthdays():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        query = """
        SELECT * FROM birthdays
        ORDER BY MONTH(birth_date), DAY(birth_date)
        """

        cursor.execute(query)

        records = cursor.fetchall()

        print("\n========== ALL BIRTHDAYS ==========")

        if not records:
            print("No birthday records found.")

        for row in records:

            print("\nBirthday ID:", row[0])
            print("Name:", row[1])
            print("Phone:", row[2])
            print("Email:", row[3])
            print("Birth Date:", row[4])
            print("Relationship:", row[5])

            print("----------------------------------")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Search Birthday by Name
def search_birthday():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        name = input("Enter person name: ").strip()

        query = """
        SELECT * FROM birthdays
        WHERE person_name LIKE %s
        """

        cursor.execute(query, ("%" + name + "%",))

        records = cursor.fetchall()

        if not records:
            print("No matching birthday found.")

        for row in records:

            print("\nBirthday ID:", row[0])
            print("Name:", row[1])
            print("Phone:", row[2])
            print("Email:", row[3])
            print("Birth Date:", row[4])
            print("Relationship:", row[5])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Update Birthday
def update_birthday():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        birthday_id = int(input("Enter birthday ID: "))

        name = input("Enter new name: ").strip()
        phone = input("Enter new phone: ").strip()
        email = input("Enter new email: ").strip()
        birth_date = input("Enter new birth date (YYYY-MM-DD): ").strip()
        relation = input("Enter new relationship: ").strip()

        parsed_date = datetime.strptime(
            birth_date, "%Y-%m-%d"
        ).date()

        if not name:
            print("Name is required.")
            return

        if parsed_date > date.today():
            print("Birth date cannot be in the future.")
            return

        query = """
        UPDATE birthdays
        SET person_name=%s,
            phone=%s,
            email=%s,
            birth_date=%s,
            relation=%s
        WHERE birthday_id=%s
        """

        values = (
            name, phone, email, birth_date,
            relation, birthday_id
        )

        cursor.execute(query, values)

        connection.commit()

        if cursor.rowcount > 0:
            print("Birthday details updated successfully!")
        else:
            print("Birthday ID not found or no changes made.")

    except ValueError:

        print("Invalid ID or date format.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Delete Birthday
def delete_birthday():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        birthday_id = int(input("Enter birthday ID: "))

        confirm = input("Are you sure? (yes/no): ")

        if confirm.lower() != "yes":
            print("Deletion cancelled.")
            return

        query = """
        DELETE FROM birthdays
        WHERE birthday_id=%s
        """

        cursor.execute(query, (birthday_id,))

        connection.commit()

        if cursor.rowcount > 0:
            print("Birthday deleted successfully!")
        else:
            print("Birthday not found.")

    except ValueError:

        print("Enter a valid birthday ID.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Today's Birthdays
def todays_birthdays():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        today = date.today()

        query = """
        SELECT person_name, phone, email, birth_date, relation
        FROM birthdays
        WHERE MONTH(birth_date) = %s
        AND DAY(birth_date) = %s
        """

        cursor.execute(query, (today.month, today.day))

        records = cursor.fetchall()

        print("\n========== TODAY'S BIRTHDAYS ==========")

        if not records:
            print("No birthdays today.")

        for row in records:

            print("\nName:", row[0])
            print("Phone:", row[1])
            print("Email:", row[2])
            print("Birth Date:", row[3])
            print("Relationship:", row[4])

            print("Wish them a very Happy Birthday!")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Upcoming Birthdays (Next 30 Days)
def upcoming_birthdays():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        today = date.today()

        # Handles birthdays across December and January.
        query = """
        SELECT person_name, phone, birth_date, relation,
               CASE
                   WHEN DATE_FORMAT(
                       STR_TO_DATE(
                           CONCAT(YEAR(CURDATE()), '-',
                                  DATE_FORMAT(birth_date, '%m-%d')),
                           '%Y-%m-%d'
                       ), '%m-%d'
                   ) >= DATE_FORMAT(CURDATE(), '%m-%d')
                   THEN DATE_FORMAT(birth_date, '%m-%d')
                   ELSE DATE_FORMAT(birth_date, '%m-%d')
               END AS birthday_month_day
        FROM birthdays
        """

        cursor.execute(query)

        records = cursor.fetchall()

        upcoming = []

        for row in records:

            name, phone, birth_date, relation, _ = row

            try:
                next_birthday = date(
                    today.year, birth_date.month, birth_date.day
                )

            except ValueError:
                # Treat February 29 birthdays as February 28
                # in non-leap years for this reminder application.
                next_birthday = date(today.year, 2, 28)

            # Corrected indentation
            if next_birthday < today:

                try:
                    next_birthday = date(
                        today.year + 1,
                        birth_date.month,
                        birth_date.day
                    )

                except ValueError:
                    next_birthday = date(today.year + 1, 2, 28)

            days_left = (next_birthday - today).days

            if 0 <= days_left <= 30:
                upcoming.append(
                    (days_left, name, phone, birth_date, relation)
                )

        upcoming.sort(key=lambda item: item[0])

        print("\n========== UPCOMING BIRTHDAYS ==========")

        if not upcoming:
            print("No upcoming birthdays in the next 30 days.")

        for item in upcoming:

            days_left, name, phone, birth_date, relation = item

            print("\nName:", name)
            print("Phone:", phone)
            print("Birth Date:", birth_date)
            print("Relationship:", relation)
            print("Days Remaining:", days_left)

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Total Contacts
def total_birthdays():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        cursor.execute("SELECT COUNT(*) FROM birthdays")

        result = cursor.fetchone()

        print("\nTotal Birthday Contacts:", result[0])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Main Menu
def main():

    while True:

        print("\n====================================")
        print("      BIRTHDAY REMINDER APPLICATION")
        print("====================================")

        print("1. Add Birthday")
        print("2. View All Birthdays")
        print("3. Search Birthday by Name")
        print("4. Update Birthday")
        print("5. Delete Birthday")
        print("6. View Today's Birthdays")
        print("7. View Upcoming Birthdays")
        print("8. View Total Contacts")
        print("9. Exit")

        choice = input("\nEnter your choice: ")

        if choice == "1":
            add_birthday()

        elif choice == "2":
            view_birthdays()

        elif choice == "3":
            search_birthday()

        elif choice == "4":
            update_birthday()

        elif choice == "5":
            delete_birthday()

        elif choice == "6":
            todays_birthdays()

        elif choice == "7":
            upcoming_birthdays()

        elif choice == "8":
            total_birthdays()

        elif choice == "9":
            print("Thank you for using Birthday Reminder Application!")
            break

        else:
            print("Invalid choice! Please try again.")


if __name__ == "__main__":
    main()
