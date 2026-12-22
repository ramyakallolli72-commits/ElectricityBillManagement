
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (session.getAttribute("customerId") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String message = request.getParameter("message");
    String error = request.getParameter("error");
%>

<!DOCTYPE html>
<html>
<head>
    <title>Change Password | E-Bill System</title>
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
            max-width: 600px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .form-card {
            background: white;
            padding: 32px;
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
            font-size: 14px;
            margin-bottom: 25px;
        }

        .info {
            background: #eef5fb;
            color: #1769aa;
            padding: 13px;
            border-radius: 7px;
            font-size: 13px;
            margin-bottom: 20px;
        }

        label {
            display: block;
            margin-top: 18px;
            margin-bottom: 7px;
            font-weight: bold;
            font-size: 14px;
        }

        input {
            width: 100%;
            padding: 12px;
            border: 1px solid #cbd5e1;
            border-radius: 6px;
            font-size: 14px;
        }

        input:focus {
            outline: none;
            border-color: #1769aa;
            box-shadow: 0 0 0 2px rgba(23, 105, 170, 0.12);
        }

        button {
            width: 100%;
            margin-top: 26px;
            padding: 13px;
            background: #1769aa;
            color: white;
            border: none;
            border-radius: 6px;
            font-size: 15px;
            font-weight: bold;
            cursor: pointer;
        }

        button:hover {
            background: #12578f;
        }

        .message {
            background: #e8f7ed;
            color: #218447;
            padding: 12px;
            border-radius: 6px;
            text-align: center;
            font-size: 14px;
        }

        .error {
            background: #fdecec;
            color: #c62828;
            padding: 12px;
            border-radius: 6px;
            text-align: center;
            font-size: 14px;
        }

        .back-link {
            display: block;
            text-align: center;
            margin-top: 20px;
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
        <a href="customer_dashboard.jsp">Dashboard</a>
        <a href="logout">Logout</a>
    </nav>
</header>

<section class="hero">
    <h1>Change Password</h1>
    <p>Keep your account secure by updating your password.</p>
</section>

<div class="container">

    <div class="form-card">

        <h2>Update Your Password</h2>
        <p class="subtitle">Enter your current password and choose a new password.</p>

        <div class="info">
            Your new password must contain at least 8 characters.
        </div>

        <% if ("changed".equals(message)) { %>
            <p class="message">Password changed successfully!</p>
        <% } %>

        <% if (error != null) { %>
            <p class="error"><%= error %></p>
        <% } %>

        <form action="changePassword" method="post">

            <label>Current Password</label>
            <input type="password" name="currentPassword" required>

            <label>New Password</label>
            <input type="password" name="newPassword"
                   minlength="8" required>

            <label>Confirm New Password</label>
            <input type="password" name="confirmPassword"
                   minlength="8" required>

            <button type="submit">Update Password</button>

        </form>

        <a href="customer_dashboard.jsp" class="back-link">
            ← Back to Dashboard
        </a>

    </div>

</div>

<footer>
    © 2026 E-Bill Management System. All rights reserved.
</footer>

</body>
</html>
