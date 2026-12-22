
<%@ page import="java.sql.*" %>
<%@ page import="com.electricity.util.DBConnection" %>

<%
    if (session.getAttribute("adminId") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String billId = request.getParameter("billId");

    if (billId == null || !billId.matches("\\d+")) {
        response.sendError(400, "Invalid Bill ID");
        return;
    }

    String month = "";
    int units = 0;
    double amount = 0;
    String dueDate = "";
    String status = "";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(
             "SELECT * FROM electricity_bills WHERE bill_id=?")) {

        ps.setInt(1, Integer.parseInt(billId));

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                month = rs.getString("billing_month");
                units = rs.getInt("units_consumed");
                amount = rs.getDouble("amount");
                dueDate = rs.getDate("due_date").toString();
                status = rs.getString("status");
            } else {
                response.sendError(404, "Bill not found");
                return;
            }
        }

    } catch (Exception e) {
        throw new ServletException(e);
    }
%>

<!DOCTYPE html>
<html>
<head>
    <title>Edit Electricity Bill | E-Bill System</title>

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            font-family: Arial, sans-serif;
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

        header h2 {
            margin: 0;
            font-size: 23px;
        }

        nav a {
            color: white;
            text-decoration: none;
            margin-left: 20px;
            font-size: 14px;
        }

        nav a:hover {
            color: #ffd166;
        }

        .hero {
            background: linear-gradient(120deg, #102a43, #176b87);
            color: white;
            padding: 35px 7%;
        }

        .hero h1 {
            margin: 0 0 8px;
            font-size: 28px;
        }

        .hero p {
            margin: 0;
            color: #e0f2f7;
        }

        .container {
            max-width: 650px;
            margin: 35px auto;
            padding: 0 20px;
        }

        .form-card {
            background: white;
            padding: 30px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(16, 42, 67, 0.08);
        }

        .form-card h2 {
            color: #1769aa;
            margin-top: 0;
            margin-bottom: 8px;
        }

        .subtitle {
            color: #627d98;
            margin-bottom: 25px;
            font-size: 14px;
        }

        .bill-info {
            background: #eef5fb;
            padding: 12px 15px;
            border-radius: 7px;
            margin-bottom: 22px;
            color: #1769aa;
            font-weight: bold;
        }

        label {
            display: block;
            margin: 17px 0 7px;
            font-weight: bold;
            font-size: 14px;
        }

        input, select {
            width: 100%;
            padding: 12px;
            border: 1px solid #cbd5e1;
            border-radius: 6px;
            font-size: 14px;
            background: white;
        }

        input:focus, select:focus {
            outline: none;
            border-color: #1769aa;
            box-shadow: 0 0 0 2px rgba(23, 105, 170, 0.12);
        }

        .btn {
            display: block;
            width: 100%;
            padding: 13px;
            margin-top: 25px;
            background: #1769aa;
            color: white;
            border: none;
            border-radius: 6px;
            font-size: 15px;
            font-weight: bold;
            cursor: pointer;
            text-align: center;
            text-decoration: none;
        }

        .btn:hover {
            background: #12578f;
        }

        .back-link {
            display: block;
            text-align: center;
            margin-top: 18px;
            color: #1769aa;
            text-decoration: none;
            font-size: 14px;
        }

        .back-link:hover {
            text-decoration: underline;
        }

        footer {
            text-align: center;
            padding: 20px;
            color: #627d98;
            font-size: 13px;
            margin-top: 30px;
        }

        @media (max-width: 600px) {
            header {
                padding: 16px 5%;
            }

            nav a {
                margin-left: 0;
                margin-right: 15px;
            }

            .hero {
                padding: 28px 5%;
            }

            .form-card {
                padding: 22px;
            }
        }
    </style>
</head>

<body>

<header>
    <h2>E-Bill System</h2>

    <nav>
        <a href="index.jsp">Home</a>
        <a href="admin_dashboard.jsp">Dashboard</a>
        <a href="logout">Logout</a>
    </nav>
</header>

<section class="hero">
    <h1>Edit Electricity Bill</h1>
    <p>Update billing information and payment status.</p>
</section>

<div class="container">

    <div class="form-card">

        <h2>Bill Information</h2>
        <p class="subtitle">Modify the details below and save your changes.</p>

        <div class="bill-info">
            Bill ID: <%= billId %>
        </div>

        <form action="updateBill" method="post">

            <input type="hidden" name="billId"
                   value="<%= billId %>">

            <label>Billing Month</label>
            <input type="text" name="billingMonth"
                   value="<%= month %>" required>

            <label>Units Consumed</label>
            <input type="number" name="units"
                   value="<%= units %>" min="0" required>

            <label>Amount (₹)</label>
            <input type="number" name="amount"
                   value="<%= amount %>" min="0" step="0.01" required>

            <label>Due Date</label>
            <input type="date" name="dueDate"
                   value="<%= dueDate %>" required>

            <label>Payment Status</label>
            <select name="status" required>
                <option value="Unpaid"
                    <%= "Unpaid".equals(status) ? "selected" : "" %>>
                    Unpaid
                </option>

                <option value="Paid"
                    <%= "Paid".equals(status) ? "selected" : "" %>>
                    Paid
                </option>
            </select>

            <button type="submit" class="btn">Update Bill</button>

        </form>

        <a href="viewAllBills" class="back-link">
            ← Back to All Bills
        </a>

    </div>

</div>

<footer>
    © 2026 E-Bill Management System. All rights reserved.
</footer>

</body>
</html>
