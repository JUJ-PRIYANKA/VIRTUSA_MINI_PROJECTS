import csv
import os
from collections import defaultdict
from datetime import datetime

class smart_expense_tracker:
    COMMON_CATEGORIES = ['Food', 'Transport','Groceries','Rent', 'Entertainment', 'Utilities', 'Health', 'Education', 'Miscellaneous']
    def __init__(self, filename='expenses.csv'):
        self.file_name = filename
        self.fieldnames = ['Date', 'Amount', 'Category', 'Description']
        self.initialize_file()

    def initialize_file(self):
        if not os.path.exists(self.file_name):
            with open(self.file_name, mode='w', newline='') as file:
                writer = csv.DictWriter(file, fieldnames=self.fieldnames)
                writer.writeheader()    

    def is_valid_date(self, date_str):
        try:
            datetime.strptime(date_str, '%Y-%m-%d')
            return True
        except ValueError:
            return False
    
    def is_valid_month(self, month_str):
        try:
            datetime.strptime(month_str, '%Y-%m')
            return True
        except ValueError:
            return False
    
    def add_expense(self):
        date_input = input("Enter the date (YYYY-MM-DD): ")
        if not date_input:
            date_input = datetime.now().strftime('%Y-%m-%d')
        while not self.is_valid_date(date_input):
            print("Invalid date format. Please enter in YYYY-MM-DD format.")
            date_input = input("Enter the date (YYYY-MM-DD): ")
        
        print("Common categories: ", ", ".join(self.COMMON_CATEGORIES))
        category = input("Enter the category: ").strip().title()
        while not category:
            category = input("Category cannot be empty. Please enter the category: ").strip().title()
        
        while True:
            amount_input = input("Enter the amount: ").strip()
            try:
                amount = float(amount_input)
                if amount <= 0:
                    print("Amount must be a positive number.")
                    continue
                break
            except ValueError:
                print("Invalid amount. Please enter a numeric value.")

        description = input("Enter a description (optional): ").strip()
        if not description:
            description = "-"
        with open(self.file_name, mode='a', newline='') as file:
            writer = csv.DictWriter(file, fieldnames=self.fieldnames)
            writer.writerow({'Date': date_input, 'Amount': amount, 'Category': category, 'Description': description})

        print("Expense added successfully!")

    def load_expenses(self):
        expenses = []
        if not os.path.exists(self.file_name):
            return expenses
        with open(self.file_name,mode ='r',newline = '',encoding = 'utf-8') as file:
            reader = csv.DictReader(file)
            for row in reader:
                try:
                    expense = {
                        "date" : datetime.strptime(row['Date'], '%Y-%m-%d'),
                        "amount" : float(row['Amount']),   
                        "category" : row['Category'].strip().title(),
                        "description" : row['Description'].strip()
                    }
                    expenses.append(expense)
                except (ValueError, KeyError):
                    continue
        return expenses
    
    def view_all_expenses(self):
        expenses = self.load_expenses()
        if not expenses:
            print("No expenses found.")
            return
        
        expenses.sort(key=lambda x: x['date'], reverse=True)
        print(f"{'Date':<12} {'Amount':<10} {'Category':<15} {'Description'}")
        print("-" * 65)

        total = 0
        for exp in expenses:
            print(f"{exp['date'].strftime('%Y-%m-%d'):<12} ${exp['amount']:<10.2f} {exp['category']:<15} {exp['description']}")
            total += exp['amount'] 
        print("-" * 65)
        print(f"{'Total':<27} ${total:.2f}")

    def get_monthly_summary(self):
        expenses = self.load_expenses()
        year,month = map(int,input("Enter the month and year (YYYY-MM): ").split('-'))

        filtered = [exp for exp in expenses if exp['date'].year == year and exp['date'].month == month]
        return filtered
    
    def monthly_summary(self):
        month_text = input("Enter the month and year (YYYY-MM): ")
        while not self.is_valid_month(month_text):
            print("Invalid month format. Please enter in YYYY-MM format.")
            month_text = input("Enter the month and year (YYYY-MM): ")
        monthly_expenses = self.get_monthly_expenses(month_text)
        if not monthly_expenses:
            print("No expenses found for this month.")
            return

        total_expenses = sum(exp['amount'] for exp in monthly_expenses)
        total_entries = len(monthly_expenses)
        average_expense = total_expenses / total_entries if total_entries > 0 else 0
        category_totals = defaultdict(float)
        for exp in monthly_expenses:
            category_totals[exp['category']] += exp['amount']
        
        highest_category, highest_amount = max(category_totals.items(), key=lambda x: x[1])
        largest_single_expense = max(monthly_expenses, key=lambda x: x['amount'])   
        print(f"Monthly Summary for {month_text}:")
        print(f"Total Expenses: ${total_expenses:.2f}")
        print(f"Average Expense: ${average_expense:.2f}")
        print(f"Highest Spending Category: {highest_category} (${highest_amount:.2f})")
        print(f"Largest Single Expense: ${largest_single_expense['amount']:.2f} on {largest_single_expense['date'].strftime('%Y-%m-%d')} ({largest_single_expense['category']}) - {largest_single_expense['description']}")
        print("Category Breakdown:")
        print("-"*50)
        print(f"{'Category':<20} {'Amount':<12} {'Percentage'}")
        print("-"*50)
        sorted_categories = sorted(category_totals.items(), key=lambda x: x[1], reverse=True)
        for category, amount in sorted_categories:
            percentage = (amount / total_expenses) * 100 if total_expenses > 0 else 0
            print(f"{category:<20} ${amount:<12.2f} {percentage:.2f}%")
        print("insights &suggestions")
        print("-"*50)
        self.print_insights(category_totals, total_expenses,largest_single_expense)
        print()

    def print_insights(self, category_totals, total_expenses, largest_single_expense):
        sorted_categories = sorted(category_totals.items(), key=lambda x: x[1], reverse=True)
        top__category , top_amount = sorted_categories[0]
        top_share = (top_amount / total_expenses) * 100 if total_expenses > 0 else 0
        print(f"1. Your highest spending category is '{top__category}' which accounts for {top_share:.2f}% of your total expenses. Consider reviewing your spending in this category to identify potential savings.")
        if largest_single_expense['amount'] > (total_expenses * 0.3):
            print(f"2. You had a large single expense of ${largest_single_expense['amount']:.2f} on {largest_single_expense['date'].strftime('%Y-%m-%d')} in the category '{largest_single_expense['category']}'. Consider evaluating if this expense was necessary and if there are ways to reduce similar expenses in the future.")
        if top_share >= 40:
            print(f"3. '{top__category}' accounts for a significant portion of your expenses.")
        else:
            print(f"3. Your expenses are relatively well-distributed across categories, which is a good sign of balanced spending.")    
        
        if len(sorted_categories)>1:
            second_category, second_amount = sorted_categories[1]
            second_share = (second_amount / total_expenses) * 100 if total_expenses > 0 else 0
            print(f"4. Your second highest spending category is '{second_category}' which accounts for {second_share:.2f}% of your total expenses. It may also be worth reviewing this category for potential savings opportunities.")  
            print("5. Review large one time purchases and repeated non-essential expenses to identify areas where you can cut back and save money.  ")
    
    def highest_spending_category(self):
        month_text = input("Enter the month and year (YYYY-MM): ")
        while not self.is_valid_month(month_text):
            print("Invalid month format. Please enter in YYYY-MM format.")
            month_text = input("Enter the month and year (YYYY-MM): ")  
        monthly_expenses = self.get_monthly_expenses(month_text)
        if not monthly_expenses:
            print("No expenses found for this month.")
            return
        category_totals = defaultdict(float)
        for exp in monthly_expenses:
            category_totals[exp['category']] += exp['amount']
        highest_category, highest_amount = max(category_totals.items(), key=lambda x: x[1])
        print(f"Highest Spending Category for {month_text}: {highest_category} (${highest_amount:.2f})")
    
    def generate_pie_chart(self):
        try:
            import matplotlib.pyplot as plt
        except ImportError:
            print("Matplotlib is not installed. Please install it to use this feature.")
            return
        
        month_text = input("Enter the month and year (YYYY-MM): ")
        while not self.is_valid_month(month_text):
            print("Invalid month format. Please enter in YYYY-MM format.")
            month_text = input("Enter the month and year (YYYY-MM): ")  
        monthly_expenses = self.get_monthly_expenses(month_text)
        if not monthly_expenses:
            print("No expenses found for this month.")
            return
        
        category_totals = defaultdict(float)
        for exp in monthly_expenses:
            category_totals[exp['category']] += exp['amount']
        
        labels = list(category_totals.keys())
        sizes = list(category_totals.values())
        
        plt.figure(figsize=(8, 8))
        plt.pie(sizes, labels=labels, autopct='%1.1f%%', startangle=140)
        plt.title(f'Expense Distribution for {month_text}')
        plt.axis('equal')
        plt.show()
        print()
     
    def get_monthly_expenses(self, month_text):
        expenses = self.load_expenses()
        year, month = map(int, month_text.split('-'))
        filtered = [exp for exp in expenses if exp['date'].year == year and exp['date'].month == month]
        return filtered 

    def run(self):
        while True:
            print("\nSmart Expense Tracker")
            print("1. Add Expense")
            print("2. View All Expenses")
            print("3. Monthly Summary")
            print("4. Highest Spending Category")
            print("5. Generate Pie Chart")
            print("6. Exit")
            choice = input("Enter your choice: ")
            if choice == '1':
                self.add_expense()
            elif choice == '2':
                self.view_all_expenses()
            elif choice == '3':
                self.monthly_summary()
            elif choice == '4':
                self.highest_spending_category()
            elif choice == '5':
                self.generate_pie_chart()
            elif choice == '6':
                print("Exiting Smart Expense Tracker. Goodbye!")
                break
            else:
                print("Invalid choice. Please try again.")


if __name__ == "__main__":
    tracker = smart_expense_tracker()
    tracker.run()
    