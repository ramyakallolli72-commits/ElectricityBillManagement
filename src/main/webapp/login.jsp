
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login | E-Bill System</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            min-height: 100vh;
            background: #f4f7fb;
            display: flex;
            flex-direction: column;
        }

        header {
            background: #102a43;
            color: white;
            padding: 20px 7%;
        }

        header h1 {
            font-size: 23px;
        }

        .main {
            flex: 1;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 35px 15px;
            background: linear-gradient(120deg, #102a43, #176b87);
        }

        .login-box {
            width: 100%;
            max-width: 420px;
            background: white;
            padding: 38px;
            border-radius: 14px;
            box-shadow: 0 8px 30px rgba(0,0,0,0.15);
        }

        h2 {
            text-align: center;
            color: #102a43;
            margin-bottom: 10px;
            font-size: 27px;
        }

        .subtitle {
            text-align: center;
            color: #627d98;
            margin-bottom: 28px;
            line-height: 1.5;
            font-size: 14px;
        }

        .message {
            padding: 13px;
            margin-bottom: 20px;
            border-radius: 7px;
            text-align: center;
            font-size: 14px;
            background: #dcfce7;
            color: #166534;
            border: 1px solid #86efac;
            line-height: 1.5;
        }

        .switch {
            display: flex;
            background: #e9eff5;
            padding: 5px;
            border-radius: 8px;
            margin-bottom: 25px;
        }

        .switch button {
            width: 50%;
            padding: 12px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-size: 15px;
            font-weight: bold;
            background: transparent;
            color: #52667a;
            transition: 0.2s;
        }

        .switch button.active {
            background: #1769aa;
            color: white;
            box-shadow: 0 2px 6px rgba(0,0,0,0.12);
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
            box-shadow: 0 0 0 3px rgba(23,105,170,0.12);
        }

        .login-btn {
            width: 100%;
            padding: 14px;
            background: #1769aa;
            color: white;
            border: none;
            border-radius: 7px;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
            transition: 0.2s;
        }

        .login-btn:hover {
            background: #102a43;
        }

        .register {
            text-align: center;
            margin-top: 22px;
            color: #52667a;
            font-size: 14px;
        }

        .register a, .back a {
            color: #1769aa;
            text-decoration: none;
            font-weight: bold;
        }

        .register a:hover, .back a:hover {
            text-decoration: underline;
        }

        .back {
            text-align: center;
            margin-top: 20px;
            font-size: 14px;
        }

        footer {
            background: #102a43;
            color: #d9e2ec;
            text-align: center;
            padding: 17px;
            font-size: 13px;
        }

        @media (max-width: 480px) {
            .login-box {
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
</header>

<div class="main">

    <div class="login-box">

        <h2>Welcome Back!</h2>
        <p class="subtitle">
            Electricity Bill Management System
            <br>
            Sign in to access your account.
        </p>

        <% if ("passwordChanged".equals(request.getParameter("message"))) { %>
            <div class="message">
                Password changed successfully! Please log in again.
            </div>
        <% } %>

        <div class="switch">
            <button type="button" id="customerTab"
                    class="active" onclick="changeRole('customer')">
                Customer
            </button>

            <button type="button" id="adminTab"
                    onclick="changeRole('admin')">
                Admin
            </button>
        </div>

        <form action="login" method="post">

            <input type="hidden" name="role" id="role" value="customer">

            <label id="userLabel">Customer ID</label>

            <input type="text" name="username" id="username"
                   placeholder="Enter Customer ID" required>

            <label>Password</label>

            <input type="password" name="password"
                   placeholder="Enter Password" required>

            <button type="submit" class="login-btn" id="loginButton">
                Login as Customer
            </button>

        </form>

        <div class="register" id="registerLink">
            New Customer?
            <a href="customer_register.jsp">Register Here</a>
        </div>

        <div class="back">
            <a href="index.jsp">Back to Home</a>
        </div>

    </div>

</div>

<footer>
    © 2026 Electricity Bill Management System. All Rights Reserved.
</footer>

<script>
    function changeRole(role) {

        const customerTab = document.getElementById("customerTab");
        const adminTab = document.getElementById("adminTab");

        const userLabel = document.getElementById("userLabel");
        const username = document.getElementById("username");

        const loginButton = document.getElementById("loginButton");
        const registerLink = document.getElementById("registerLink");

        document.getElementById("role").value = role;

        if (role === "customer") {

            customerTab.classList.add("active");
            adminTab.classList.remove("active");

            userLabel.innerText = "Customer ID";
            username.placeholder = "Enter Customer ID";

            loginButton.innerText = "Login as Customer";
            registerLink.style.display = "block";

        } else {

            adminTab.classList.add("active");
            customerTab.classList.remove("active");

            userLabel.innerText = "Admin Username";
            username.placeholder = "Enter Admin Username";

            loginButton.innerText = "Login as Admin";
            registerLink.style.display = "none";
        }
    }
</script>

</body>
</html>
