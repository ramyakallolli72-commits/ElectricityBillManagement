
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Customer Registration | E-Bill System</title>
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
            display: flex;
            flex-direction: column;
        }

        header {
            background: #102a43;
            color: white;
            padding: 20px 7%;
        }

        header h1 {
            margin: 0;
            font-size: 23px;
        }

        .main {
            flex: 1;
            background: linear-gradient(120deg, #102a43, #176b87);
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 35px 15px;
        }

        .container {
            background: white;
            width: 100%;
            max-width: 500px;
            padding: 35px;
            border-radius: 14px;
            box-shadow: 0 8px 30px rgba(0,0,0,0.15);
        }

        h2 {
            text-align: center;
            color: #102a43;
            margin: 0 0 10px;
            font-size: 27px;
        }

        .subtitle {
            text-align: center;
            color: #627d98;
            margin-bottom: 28px;
            font-size: 14px;
            line-height: 1.5;
        }

        label {
            display: block;
            font-weight: bold;
            margin-bottom: 8px;
            color: #243b53;
            font-size: 14px;
        }

        input, textarea {
            width: 100%;
            padding: 12px;
            margin-bottom: 18px;
            border: 1px solid #cbd5e1;
            border-radius: 7px;
            font-size: 14px;
            outline: none;
        }

        input:focus, textarea:focus {
            border-color: #1769aa;
            box-shadow: 0 0 0 3px rgba(23,105,170,0.12);
        }

        textarea {
            resize: vertical;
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
            transition: 0.2s;
        }

        button:hover {
            background: #102a43;
        }

        .links {
            text-align: center;
            margin-top: 22px;
            font-size: 14px;
            color: #52667a;
            line-height: 1.8;
        }

        a {
            color: #1769aa;
            text-decoration: none;
            font-weight: bold;
        }

        a:hover {
            text-decoration: underline;
        }

        footer {
            background: #102a43;
            color: #d9e2ec;
            text-align: center;
            padding: 17px;
            font-size: 13px;
        }

        @media (max-width: 480px) {
            .container {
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

    <div class="container">

        <h2>Customer Registration</h2>

        <p class="subtitle">
            Create your account to manage your electricity bills online.
        </p>

        <form action="register" method="post">

            <label>Full Name</label>
            <input type="text" name="fullName"
                   placeholder="Enter your full name" required>

            <label>Mobile Number</label>
            <input type="tel" name="mobile"
                   placeholder="Enter 10-digit mobile number"
                   pattern="[0-9]{10}" maxlength="10" required>

            <label>Email Address</label>
            <input type="email" name="email"
                   placeholder="Enter email address" required>

            <label>Address</label>
            <textarea name="address" rows="3"
                      placeholder="Enter your address" required></textarea>

            <label>Password</label>
            <input type="password" name="password"
                   placeholder="Create password"
                   minlength="8" maxlength="128" required>

            <label>Confirm Password</label>
            <input type="password" name="confirmPassword"
                   placeholder="Confirm your password"
                   minlength="8" maxlength="128" required>

            <button type="submit">Create Account</button>

        </form>

        <div class="links">
            <p>Already registered?
                <a href="login.jsp">Login Here</a>
            </p>

            <a href="index.jsp">Back to Home</a>
        </div>

    </div>

</div>

<footer>
    © 2026 Electricity Bill Management System. All Rights Reserved.
</footer>

</body>
</html>
