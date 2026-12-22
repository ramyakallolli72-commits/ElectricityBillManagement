
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("customerId") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String billId = request.getParameter("billId");

    if (billId == null || !billId.matches("\\d+")) {
        response.sendRedirect("viewBills");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <title>Bill Payment | E-Bill System</title>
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
            max-width: 550px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .payment-card {
            background: white;
            padding: 32px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(16, 42, 67, 0.08);
        }

        .payment-card h3 {
            color: #102a43;
            margin-top: 0;
            margin-bottom: 25px;
            font-size: 21px;
        }

        .bill-info {
            background: #edf5fc;
            padding: 18px;
            border-radius: 8px;
            margin-bottom: 25px;
            border-left: 4px solid #1769aa;
        }

        .bill-info p {
            margin: 0;
            color: #243b53;
            font-size: 16px;
        }

        .bill-info strong {
            color: #102a43;
        }

        label {
            display: block;
            margin-bottom: 9px;
            font-weight: bold;
            color: #243b53;
            font-size: 14px;
        }

        select {
            width: 100%;
            padding: 13px;
            margin-bottom: 22px;
            border: 1px solid #cbd5e1;
            border-radius: 7px;
            font-size: 14px;
            background: white;
            outline: none;
        }

        select:focus {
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

        .note {
            margin-top: 18px;
            color: #627d98;
            font-size: 13px;
            line-height: 1.5;
            text-align: center;
        }

        footer {
            background: #102a43;
            color: #d9e2ec;
            text-align: center;
            padding: 17px;
            margin-top: 40px;
            font-size: 13px;
        }

        @media (max-width: 480px) {
            .payment-card {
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
    <a href="customer_dashboard.jsp">Customer Dashboard</a>
</header>

<section class="hero">
    <h2>Electricity Bill Payment</h2>
    <p>Select your preferred payment method to proceed with your bill payment.</p>
</section>

<div class="container">

    <div class="payment-card">

        <h3>Payment Details</h3>

        <div class="bill-info">
            <p>
                <strong>Bill ID:</strong> <%= billId %>
            </p>
        </div>

        <form action="payBill" method="post">

            <input type="hidden" name="billId" value="<%= billId %>">

            <label>Select Payment Method</label>

            <select name="paymentMethod" required>
                <option value="">Choose Payment Method</option>
                <option value="UPI">UPI</option>
                <option value="Card">Debit / Credit Card</option>
                <option value="Net Banking">Net Banking</option>
            </select>

            <button type="submit">Confirm Payment</button>

        </form>

        <p class="note">
            Please verify your bill details before confirming payment.
        </p>

        <a href="viewBills" class="back">
            ← Back to My Bills
        </a>

    </div>

</div>

<footer>
    © 2026 Electricity Bill Management System. All Rights Reserved.
</footer>

</body>
</html>
