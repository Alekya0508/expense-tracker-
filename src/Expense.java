// Expense.java
public class Expense {
    private int id;
    private String category;
    private double amount;
    private String date;
    
    public Expense(int id, String category, double amount, String date) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }
    
    // Getters
    public int getId() { return id; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    
    // Convert to file format: id|category|amount|date
    public String toFileString() {
        return id + "|" + category + "|" + amount + "|" + date;
    }
    
    // Convert to JSON format
    public String toJson() {
        return String.format("{\"id\":%d,\"category\":\"%s\",\"amount\":%.2f,\"date\":\"%s\"}", 
                           id, category, amount, date);
    }
    
    // Create from file format
    public static Expense fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Expense(
            Integer.parseInt(parts[0]),
            parts[1],
            Double.parseDouble(parts[2]),
            parts[3]
        );
    }
    
    @Override
    public String toString() {
        return String.format("Expense[id=%d, category=%s, amount=%.2f, date=%s]", 
                           id, category, amount, date);
    }
}