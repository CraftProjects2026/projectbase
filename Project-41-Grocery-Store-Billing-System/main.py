
import mysql.connector
from mysql.connector import Error
from datetime import datetime


# ==========================================
# DATABASE CONNECTION
# ==========================================

def get_connection():

    try:
        return mysql.connector.connect(
            host="localhost",
            user="root",
            password="namesql@123",
            database="grocery_store_db"
        )

    except Error as e:
        print("Database Connection Error:", e)
        return None


# ==========================================
# DISPLAY ALL PRODUCTS
# ==========================================

def view_products():

    conn = get_connection()

    if conn is None:
        return

    cursor = None

    try:

        cursor = conn.cursor()

        cursor.execute("SELECT * FROM products")
        products = cursor.fetchall()

        print("\n========== AVAILABLE PRODUCTS ==========")

        print("{:<5} {:<20} {:<15} {:<12} {:<10}".format(
            "ID", "Product", "Category", "Price", "Stock"
        ))

        for p in products:

            print("{:<5} {:<20} {:<15} {:<12} {:<10}".format(
                p[0], p[1], p[2] or "-", str(p[3]), p[4]
            ))

        if not products:
            print("No products available.")

    except Error as e:
        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        conn.close()


# ==========================================
# ADD NEW PRODUCT
# ==========================================

def add_product():

    name = input("Enter product name: ").strip()
    category = input("Enter category: ").strip()

    conn = None
    cursor = None

    try:

        price = float(input("Enter price: "))
        stock = int(input("Enter stock quantity: "))

        if not name or price < 0 or stock < 0:
            print("Please enter valid product details.")
            return

        conn = get_connection()

        if conn is None:
            return

        cursor = conn.cursor()

        query = """
        INSERT INTO products
        (product_name, category, price, stock_quantity)
        VALUES (%s, %s, %s, %s)
        """

        cursor.execute(query, (name, category, price, stock))

        conn.commit()

        print("Product added successfully!")

    except ValueError:
        print("Please enter valid numeric values.")

    except Error as e:
        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        if conn is not None and conn.is_connected():
            conn.close()


# ==========================================
# UPDATE PRODUCT
# ==========================================

def update_product():

    view_products()

    conn = None
    cursor = None

    try:

        product_id = int(input("\nEnter product ID to update: "))

        price = float(input("Enter new price: "))

        stock = int(input("Enter new stock quantity: "))

        if product_id <= 0 or price < 0 or stock < 0:
            print("Invalid product details.")
            return

        conn = get_connection()

        if conn is None:
            return

        cursor = conn.cursor()

        query = """
        UPDATE products
        SET price = %s, stock_quantity = %s
        WHERE product_id = %s
        """

        cursor.execute(query, (price, stock, product_id))

        conn.commit()

        if cursor.rowcount > 0:
            print("Product updated successfully!")
        else:
            print("Product not found.")

    except ValueError:
        print("Invalid input.")

    except Error as e:
        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        if conn is not None and conn.is_connected():
            conn.close()


# ==========================================
# GENERATE CUSTOMER BILL
# ==========================================

def generate_bill():

    customer_name = input("Enter customer name: ").strip()

    if not customer_name:
        print("Customer name cannot be empty.")
        return

    cart = []

    while True:

        view_products()

        try:

            product_id = int(input("\nEnter product ID (0 to finish): "))

            if product_id == 0:
                break

            if product_id < 0:
                print("Invalid product ID.")
                continue

            quantity = int(input("Enter quantity: "))

            if quantity <= 0:
                print("Quantity must be greater than zero.")
                continue

            conn = get_connection()

            if conn is None:
                return

            cursor = None

            try:

                cursor = conn.cursor()

                cursor.execute(
                    """
                    SELECT product_name, price, stock_quantity
                    FROM products
                    WHERE product_id = %s
                    """,
                    (product_id,)
                )

                product = cursor.fetchone()

            finally:

                if cursor is not None:
                    cursor.close()

                conn.close()

            if product is None:
                print("Product not found.")
                continue

            if quantity > product[2]:
                print("Insufficient stock!")
                continue

            # Check whether product already exists in cart
            existing_item = None

            for item in cart:

                if item["product_id"] == product_id:
                    existing_item = item
                    break

            if existing_item is not None:

                new_quantity = existing_item["quantity"] + quantity

                if new_quantity > product[2]:
                    print("Insufficient stock for total quantity!")
                    continue

                existing_item["quantity"] = new_quantity

                existing_item["subtotal"] = (
                    existing_item["price"] * new_quantity
                )

            else:

                cart.append({
                    "product_id": product_id,
                    "name": product[0],
                    "price": float(product[1]),
                    "quantity": quantity,
                    "subtotal": float(product[1]) * quantity
                })

            print("Product added to cart.")

        except ValueError:
            print("Please enter valid numbers.")

    if not cart:
        print("No products selected. Bill cancelled.")
        return

    total = sum(item["subtotal"] for item in cart)

    # Save bill and update stock in one transaction

    conn = get_connection()

    if conn is None:
        return

    cursor = None

    try:

        cursor = conn.cursor()

        # Lock products and verify current stock

        for item in cart:

            cursor.execute(
                """
                SELECT stock_quantity
                FROM products
                WHERE product_id = %s
                FOR UPDATE
                """,
                (item["product_id"],)
            )

            stock = cursor.fetchone()

            if stock is None or stock[0] < item["quantity"]:

                raise ValueError(
                    f"Insufficient stock for {item['name']}"
                )

        # Insert bill details

        cursor.execute(
            """
            INSERT INTO bills (customer_name, total_amount)
            VALUES (%s, %s)
            """,
            (customer_name, total)
        )

        bill_id = cursor.lastrowid

        # Insert bill items and update product stock

        for item in cart:

            cursor.execute(
                """
                INSERT INTO bill_items
                (bill_id, product_id, quantity, price, subtotal)
                VALUES (%s, %s, %s, %s, %s)
                """,
                (
                    bill_id,
                    item["product_id"],
                    item["quantity"],
                    item["price"],
                    item["subtotal"]
                )
            )

            cursor.execute(
                """
                UPDATE products
                SET stock_quantity = stock_quantity - %s
                WHERE product_id = %s
                AND stock_quantity >= %s
                """,
                (
                    item["quantity"],
                    item["product_id"],
                    item["quantity"]
                )
            )

            if cursor.rowcount == 0:
                raise ValueError(
                    f"Stock update failed for {item['name']}"
                )

        conn.commit()

        # PRINT CUSTOMER BILL

        print("\n========================================")
        print("             GROCERY STORE")
        print("========================================")

        print("Bill ID:", bill_id)
        print("Customer:", customer_name)

        print("Date:", datetime.now().strftime("%d-%m-%Y %H:%M"))

        print("----------------------------------------")

        print("{:<20} {:<8} {:<10} {:<10}".format(
            "Product", "Qty", "Price", "Amount"
        ))

        for item in cart:

            print("{:<20} {:<8} {:<10.2f} {:<10.2f}".format(
                item["name"],
                item["quantity"],
                item["price"],
                item["subtotal"]
            ))

        print("----------------------------------------")

        print("TOTAL AMOUNT: Rs.", round(total, 2))

        print("========================================")

        print("Thank you! Visit Again.")

    except (ValueError, Error) as error:

        conn.rollback()

        print("Unable to generate bill:", error)

    finally:

        if cursor is not None:
            cursor.close()

        if conn.is_connected():
            conn.close()


