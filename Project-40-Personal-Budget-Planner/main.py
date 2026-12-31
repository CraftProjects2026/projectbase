
import mysql.connector
from mysql.connector import Error
from datetime import datetime


# ==========================================
# DATABASE CONNECTION
# ==========================================

def get_connection():

    try:

        connection = mysql.connector.connect(
            host="localhost",
            user="root",
            password="namesql@123",
            database="budget_planner_db"
        )

        return connection

    except Error as e:

        print("Database Connection Error:", e)
        return None


# ==========================================
# SET MONTHLY BUDGET
# ==========================================

def set_budget():

    connection = get_connection()

    if connection is None:
        return

    cursor = None

    try:

        cursor = connection.cursor()

        print("\n========== SET MONTHLY BUDGET ==========")

        month = int(input("Enter month (1-12): "))
        year = int(input("Enter year: "))
        amount = float(input("Enter monthly budget: "))

        if month < 1 or month > 12 or year < 1 or amount <= 0:
            print("Please enter valid budget details.")
            return

        query = """
        INSERT INTO budgets
        (budget_month, budget_year, budget_amount)
        VALUES (%s, %s, %s)
        ON DUPLICATE KEY UPDATE
        budget_amount = VALUES(budget_amount)
        """

        cursor.execute(query, (month, year, amount))

        connection.commit()

        print("Monthly budget saved successfully!")

    except ValueError:

        print("Please enter valid numeric values.")

    except Error as e:

        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        connection.close()


# ==========================================
# ADD INCOME OR EXPENSE
# ==========================================

def add_transaction(transaction_type):

    connection = get_connection()

    if connection is None:
        return

    cursor = None

    try:

        cursor = connection.cursor()

        print("\n========== ADD TRANSACTION ==========")

        title = input("Enter transaction title: ").strip()

        amount = float(input("Enter amount: "))

        category = input("Enter category: ").strip()

        transaction_date = input(
            "Enter date (YYYY-MM-DD): "
        ).strip()

        description = input("Enter description: ").strip()

        datetime.strptime(transaction_date, "%Y-%m-%d")

        if not title or amount <= 0 or not category:
            print("Enter valid title, amount and category.")
            return

        query = """
        INSERT INTO transactions
        (title, amount, transaction_type, category,
         transaction_date, description)
        VALUES (%s, %s, %s, %s, %s, %s)
        """

        values = (
            title,
            amount,
            transaction_type,
            category,
            transaction_date,
            description
        )

        cursor.execute(query, values)

        connection.commit()

        print(transaction_type, "added successfully!")

    except ValueError:

        print("Invalid amount or date format.")

    except Error as e:

        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        connection.close()


# ==========================================
# VIEW ALL TRANSACTIONS
# ==========================================

def view_transactions():

    connection = get_connection()

    if connection is None:
        return

    cursor = None

    try:

        cursor = connection.cursor()

        query = """
        SELECT * FROM transactions
        ORDER BY transaction_date DESC
        """

        cursor.execute(query)

        records = cursor.fetchall()

        print("\n========== ALL TRANSACTIONS ==========")

        if not records:
            print("No transactions found.")

        for row in records:

            print("\nTransaction ID:", row[0])
            print("Title:", row[1])
            print("Amount: Rs.", row[2])
            print("Type:", row[3])
            print("Category:", row[4])
            print("Date:", row[5])
            print("Description:", row[6])

            print("------------------------------------")

    except Error as e:

        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        connection.close()


# ==========================================
# UPDATE TRANSACTION
# ==========================================

def update_transaction():

    connection = get_connection()

    if connection is None:
        return

    cursor = None

    try:

        cursor = connection.cursor()

        print("\n========== UPDATE TRANSACTION ==========")

        transaction_id = int(input("Enter transaction ID: "))

        if transaction_id <= 0:
            print("Invalid transaction ID.")
            return

        title = input("Enter new title: ").strip()

        amount = float(input("Enter new amount: "))

        category = input("Enter new category: ").strip()

        transaction_date = input(
            "Enter new date (YYYY-MM-DD): "
        ).strip()

        description = input("Enter new description: ").strip()

        datetime.strptime(transaction_date, "%Y-%m-%d")

        if not title or amount <= 0 or not category:
            print("Invalid title, amount or category.")
            return

        query = """
        UPDATE transactions
        SET title=%s,
            amount=%s,
            category=%s,
            transaction_date=%s,
            description=%s
        WHERE transaction_id=%s
        """

        values = (
            title,
            amount,
            category,
            transaction_date,
            description,
            transaction_id
        )

        cursor.execute(query, values)

        connection.commit()

        if cursor.rowcount > 0:
            print("Transaction updated successfully!")
        else:
            print("Transaction not found or no changes made.")

    except ValueError:

        print("Invalid transaction ID, amount or date.")

    except Error as e:

        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        connection.close()


# ==========================================
# DELETE TRANSACTION
# ==========================================

