
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("adminId") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String adminUsername =
        (String) session.getAttribute("adminUsername");

    if (adminUsername == null) {
        adminUsername = "Admin";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard - E-Bill System</title>

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            background: #f4f7fb;
            color: #222;
        }

        /* Header */
        header {
            background: #102a43;
            color: white;
            padding: 20px 8%;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 15px;
        }

        header h2 {
            color: #ffd166;
            font-size: 24px;
        }

        header nav {
            display: flex;
            align-items: center;
            gap: 25px;
        }

        header nav a {
            color: white;
            text-decoration: none;
            font-size: 15px;
            transition: 0.3s;
        }

        header nav a:hover {
            color: #ffd166;
        }

        /* Hero section */
        .hero {
            background: linear-gradient(120deg, #102a43, #176b87);
            color: white;
            text-align: center;
            padding: 45px 20px;
        }

        .hero h1 {
            font-size: 34px;
            margin-bottom: 12px;
        }

        .hero p {
            font-size: 17px;
            color: #e5f3fa;
        }

        /* Main container */
        .container {
            width: 90%;
            max-width: 1200px;
            margin: 35px auto 60px;
        }

        /* Welcome section */
        .welcome {
            background: white;
            padding: 30px;
            border-radius: 12px;
            box-shadow: 0 3px 15px rgba(0,0,0,0.07);
            border-left: 5px solid #1769aa;
            margin-bottom: 30px;
        }

        .welcome h2 {
            color: #102a43;
            font-size: 25px;
            margin-bottom: 12px;
        }

        .welcome p {
            color: #666;
            font-size: 16px;
            line-height: 1.6;
        }

        /* Section heading */
        .section-title {
            color: #102a43;
            font-size: 25px;
            margin-bottom: 20px;
        }

        /* Cards */
        .cards {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
            gap: 24px;
        }

        .card {
            background: white;
            padding: 28px;
            border-radius: 12px;
            box-shadow: 0 3px 15px rgba(0,0,0,0.07);
            border-top: 4px solid #1769aa;
            transition: transform 0.3s, box-shadow 0.3s;
        }

        .card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 22px rgba(0,0,0,0.12);
        }

        .card h3 {
            color: #102a43;
            font-size: 21px;
            margin-bottom: 12px;
        }

        .card p {
            color: #666;
            font-size: 14px;
            line-height: 1.6;
            margin-bottom: 20px;
        }

        /* Card links */
        .card a {
            display: block;
            color: #1769aa;
            text-decoration: none;
            font-size: 15px;
            font-weight: bold;
            padding: 9px 0;
            border-bottom: 1px solid #edf1f5;
            transition: 0.3s;
        }

        .card a:hover {
            color: #102a43;
            padding-left: 6px;
        }

        .card a:last-child {
            border-bottom: none;
        }

        /* Logout */
        .logout-section {
            text-align: center;
            margin-top: 40px;
        }

        .logout {
            display: inline-block;
            background: #1769aa;
            color: white;
            padding: 13px 32px;
            border-radius: 7px;
            text-decoration: none;
            font-weight: bold;
            transition: 0.3s;
        }

        .logout:hover {
            background: #102a43;
            transform: translateY(-2px);
        }

        /* Footer */
        footer {
            background: #102a43;
            color: white;
            text-align: center;
            padding: 22px;
            line-height: 1.7;
        }

        footer p {
            font-size: 14px;
        }

        /* Responsive design */
        @media(max-width: 650px) {
            header {
                flex-direction: column;
                text-align: center;
            }

            header nav {
                justify-content: center;
                flex-wrap: wrap;
                gap: 15px;
            }

            .hero h1 {
                font-size: 27px;
            }

            .container {
                width: 92%;
            }

            .welcome {
                padding: 22px;
            }

            .card {
                padding: 23px;
            }
        }
    </style>
</head>

<body>

<header>
    <h2>⚡ E-Bill System</h2>

    <nav>
        <a href="index.jsp">Home</a>
        <a href="#dashboard">Dashboard</a>
        <a href="#features">Features</a>
        <a href="logout">Logout</a>
    </nav>
</header>

<section class="hero">
    <h1>Admin Dashboard</h1>
    <p>Manage customers, electricity bills, payments and reports efficiently.</p>
</section>

<div class="container" id="dashboard">

    <div class="welcome">
        <h2>Welcome, <%= adminUsername %>!</h2>
        <p>You are logged in as Administrator.</p>
        <p>Manage your electricity billing operations from one place.</p>
    </div>

    <h2 class="section-title" id="features">Dashboard Services</h2>

    <div class="cards">

        <!-- Customers -->
        <div class="card">
            <h3>👥 Customers</h3>
            <p>Manage registered customers and their information.</p>

            <a href="viewCustomers">View All Customers</a>
            <a href="search_customer.jsp">Search Customer</a>
            <a href="edit_customer.jsp">Edit Customer Details</a>
        </div>

        <!-- Electricity Bills -->
        <div class="card">
            <h3>⚡ Electricity Bills</h3>
            <p>Generate, update and manage electricity bills.</p>

            <a href="add_bill.jsp">Add New Bill</a>
            <a href="viewAllBills">View All Bills</a>
            <a href="searchBills">Search Bills</a>
            <a href="overdueBills">View Overdue Bills</a>
        </div>

        <!-- Payments -->
        <div class="card">
            <h3>💳 Payments</h3>
            <p>Monitor and manage customer payment records.</p>

            <a href="viewAllPayments">View All Payments</a>
        </div>

        <!-- Reports -->
        <div class="card">
            <h3>📊 Reports</h3>
            <p>View billing statistics and system reports.</p>

            <a href="adminReports">View Reports</a>
        </div>

    </div>

    <div class="logout-section">
        <a href="logout" class="logout">Logout</a>
    </div>

</div>

<footer>
    <p>Electricity Bill Management System</p>
    <p>© 2026 All Rights Reserved</p>
</footer>

</body>
</html>
