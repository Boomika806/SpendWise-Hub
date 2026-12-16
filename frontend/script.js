const expenseForm = document.getElementById("expenseForm");

const amountInput = document.getElementById("amount");
const categoryInput = document.getElementById("category");
const descriptionInput = document.getElementById("description");
const dateInput = document.getElementById("date");

const expenseList = document.getElementById("expenseList");

const totalExpense = document.getElementById("totalExpense");
const monthlyExpense = document.getElementById("monthlyExpense");
const transactionCount = document.getElementById("transactionCount");
const topCategory = document.getElementById("topCategory");

const API_URL = "http://127.0.0.1:8080/api/expenses";

let expenses = [];


// ===============================
// LOAD EXPENSES
// ===============================

function loadExpenses() {

    fetch(API_URL, {
        method: "GET",
        credentials: "include"
    })
    .then(response => {

        if (!response.ok) {
            throw new Error("Failed to load expenses");
        }

        return response.json();
    })
    .then(data => {

        expenses = data;

        displayExpenses();
    })
    .catch(error => {

        console.error("Error loading expenses:", error);

        alert("Could not connect to the backend.");
    });
}


// ===============================
// ADD EXPENSE
// ===============================

expenseForm.addEventListener("submit", function(event) {

    event.preventDefault();

    const expense = {

        amount: Number(amountInput.value),

        category: categoryInput.value,

        description: descriptionInput.value,

        date: dateInput.value
    };


    fetch(API_URL, {

        method: "POST",

        headers: {
            "Content-Type": "application/json"
        },

        credentials: "include",

        body: JSON.stringify(expense)

    })
    .then(response => {

        if (!response.ok) {
            throw new Error("Failed to save expense");
        }

        return response.json();
    })
    .then(data => {

        expenses.push(data);

        displayExpenses();

        expenseForm.reset();

        alert("Expense saved successfully!");

    })
    .catch(error => {

        console.error("Error saving expense:", error);

        alert(
            "Could not save expense. Make sure the backend is running."
        );
    });

});


// ===============================
// DELETE EXPENSE
// ===============================

function deleteExpense(id) {

    if (!confirm("Are you sure you want to delete this expense?")) {
        return;
    }


    fetch(`${API_URL}/${id}`, {

        method: "DELETE",

        credentials: "include"

    })
    .then(response => {

        if (!response.ok) {
            throw new Error("Failed to delete expense");
        }

        expenses = expenses.filter(
            expense => expense.id !== id
        );

        displayExpenses();

        alert("Expense deleted successfully!");

    })
    .catch(error => {

        console.error("Error deleting expense:", error);

        alert("Could not delete expense.");
    });
}


// ===============================
// DISPLAY EXPENSES
// ===============================

function displayExpenses() {

    expenseList.innerHTML = "";


    if (expenses.length === 0) {

        expenseList.innerHTML = `

            <div class="empty-state">

                <div>📊</div>

                <h3>No expenses yet</h3>

                <p>Add your first expense to get started.</p>

            </div>

        `;

        updateStatistics();

        return;
    }


    expenses.forEach(function(expense) {

        const item = document.createElement("div");

        item.className = "expense-item";


        item.innerHTML = `

            <div>

                <strong>${expense.category}</strong>

                <p>${expense.description}</p>

            </div>

            <div>

                <strong>
                    ₹${Number(expense.amount).toLocaleString("en-IN")}
                </strong>

                <button onclick="deleteExpense(${expense.id})">
                    Delete
                </button>

            </div>

        `;


        expenseList.appendChild(item);

    });


    updateStatistics();
}


// ===============================
// UPDATE STATISTICS
// ===============================

function updateStatistics() {

    const total = expenses.reduce(

        (sum, expense) => {

            return sum + Number(expense.amount);

        },

        
    );


    totalExpense.textContent =
        "₹" + total.toLocaleString("en-IN");


    transactionCount.textContent =
        expenses.length;


    const currentMonth =
        new Date().getMonth();

    const currentYear =
        new Date().getFullYear();


    const monthlyTotal = expenses

        .filter(expense => {

            const expenseDate =
                new Date(expense.date);

            return (

                expenseDate.getMonth() === currentMonth &&

                expenseDate.getFullYear() === currentYear

            );

        })

        .reduce(

            (sum, expense) => {

                return sum + Number(expense.amount);

            },

            0
        );


    monthlyExpense.textContent =
        "₹" + monthlyTotal.toLocaleString("en-IN");


    const categories = {};


    expenses.forEach(expense => {

        if (!categories[expense.category]) {

            categories[expense.category] = 0;
        }

        categories[expense.category] +=
            Number(expense.amount);

    });


    let highestCategory = "—";

    let highestAmount = 0;


    for (const category in categories) {

        if (
            categories[category] >
            highestAmount
        ) {

            highestAmount =
                categories[category];

            highestCategory =
                category;
        }

    }


    topCategory.textContent =
        highestCategory;
}


// ===============================
// AI SPENDING ANALYSIS
// ===============================

function analyzeSpending() {

    const aiResult =
        document.getElementById("aiResult");


    if (!aiResult) {

        console.error(
            "AI result element not found."
        );

        return;
    }


    aiResult.innerHTML =
        "✨ AI is analyzing your spending...";


    fetch(
        "http://127.0.0.1:8080/api/ai/analyze",
        {
            method: "GET",
            credentials: "include"
        }
    )
    .then(response => {

        if (!response.ok) {

            throw new Error(
                "AI request failed"
            );
        }

        return response.text();

    })
    .then(data => {

        aiResult.innerHTML =
            data.replace(/\n/g, "<br>");

    })
    .catch(error => {

        console.error(
            "AI Analysis Error:",
            error
        );

        aiResult.innerHTML = `
            ❌ Could not connect to AI.
            <br><br>
            Please make sure the Spring Boot backend
            is running.
        `;

    });
}


// ===============================
// LOGOUT
// ===============================

function logout() {

    console.log("Logout button clicked");


    fetch(
        "http://127.0.0.1:8080/api/auth/logout",
        {
            method: "POST",
            credentials: "include",
            headers: {
                "Content-Type": "application/json"
            }
        }
    )
    .then(response => {

        console.log(
            "Logout status:",
            response.status
        );

        if (!response.ok) {

            throw new Error(
                "Logout request failed"
            );
        }

        return response.text();
    })
    .then(data => {

        console.log(
            "Logout response:",
            data
        );

        alert("Logged out successfully!");

        window.location.href =
            "auth.html";

    })
    .catch(error => {

        console.error(
            "Logout Error:",
            error
        );

        alert(
            "Logout failed. Please try again."
        );

    });
}


// ===============================
// START APPLICATION
// ===============================

loadExpenses();