def delete_transaction():

    connection = get_connection()

    if connection is None:
        return

    cursor = None

    try:

        cursor = connection.cursor()

        print("\n========== DELETE TRANSACTION ==========")

        transaction_id = int(input("Enter transaction ID: "))

        if transaction_id <= 0:
            print("Invalid transaction ID.")
            return

        confirm = input("Confirm deletion? (yes/no): ").strip()

        if confirm.lower() != "yes":
            print("Deletion cancelled.")
            return

        query = """
        DELETE FROM transactions
        WHERE transaction_id=%s
        """

        cursor.execute(query, (transaction_id,))

        connection.commit()

        if cursor.rowcount > 0:
            print("Transaction deleted successfully!")
        else:
            print("Transaction not found.")

    except ValueError:

        print("Enter a valid transaction ID.")

    except Error as e:

        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        connection.close()


# ==========================================
# FINANCIAL SUMMARY
# ==========================================

def financial_summary():

    connection = get_connection()

    if connection is None:
        return

    cursor = None

    try:

        cursor = connection.cursor()

        print("\n========== FINANCIAL SUMMARY ==========")

        month = int(input("Enter month (1-12): "))
        year = int(input("Enter year: "))

        if month < 1 or month > 12 or year < 1:
            print("Invalid month or year.")
            return

        query = """
        SELECT
        SUM(CASE WHEN transaction_type='Income'
            THEN amount ELSE 0 END),
        SUM(CASE WHEN transaction_type='Expense'
            THEN amount ELSE 0 END)
        FROM transactions
        WHERE MONTH(transaction_date)=%s
        AND YEAR(transaction_date)=%s
        """

        cursor.execute(query, (month, year))

        result = cursor.fetchone()

        income = float(result[0] or 0)
        expense = float(result[1] or 0)

        print("\nTotal Income: Rs.", income)
        print("Total Expenses: Rs.", expense)
        print("Remaining Balance: Rs.", income - expense)

    except ValueError:

        print("Enter valid month and year.")

    except Error as e:

        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        connection.close()


# ==========================================
# CATEGORY-WISE EXPENSE REPORT
# ==========================================

def category_report():

    connection = get_connection()

    if connection is None:
        return

    cursor = None

    try:

        cursor = connection.cursor()

        print("\n========== CATEGORY-WISE EXPENSE ==========")

        month = int(input("Enter month (1-12): "))
        year = int(input("Enter year: "))

        if month < 1 or month > 12 or year < 1:
            print("Invalid month or year.")
            return

        query = """
        SELECT category, SUM(amount)
        FROM transactions
        WHERE transaction_type='Expense'
        AND MONTH(transaction_date)=%s
        AND YEAR(transaction_date)=%s
        GROUP BY category
        """

        cursor.execute(query, (month, year))

        records = cursor.fetchall()

        if not records:
            print("No expenses found.")

        for row in records:

            print(row[0], ": Rs.", row[1])

    except ValueError:

        print("Enter valid month and year.")

    except Error as e:

        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        connection.close()


# ==========================================
# MONTHLY BUDGET REPORT
# ==========================================

def monthly_budget_report():

    connection = get_connection()

    if connection is None:
        return

    cursor = None

    try:

        cursor = connection.cursor()

        print("\n========== MONTHLY BUDGET REPORT ==========")

        month = int(input("Enter month (1-12): "))
        year = int(input("Enter year: "))

        if month < 1 or month > 12 or year < 1:
            print("Invalid month or year.")
            return

        cursor.execute(
            """
            SELECT budget_amount
            FROM budgets
            WHERE budget_month=%s AND budget_year=%s
            """,
            (month, year)
        )

        budget_record = cursor.fetchone()

        if budget_record is None:
            print("Monthly budget not set.")
            return

        budget = float(budget_record[0])

        cursor.execute(
            """
            SELECT COALESCE(SUM(amount), 0)
            FROM transactions
            WHERE transaction_type='Expense'
            AND MONTH(transaction_date)=%s
            AND YEAR(transaction_date)=%s
            """,
            (month, year)
        )

        expense = float(cursor.fetchone()[0])

        remaining = budget - expense

        print("\nTotal Budget: Rs.", budget)
        print("Total Expenses: Rs.", expense)
        print("Remaining Budget: Rs.", remaining)

        if remaining < 0:
            print("Warning: Monthly budget exceeded!")
        else:
            print("You are within your monthly budget.")

    except ValueError:

        print("Enter valid month and year.")

    except Error as e:

        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        connection.close()


# ==========================================
# MAIN MENU
# ==========================================

def main():

    while True:

        print("\n====================================")
        print("       PERSONAL BUDGET PLANNER")
        print("====================================")

        print("1. Set Monthly Budget")
        print("2. Add Income")
        print("3. Add Expense")
        print("4. View All Transactions")
        print("5. Update Transaction")
        print("6. Delete Transaction")
        print("7. Financial Summary")
        print("8. Category-wise Expense Report")
        print("9. Monthly Budget Report")
        print("10. Exit")

        choice = input("\nEnter your choice: ").strip()

        if choice == "1":
            set_budget()

        elif choice == "2":
            add_transaction("Income")

        elif choice == "3":
            add_transaction("Expense")

        elif choice == "4":
            view_transactions()

        elif choice == "5":
            update_transaction()

        elif choice == "6":
            delete_transaction()

        elif choice == "7":
            financial_summary()

        elif choice == "8":
            category_report()

        elif choice == "9":
            monthly_budget_report()

        elif choice == "10":
            print("Thank you for using Personal Budget Planner!")
            break

        else:
            print("Invalid choice! Please try again.")


# ==========================================
# PROGRAM EXECUTION
# ==========================================

if __name__ == "__main__":
    main()
