
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("adminId") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <title>Add Electricity Bill | E-Bill System</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <style>
        * {
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            margin: 0;
            min-height: 100vh;
            background: #f4f7fb;
            color: #243b53;
        }

        header {
            background: #102a43;
            color: white;
            padding: 20px 7%;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 12px;
        }

        header h1 {
            margin: 0;
            font-size: 23px;
        }

        header a {
            color: white;
            text-decoration: none;
            font-size: 14px;
            font-weight: bold;
        }

        header a:hover {
            color: #ffd166;
        }

        .hero {
            background: linear-gradient(120deg, #102a43, #176b87);
            color: white;
            padding: 35px 7%;
        }

        .hero h2 {
            margin: 0 0 10px;
            font-size: 29px;
        }

        .hero p {
            margin: 0;
            color: #e6f1f5;
            line-height: 1.5;
        }

        .container {
            width: 100%;
            max-width: 600px;
            margin: 35px auto;
            padding: 0 20px;
        }

        .form-card {
            background: white;
            padding: 32px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(16, 42, 67, 0.08);
        }

        .form-card h3 {
            color: #102a43;
            margin-top: 0;
            margin-bottom: 25px;
            font-size: 21px;
        }

        label {
            display: block;
            margin-bottom: 8px;
            color: #243b53;
            font-weight: bold;
            font-size: 14px;
        }

        input {
            width: 100%;
            padding: 13px;
            margin-bottom: 20px;
            border: 1px solid #cbd5e1;
            border-radius: 7px;
            font-size: 14px;
            outline: none;
        }

        input:focus {
            border-color: #1769aa;
            box-shadow: 0 0 0 3px rgba(23, 105, 170, 0.12);
        }

        button {
            width: 100%;
            padding: 14px;
            background: #1769aa;
            color: white;
            border: none;
            border-radius: 7px;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
        }

        button:hover {
            background: #102a43;
        }

        .back {
            display: inline-block;
            margin-top: 22px;
            color: #1769aa;
            text-decoration: none;
            font-weight: bold;
            font-size: 14px;
        }

        .back:hover {
            text-decoration: underline;
        }

        footer {
            background: #102a43;
            color: #d9e2ec;
            text-align: center;
            padding: 17px;
            margin-top: 45px;
            font-size: 13px;
        }

        @media (max-width: 480px) {
            .form-card {
                padding: 24px 20px;
            }

            header h1 {
                font-size: 20px;
            }
        }
    </style>
</head>

<body>

<header>
    <h1>E-Bill System</h1>
    <a href="admin_dashboard.jsp">Admin Dashboard</a>
</header>

<section class="hero">
    <h2>Add Electricity Bill</h2>
    <p>Enter customer billing details to generate a new electricity bill.</p>
</section>

<div class="container">

    <div class="form-card">

        <h3>Bill Information</h3>

        <form action="addBill" method="post">

            <label>Customer ID</label>
            <input type="number" name="customerId"
                   min="1" placeholder="Enter Customer ID" required>

            <label>Billing Month</label>
            <input type="text" name="billingMonth"
                   placeholder="December 2026" required>

            <label>Units Consumed</label>
            <input type="number" name="unitsConsumed"
                   min="1" placeholder="Enter units consumed" required>

            <label>Amount (₹)</label>
            <input type="number" name="amount"
                   step="0.01" min="0.01"
                   placeholder="Enter bill amount" required>

            <label>Due Date</label>
            <input type="date" name="dueDate" required>

            <button type="submit">Generate Bill</button>

        </form>

        <a href="admin_dashboard.jsp" class="back">
            ← Back to Admin Dashboard
        </a>

    </div>

</div>

<footer>
    © 2026 Electricity Bill Management System. All Rights Reserved.
</footer>

</body>
</html>
