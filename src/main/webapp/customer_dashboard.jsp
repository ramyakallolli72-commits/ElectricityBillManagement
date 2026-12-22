
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("customerId") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String customerName = (String) session.getAttribute("customerName");
    int customerId = (Integer) session.getAttribute("customerId");

    if (customerName == null) {
        customerName = "Customer";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <title>Customer Dashboard | E-Bill System</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            font-family: Arial, sans-serif;
            margin: 0;
            background: #f4f7fb;
            color: #243b53;
        }

        header {
            background: #102a43;
            color: white;
            padding: 18px 7%;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 12px;
        }

        header h1 {
            font-size: 23px;
            margin: 0;
        }

        nav {
            display: flex;
            align-items: center;
            gap: 22px;
            flex-wrap: wrap;
        }

        nav a {
            color: white;
            text-decoration: none;
            font-size: 14px;
            font-weight: bold;
        }

        nav a:hover {
            color: #ffd166;
        }

        .hero {
            background: linear-gradient(120deg, #102a43, #176b87);
            color: white;
            padding: 48px 7%;
        }

        .hero h2 {
            font-size: 32px;
            margin: 0 0 12px;
        }

        .hero p {
            font-size: 16px;
            margin: 0;
            line-height: 1.6;
            color: #e6f1f5;
        }

        .container {
            max-width: 1150px;
            margin: auto;
            padding: 35px 20px;
        }

        .welcome {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(16, 42, 67, 0.08);
            margin-bottom: 30px;
            border-left: 5px solid #1769aa;
        }

        .welcome h2 {
            color: #102a43;
            margin-top: 0;
        }

        .welcome p {
            color: #52667a;
            margin-bottom: 0;
        }

        .section-title {
            color: #102a43;
            margin-bottom: 18px;
        }

        .cards {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: 22px;
        }

        .card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(16, 42, 67, 0.08);
            border-top: 4px solid #1769aa;
            transition: transform 0.2s, box-shadow 0.2s;
        }

        .card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 20px rgba(16, 42, 67, 0.13);
        }

        .card h3 {
            color: #102a43;
            margin-top: 0;
        }

        .card p {
            color: #627d98;
            line-height: 1.6;
            min-height: 45px;
        }

        .card a {
            display: inline-block;
            margin-top: 10px;
            background: #1769aa;
            color: white;
            padding: 10px 16px;
            border-radius: 6px;
            text-decoration: none;
            font-weight: bold;
            font-size: 14px;
        }

        .card a:hover {
            background: #102a43;
        }

        .logout-btn {
            display: inline-block;
            margin-top: 30px;
            background: #dc3545;
            color: white;
            padding: 12px 24px;
            border-radius: 6px;
            text-decoration: none;
            font-weight: bold;
        }

        .logout-btn:hover {
            background: #b02a37;
        }

        footer {
            background: #102a43;
            color: #d9e2ec;
            text-align: center;
            padding: 18px;
            margin-top: 30px;
            font-size: 13px;
        }

        @media (max-width: 600px) {
            header {
                padding: 18px 5%;
            }

            header h1 {
                font-size: 19px;
            }

            .hero {
                padding: 35px 5%;
            }

            .hero h2 {
                font-size: 25px;
            }

            .container {
                padding: 25px 15px;
            }
        }
    </style>
</head>

<body>

<header>
    <h1>E-Bill System</h1>

    <nav>
        <a href="index.jsp">Home</a>
        <a href="customer_dashboard.jsp">Dashboard</a>
        <a href="logout">Logout</a>
    </nav>
</header>

<section class="hero">
    <h2>Customer Dashboard</h2>
    <p>Manage your electricity account, view bills and track payments easily.</p>
</section>

<div class="container">

    <div class="welcome">
        <h2>Welcome, <%= customerName %>!</h2>
        <p>Your Customer ID:
            <strong><%= customerId %></strong>
        </p>
    </div>

    <h2 class="section-title">My Account</h2>

    <div class="cards">

        <div class="card">
            <h3>My Profile</h3>
            <p>View your personal details and customer information.</p>
            <a href="customerProfile">View My Profile</a>
        </div>

        <div class="card">
            <h3>View Bills</h3>
            <p>Check your electricity bills and payment status.</p>
            <a href="viewBills">View My Bills</a>
        </div>

        <div class="card">
            <h3>Payment History</h3>
            <p>View your previous payments and transaction details.</p>
            <a href="paymentHistory">View Payment History</a>
        </div>

        <div class="card">
            <h3>Change Password</h3>
            <p>Update your account password securely.</p>
            <a href="change_password.jsp">Change Password</a>
        </div>

    </div>

    <a href="logout" class="logout-btn">Logout</a>

</div>

<footer>
    © 2026 Electricity Bill Management System. All Rights Reserved.
</footer>

</body>
</html>
