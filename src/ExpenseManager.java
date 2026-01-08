// ExpenseManager.java
import java.io.*;
import java.util.*;

public class ExpenseManager {
    private static final String FILE_NAME = "expenses.txt";
    private List<Expense> expenses;
    private int nextId;
    
    public ExpenseManager() {
        expenses = new ArrayList<>();
        loadExpenses();
    }
    
    // Load expenses from file
    private void loadExpenses() {
        File file = new File(FILE_NAME);
        
        if (!file.exists()) {
            System.out.println("No existing data file. Creating with seed data...");
            initializeSeedData();
            saveExpenses();
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    expenses.add(Expense.fromFileString(line));
                }
            }
            
            // Set next ID
            nextId = expenses.isEmpty() ? 1 : 
                     expenses.stream().mapToInt(Expense::getId).max().getAsInt() + 1;
            
            System.out.println("Loaded " + expenses.size() + " expenses from file");
        } catch (IOException e) {
            System.err.println("Error loading expenses: " + e.getMessage());
            initializeSeedData();
        }
    }
    
    // Save expenses to file
    private void saveExpenses() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Expense expense : expenses) {
                writer.println(expense.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error saving expenses: " + e.getMessage());
        }
    }
    
    // Initialize with seed data
    private void initializeSeedData() {
        expenses.clear();
        expenses.add(new Expense(1, "Food", 45.50, "2025-01-01"));
        expenses.add(new Expense(2, "Transportation", 30.00, "2025-01-02"));
        expenses.add(new Expense(3, "Entertainment", 60.00, "2025-01-03"));
        expenses.add(new Expense(4, "Food", 25.75, "2025-01-04"));
        expenses.add(new Expense(5, "Bills", 120.00, "2025-01-05"));
        nextId = 6;
        System.out.println("Initialized with 5 seed expenses");
    }
    
    // Get all expenses
    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }
    
    // Add new expense
    public Expense addExpense(String category, double amount, String date) {
        Expense expense = new Expense(nextId++, category, amount, date);
        expenses.add(expense);
        saveExpenses();
        System.out.println("Added: " + expense);
        return expense;
    }
    
    // Delete expense by ID
    public boolean deleteExpense(int id) {
        boolean removed = expenses.removeIf(e -> e.getId() == id);
        if (removed) {
            saveExpenses();
            System.out.println("Deleted expense with ID: " + id);
        } else {
            System.out.println("Expense not found with ID: " + id);
        }
        return removed;
    }
    
    // Calculate total expenses
    public double getTotalExpense() {
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }
    
    // Get expenses grouped by category
    public Map<String, Double> getExpensesByCategory() {
        Map<String, Double> categoryMap = new HashMap<>();
        for (Expense expense : expenses) {
            categoryMap.merge(expense.getCategory(), expense.getAmount(), Double::sum);
        }
        return categoryMap;
    }
    
    // Get expense trend (by date)
    public Map<String, Double> getExpenseTrend() {
        Map<String, Double> trendMap = new TreeMap<>();
        for (Expense expense : expenses) {
            trendMap.merge(expense.getDate(), expense.getAmount(), Double::sum);
        }
        return trendMap;
    }
    
    // Get highest spending category
    public String getHighestCategory() {
        Map<String, Double> byCategory = getExpensesByCategory();
        if (byCategory.isEmpty()) {
            return "None";
        }
        
        return byCategory.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(entry -> entry.getKey() + " ($" + String.format("%.2f", entry.getValue()) + ")")
            .orElse("None");
    }
    
    // Get lowest spending category
    public String getLowestCategory() {
        Map<String, Double> byCategory = getExpensesByCategory();
        if (byCategory.isEmpty()) {
            return "None";
        }
        
        return byCategory.entrySet().stream()
            .min(Map.Entry.comparingByValue())
            .map(entry -> entry.getKey() + " ($" + String.format("%.2f", entry.getValue()) + ")")
            .orElse("None");
    }
    
    // Get statistics as JSON string
    public String getStatisticsJson() {
        StringBuilder json = new StringBuilder("{");
        
        // Total
        json.append("\"total\":").append(String.format("%.2f", getTotalExpense())).append(",");
        
        // Highest and Lowest
        json.append("\"highest\":\"").append(getHighestCategory()).append("\",");
        json.append("\"lowest\":\"").append(getLowestCategory()).append("\",");
        
        // By Category
        json.append("\"byCategory\":{");
        Map<String, Double> byCategory = getExpensesByCategory();
        int count = 0;
        for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
            if (count++ > 0) json.append(",");
            json.append("\"").append(entry.getKey()).append("\":")
                .append(String.format("%.2f", entry.getValue()));
        }
        json.append("},");
        
        // Trend
        json.append("\"trend\":{");
        Map<String, Double> trend = getExpenseTrend();
        count = 0;
        for (Map.Entry<String, Double> entry : trend.entrySet()) {
            if (count++ > 0) json.append(",");
            json.append("\"").append(entry.getKey()).append("\":")
                .append(String.format("%.2f", entry.getValue()));
        }
        json.append("}");
        
        json.append("}");
        return json.toString();
    }
    
    // Get all expenses as JSON array string
    public String getAllExpensesJson() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < expenses.size(); i++) {
            if (i > 0) json.append(",");
            json.append(expenses.get(i).toJson());
        }
        json.append("]");
        return json.toString();
    }
    
    // Print summary to console
    public void printSummary() {
        System.out.println("\n=== EXPENSE SUMMARY ===");
        System.out.println("Total Expenses: $" + String.format("%.2f", getTotalExpense()));
        System.out.println("Highest Spending: " + getHighestCategory());
        System.out.println("Lowest Spending: " + getLowestCategory());
        
        System.out.println("\nBy Category:");
        Map<String, Double> byCategory = getExpensesByCategory();
        for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
            System.out.println("  " + entry.getKey() + ": $" + String.format("%.2f", entry.getValue()));
        }
        
        System.out.println("\nAll Expenses:");
        for (Expense expense : expenses) {
            System.out.println("  " + expense);
        }
        System.out.println("======================\n");
    }
}