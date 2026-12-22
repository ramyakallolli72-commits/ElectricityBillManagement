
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
    <title>Edit Customer | E-Bill System</title>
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
            max-width: 600px;
            margin: 45px auto;
            padding: 0 20px;
        }

        .form-card {
            background: white;
            padding: 35px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(16, 42, 67, 0.08);
        }

        .form-card h3 {
            color: #102a43;
            margin-top: 0;
            margin-bottom: 12px;
            font-size: 21px;
        }

        .description {
            color: #627d98;
            font-size: 14px;
            line-height: 1.6;
            margin-bottom: 25px;
        }

        label {
            display: block;
            color: #243b53;
            font-weight: bold;
            margin-bottom: 8px;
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
            margin-top: 50px;
            font-size: 13px;
        }

        @media (max-width: 480px) {
            .form-card {
                padding: 25px 20px;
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
    <h2>Edit Customer Details</h2>
    <p>Find a customer account to view and update their information.</p>
</section>

<div class="container">

    <div class="form-card">

        <h3>Find Customer</h3>

        <p class="description">
            Enter the customer ID to find the corresponding customer
            record and proceed with editing their details.
        </p>

        <form action="editCustomer" method="get">

            <label>Customer ID</label>

            <input type="number" name="customerId"
                   placeholder="Enter Customer ID"
                   min="1" required>

            <button type="submit">Find Customer</button>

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
