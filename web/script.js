// API endpoints
const API = '/api';

// Initialize when page loads
document.addEventListener('DOMContentLoaded', function() {
    // Set today's date as default
    document.getElementById('date').valueAsDate = new Date();
    
    // Load data
    loadData();
    
    // Setup form submission
    document.getElementById('expenseForm').addEventListener('submit', addExpense);
});

// Load all data
async function loadData() {
    try {
        const expenses = await fetch(API + '/expenses').then(r => r.json());
        const stats = await fetch(API + '/stats').then(r => r.json());
        
        displayExpenses(expenses);
        displayStats(stats);
    } catch (error) {
        console.error('Error loading data:', error);
    }
}

// Display expenses in table
function displayExpenses(expenses) {
    const tbody = document.getElementById('tbody');
    
    if (expenses.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="empty">No expenses yet. Add one above!</td></tr>';
        return;
    }
    
    // Sort by date (newest first)
    expenses.sort((a, b) => new Date(b.date) - new Date(a.date));
    
    tbody.innerHTML = expenses.map(expense => `
        <tr>
            <td>${formatDate(expense.date)}</td>
            <td><strong>${expense.category}</strong></td>
            <td>$${expense.amount.toFixed(2)}</td>
            <td>
                <button class="delete-btn" onclick="deleteExpense(${expense.id})">
                    Delete
                </button>
            </td>
        </tr>
    `).join('');
}

// Display statistics
function displayStats(stats) {
    // Update totals
    document.getElementById('total').textContent = stats.total.toFixed(2);
    document.getElementById('highest').textContent = stats.highest;
    document.getElementById('lowest').textContent = stats.lowest;
    
    // Update category breakdown
    const categoryList = document.getElementById('categoryList');
    const categories = stats.byCategory;
    
    if (Object.keys(categories).length === 0) {
        categoryList.innerHTML = '<p class="empty">No expenses yet</p>';
        return;
    }
    
    // Sort by amount (highest first)
    const sortedCategories = Object.entries(categories)
        .sort((a, b) => b[1] - a[1]);
    
    categoryList.innerHTML = sortedCategories.map(([category, amount]) => `
        <div class="category-item">
            <span>${category}</span>
            <span>$${amount.toFixed(2)}</span>
        </div>
    `).join('');
}

// Add new expense
async function addExpense(e) {
    e.preventDefault();
    
    const data = {
        category: document.getElementById('category').value,
        amount: parseFloat(document.getElementById('amount').value),
        date: document.getElementById('date').value
    };
    
    try {
        const response = await fetch(API + '/expenses', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });
        
        if (response.ok) {
            // Reset form
            document.getElementById('expenseForm').reset();
            document.getElementById('date').valueAsDate = new Date();
            
            // Reload data
            loadData();
            
            alert('Expense added successfully!');
        }
    } catch (error) {
        console.error('Error adding expense:', error);
        alert('Failed to add expense');
    }
}

// Delete expense
async function deleteExpense(id) {
    if (!confirm('Are you sure you want to delete this expense?')) {
        return;
    }
    
    try {
        const response = await fetch(API + '/expenses?id=' + id, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            loadData();
            alert('Expense deleted successfully!');
        }
    } catch (error) {
        console.error('Error deleting expense:', error);
        alert('Failed to delete expense');
    }
}

// Format date for display
function formatDate(dateString) {
    const date = new Date(dateString + 'T00:00:00');
    const options = { year: 'numeric', month: 'short', day: 'numeric' };
    return date.toLocaleDateString('en-US', options);
}