import mysql.connector
from mysql.connector import Error


# Database Connection
def get_connection():

    try:

        connection = mysql.connector.connect(
            host="localhost",
            user="root",
            password="namesql@123",
            database="contact_book_db"
        )

        return connection

    except Error as e:

        print("Database Connection Error:", e)
        return None


# Add New Contact
def add_contact():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        print("\n========== ADD CONTACT ==========")

        name = input("Enter contact name: ").strip()
        phone = input("Enter phone number: ").strip()
        email = input("Enter email: ").strip()
        address = input("Enter address: ").strip()

        if not name or not phone:
            print("Name and phone number are required.")
            return

        if not phone.isdigit() or len(phone) != 10:
            print("Enter a valid 10-digit phone number.")
            return

        query = """
        INSERT INTO contacts
        (name, phone, email, address)
        VALUES (%s, %s, %s, %s)
        """

        values = (name, phone, email, address)

        cursor.execute(query, values)

        connection.commit()

        print("Contact added successfully!")

    except Error as e:

        if e.errno == 1062:
            print("This phone number already exists.")
        else:
            print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# View All Contacts
def view_contacts():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        query = "SELECT * FROM contacts ORDER BY contact_id"

        cursor.execute(query)

        records = cursor.fetchall()

        print("\n========== CONTACT LIST ==========")

        if not records:
            print("No contacts found.")

        for row in records:

            print("\nContact ID:", row[0])
            print("Name:", row[1])
            print("Phone:", row[2])
            print("Email:", row[3])
            print("Address:", row[4])

            print("----------------------------------")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Search Contact by Name
def search_by_name():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        name = input("Enter contact name: ").strip()

        query = """
        SELECT * FROM contacts
        WHERE name LIKE %s
        """

        cursor.execute(query, ("%" + name + "%",))

        records = cursor.fetchall()

        if not records:
            print("No matching contacts found.")

        for row in records:

            print("\nContact ID:", row[0])
            print("Name:", row[1])
            print("Phone:", row[2])
            print("Email:", row[3])
            print("Address:", row[4])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Search Contact by Phone
def search_by_phone():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        phone = input("Enter phone number: ").strip()

        query = """
        SELECT * FROM contacts
        WHERE phone = %s
        """

        cursor.execute(query, (phone,))

        record = cursor.fetchone()

        if record:

            print("\nContact ID:", record[0])
            print("Name:", record[1])
            print("Phone:", record[2])
            print("Email:", record[3])
            print("Address:", record[4])

        else:

            print("Contact not found.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Search Contact by Phone
def search_by_phone():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        phone = input("Enter phone number: ").strip()

        query = """
        SELECT * FROM contacts
        WHERE phone = %s
        """

        cursor.execute(query, (phone,))

        record = cursor.fetchone()

        if record:

            print("\nContact ID:", record[0])
            print("Name:", record[1])
            print("Phone:", record[2])
            print("Email:", record[3])
            print("Address:", record[4])

        else:

            print("Contact not found.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()

# Update Contact
def update_contact():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        contact_id = int(input("Enter contact ID: "))

        name = input("Enter new name: ").strip()
        phone = input("Enter new phone number: ").strip()
        email = input("Enter new email: ").strip()
        address = input("Enter new address: ").strip()

        if not name or not phone:
            print("Name and phone number are required.")
            return

        if not phone.isdigit() or len(phone) != 10:
            print("Enter a valid 10-digit phone number.")
            return

        query = """
        UPDATE contacts
        SET name=%s, phone=%s, email=%s, address=%s
        WHERE contact_id=%s
        """

        values = (name, phone, email, address, contact_id)

        cursor.execute(query, values)

        connection.commit()

        if cursor.rowcount > 0:
            print("Contact updated successfully!")
        else:
            print("Contact not found or no changes made.")

    except ValueError:

        print("Please enter a valid contact ID.")

    except Error as e:

        if e.errno == 1062:
            print("This phone number already belongs to another contact.")
        else:
            print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Delete Contact
def delete_contact():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        contact_id = int(input("Enter contact ID: "))

        confirm = input("Are you sure you want to delete? (yes/no): ")

        if confirm.lower() != "yes":
            print("Deletion cancelled.")
            return

        query = """
        DELETE FROM contacts
        WHERE contact_id=%s
        """

        cursor.execute(query, (contact_id,))

        connection.commit()

        if cursor.rowcount > 0:
            print("Contact deleted successfully!")
        else:
            print("Contact not found.")

    except ValueError:

        print("Please enter a valid contact ID.")

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()
# Total Contacts
def total_contacts():

    connection = get_connection()

    if connection is None:
        return

    cursor = connection.cursor()

    try:

        cursor.execute("SELECT COUNT(*) FROM contacts")

        result = cursor.fetchone()

        print("\nTotal Contacts:", result[0])

    except Error as e:

        print("Error:", e)

    finally:

        cursor.close()
        connection.close()


# Main Menu
def main():

    while True:

        print("\n====================================")
        print("       CONTACT BOOK APPLICATION")
        print("====================================")

        print("1. Add New Contact")
        print("2. View All Contacts")
        print("3. Search Contact by Name")
        print("4. Search Contact by Phone")
        print("5. Update Contact")
        print("6. Delete Contact")
        print("7. View Total Contacts")
        print("8. Exit")

        choice = input("\nEnter your choice: ")

        if choice == "1":
            add_contact()

        elif choice == "2":
            view_contacts()

        elif choice == "3":
            search_by_name()

        elif choice == "4":
            search_by_phone()

        elif choice == "5":
            update_contact()

        elif choice == "6":
            delete_contact()

        elif choice == "7":
            total_contacts()

        elif choice == "8":
            print("Thank you for using Contact Book!")
            break

        else:
            print("Invalid choice! Please try again.")


if __name__ == "__main__":
    main()