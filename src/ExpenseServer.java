// ExpenseServer.java
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;

public class ExpenseServer {
    private static final int PORT = 8000;
    private static ExpenseManager manager = new ExpenseManager();
    
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Routes
        server.createContext("/", new HomeHandler());
        server.createContext("/api/expenses", new ExpensesHandler());
        server.createContext("/api/stats", new StatsHandler());
        server.createContext("/style.css", new StaticFileHandler("web/style.css", "text/css"));
        server.createContext("/script.js", new StaticFileHandler("web/script.js", "application/javascript"));
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("=====================================");
        System.out.println("Expense Tracker Server Running");
        System.out.println("Open: http://localhost:" + PORT);
        System.out.println("=====================================");
    }
    
    // Serve home page
    static class HomeHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String html = getHTMLContent();
            sendResponse(exchange, 200, html, "text/html");
        }
    }
    
    // Handle expense API requests
    static class ExpensesHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            
            if (method.equals("GET")) {
                handleGet(exchange);
            } else if (method.equals("POST")) {
                handlePost(exchange);
            } else if (method.equals("DELETE")) {
                handleDelete(exchange);
            }
        }
        
        private void handleGet(HttpExchange exchange) throws IOException {
            String json = manager.getAllExpensesJson();
            sendResponse(exchange, 200, json, "application/json");
        }
        
        private void handlePost(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            
            // Parse JSON manually
            String category = extractValue(body, "category");
            double amount = Double.parseDouble(extractValue(body, "amount"));
            String date = extractValue(body, "date");
            
            Expense expense = manager.addExpense(category, amount, date);
            sendResponse(exchange, 201, expense.toJson(), "application/json");
        }
        
        private void handleDelete(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            int id = Integer.parseInt(query.split("=")[1]);
            
            boolean deleted = manager.deleteExpense(id);
            String response = deleted ? "{\"success\":true}" : "{\"success\":false}";
            sendResponse(exchange, 200, response, "application/json");
        }
    }
    
    // Handle statistics requests
    static class StatsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if (exchange.getRequestMethod().equals("GET")) {
                String json = manager.getStatisticsJson();
                sendResponse(exchange, 200, json, "application/json");
            }
        }
    }
    
    // Serve static files (CSS, JS)
    static class StaticFileHandler implements HttpHandler {
        private String filePath;
        private String contentType;
        
        public StaticFileHandler(String filePath, String contentType) {
            this.filePath = filePath;
            this.contentType = contentType;
        }
        
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String content = new String(Files.readAllBytes(Paths.get(filePath)));
                sendResponse(exchange, 200, content, contentType);
            } catch (IOException e) {
                // Return embedded content as fallback
                String content = getEmbeddedContent(filePath);
                sendResponse(exchange, 200, content, contentType);
            }
        }
    }
    
    // Utility methods
    private static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int length;
        while ((length = is.read(buffer)) != -1) {
            baos.write(buffer, 0, length);
        }
        return baos.toString("UTF-8");
    }
    
    private static String extractValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"?([^,}\"]+)\"?";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? m.group(1).trim() : "";
    }
    
    private static void sendResponse(HttpExchange exchange, int code, String response, String contentType) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] bytes = response.getBytes("UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
    
    private static String getEmbeddedContent(String path) {
        if (path.contains("style.css")) return getCSSContent();
        if (path.contains("script.js")) return getJSContent();
        return "";
    }
    
    private static String getHTMLContent() {
        return "<!DOCTYPE html><html><head><title>Expense Tracker</title>" +
               "<link rel='stylesheet' href='style.css'></head><body>" +
               "<div class='container'>" +
               "<h1>Expense Tracker</h1>" +
               "<div class='form-box'><h2>Add Expense</h2>" +
               "<form id='expenseForm'>" +
               "<select id='category' required>" +
               "<option value=''>Select Category</option>" +
               "<option value='Food'>Food</option>" +
               "<option value='Transportation'>Transportation</option>" +
               "<option value='Entertainment'>Entertainment</option>" +
               "<option value='Shopping'>Shopping</option>" +
               "<option value='Bills'>Bills</option>" +
               "<option value='Healthcare'>Healthcare</option>" +
               "<option value='Other'>Other</option>" +
               "</select>" +
               "<input type='number' id='amount' placeholder='Amount' step='0.01' required>" +
               "<input type='date' id='date' required>" +
               "<button type='submit'>Add</button>" +
               "</form></div>" +
               "<div class='stats-box'><h2>Statistics</h2>" +
               "<div class='stat'><strong>Total:</strong> $<span id='total'>0.00</span></div>" +
               "<div class='stat'><strong>Highest:</strong> <span id='highest'>-</span></div>" +
               "<div class='stat'><strong>Lowest:</strong> <span id='lowest'>-</span></div>" +
               "</div>" +
               "<div class='category-box'><h3>By Category</h3><div id='categoryList'></div></div>" +
               "<div class='table-box'><h2>Expenses</h2>" +
               "<table id='expenseTable'><thead><tr>" +
               "<th>Date</th><th>Category</th><th>Amount</th><th>Action</th>" +
               "</tr></thead><tbody id='tbody'></tbody></table></div>" +
               "</div><script src='script.js'></script></body></html>";
    }
    
    private static String getCSSContent() {
        return "* { margin: 0; padding: 0; box-sizing: border-box; }" +
               "body { font-family: Arial, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 20px; }" +
               ".container { max-width: 1000px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.3); }" +
               "h1 { color: #667eea; text-align: center; margin-bottom: 30px; }" +
               "h2 { color: #333; margin-bottom: 15px; border-bottom: 2px solid #667eea; padding-bottom: 5px; }" +
               ".form-box { background: #f5f5f5; padding: 20px; border-radius: 8px; margin-bottom: 20px; }" +
               "form { display: flex; gap: 10px; flex-wrap: wrap; }" +
               "select, input { padding: 10px; border: 1px solid #ddd; border-radius: 5px; flex: 1; min-width: 150px; }" +
               "button { padding: 10px 20px; background: #667eea; color: white; border: none; border-radius: 5px; cursor: pointer; }" +
               "button:hover { background: #5568d3; }" +
               ".stats-box { background: #667eea; color: white; padding: 20px; border-radius: 8px; margin-bottom: 20px; }" +
               ".stat { margin: 10px 0; font-size: 18px; }" +
               ".category-box { background: #f5f5f5; padding: 20px; border-radius: 8px; margin-bottom: 20px; }" +
               ".category-item { display: flex; justify-content: space-between; padding: 8px; background: white; margin: 5px 0; border-radius: 5px; }" +
               "table { width: 100%; border-collapse: collapse; }" +
               "th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }" +
               "th { background: #667eea; color: white; }" +
               "tr:hover { background: #f5f5f5; }" +
               ".delete-btn { background: #dc3545; padding: 5px 10px; border: none; border-radius: 3px; color: white; cursor: pointer; }" +
               ".delete-btn:hover { background: #c82333; }";
    }
    
    private static String getJSContent() {
        return "const API='/api';" +
               "document.addEventListener('DOMContentLoaded',()=>{" +
               "document.getElementById('date').valueAsDate=new Date();" +
               "loadData();" +
               "document.getElementById('expenseForm').addEventListener('submit',addExpense);" +
               "});" +
               "async function loadData(){" +
               "const expenses=await fetch(API+'/expenses').then(r=>r.json());" +
               "const stats=await fetch(API+'/stats').then(r=>r.json());" +
               "displayExpenses(expenses);" +
               "displayStats(stats);" +
               "}" +
               "function displayExpenses(expenses){" +
               "const tbody=document.getElementById('tbody');" +
               "tbody.innerHTML=expenses.map(e=>" +
               "`<tr><td>${e.date}</td><td>${e.category}</td><td>$${e.amount.toFixed(2)}</td>" +
               "<td><button class='delete-btn' onclick='deleteExpense(${e.id})'>Delete</button></td></tr>`" +
               ").join('');" +
               "}" +
               "function displayStats(stats){" +
               "document.getElementById('total').textContent=stats.total.toFixed(2);" +
               "document.getElementById('highest').textContent=stats.highest;" +
               "document.getElementById('lowest').textContent=stats.lowest;" +
               "const list=document.getElementById('categoryList');" +
               "list.innerHTML=Object.entries(stats.byCategory).map(([cat,amt])=>" +
               "`<div class='category-item'><span>${cat}</span><span>$${amt.toFixed(2)}</span></div>`" +
               ").join('');" +
               "}" +
               "async function addExpense(e){" +
               "e.preventDefault();" +
               "const data={" +
               "category:document.getElementById('category').value," +
               "amount:parseFloat(document.getElementById('amount').value)," +
               "date:document.getElementById('date').value" +
               "};" +
               "await fetch(API+'/expenses',{method:'POST',body:JSON.stringify(data)});" +
               "document.getElementById('expenseForm').reset();" +
               "document.getElementById('date').valueAsDate=new Date();" +
               "loadData();" +
               "}" +
               "async function deleteExpense(id){" +
               "if(confirm('Delete this expense?')){" +
               "await fetch(API+'/expenses?id='+id,{method:'DELETE'});" +
               "loadData();" +
               "}" +
               "}";
    }
}