# ==========================================
# VIEW SALES HISTORY
# ==========================================

def view_sales():

    conn = get_connection()

    if conn is None:
        return

    cursor = None

    try:

        cursor = conn.cursor()

        query = """
        SELECT bill_id, customer_name, total_amount, bill_date
        FROM bills
        ORDER BY bill_date DESC
        """

        cursor.execute(query)

        records = cursor.fetchall()

        print("\n========== SALES HISTORY ==========")

        for bill in records:

            print("\nBill ID:", bill[0])
            print("Customer:", bill[1])
            print("Amount: Rs.", bill[2])
            print("Date:", bill[3])

        if not records:
            print("No sales records found.")

    except Error as e:
        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        conn.close()


# ==========================================
# VIEW INDIVIDUAL BILL
# ==========================================

def view_bill():

    conn = None
    cursor = None

    try:

        bill_id = int(input("Enter Bill ID: "))

        if bill_id <= 0:
            print("Invalid Bill ID.")
            return

        conn = get_connection()

        if conn is None:
            return

        cursor = conn.cursor()

        cursor.execute(
            """
            SELECT customer_name, total_amount, bill_date
            FROM bills
            WHERE bill_id = %s
            """,
            (bill_id,)
        )

        bill = cursor.fetchone()

        if bill is None:
            print("Bill not found.")
            return

        cursor.execute(
            """
            SELECT p.product_name, bi.quantity,
                   bi.price, bi.subtotal
            FROM bill_items bi
            JOIN products p ON bi.product_id = p.product_id
            WHERE bi.bill_id = %s
            """,
            (bill_id,)
        )

        items = cursor.fetchall()

        print("\n========== BILL DETAILS ==========")

        print("Bill ID:", bill_id)
        print("Customer:", bill[0])
        print("Date:", bill[2])

        print("----------------------------------")

        for item in items:

            print(
                item[0],
                "| Quantity:", item[1],
                "| Price:", item[2],
                "| Total:", item[3]
            )

        print("----------------------------------")

        print("Grand Total: Rs.", bill[1])

    except ValueError:
        print("Invalid Bill ID.")

    except Error as e:
        print("Error:", e)

    finally:

        if cursor is not None:
            cursor.close()

        if conn is not None and conn.is_connected():
            conn.close()


# ==========================================
# MAIN MENU
# ==========================================

def main():

    while True:

        print("\n================================")
        print("     GROCERY STORE BILLING")
        print("================================")

        print("1. View Products")
        print("2. Add Product")
        print("3. Update Product")
        print("4. Generate Customer Bill")
        print("5. View Sales History")
        print("6. View Individual Bill")
        print("7. Exit")

        choice = input("Enter your choice: ").strip()

        if choice == "1":

            view_products()

        elif choice == "2":

            add_product()

        elif choice == "3":

            update_product()

        elif choice == "4":

            generate_bill()

        elif choice == "5":

            view_sales()

        elif choice == "6":

            view_bill()

        elif choice == "7":

            print("Thank you for using Grocery Store Billing System!")

            break

        else:

            print("Invalid choice. Please try again.")


# ==========================================
# PROGRAM EXECUTION
# ==========================================

if __name__ == "__main__":

    main()
