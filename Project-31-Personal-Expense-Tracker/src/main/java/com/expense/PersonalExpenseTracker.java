package com.expense;

import java.util.Scanner;

public class PersonalExpenseTracker {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        TransactionDAO dao = new TransactionDAO();
int choice = 0;

        do {

            System.out.println("\n==================================");
            System.out.println("       PERSONAL EXPENSE TRACKER");
            System.out.println("==================================");

            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View All Transactions");
            System.out.println("4. Update Transaction");
            System.out.println("5. Delete Transaction");
            System.out.println("6. Search by Category");
            System.out.println("7. Monthly Expense Report");
            System.out.println("8. Category-wise Expense Report");
            System.out.println("9. Financial Summary");
            System.out.println("10. Exit");

            System.out.print("\nEnter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {

                case 1:
                    dao.addTransaction("Income");
                    break;

                case 2:
                    dao.addTransaction("Expense");
                    break;

                case 3:
                    dao.viewTransactions();
                    break;

                case 4:
                    dao.updateTransaction();
                    break;

                case 5:
                    dao.deleteTransaction();
                    break;

                case 6:
                    dao.searchByCategory();
                    break;

                case 7:
                    dao.monthlyReport();
                    break;

                case 8:
                    dao.categoryReport();
                    break;

                case 9:
                    dao.financialSummary();
                    break;

                case 10:
                    System.out.println("Thank you for using Expense Tracker!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 10);

        sc.close();
    }
}