
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Electricity Bill Management System</title>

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

        header {
            background: #102a43;
            color: white;
            padding: 20px 8%;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        header h2 {
            color: #ffd166;
        }

        nav a {
            color: white;
            text-decoration: none;
            margin-left: 25px;
            font-size: 15px;
        }

        nav a:hover {
            color: #ffd166;
        }

        .hero {
            min-height: 450px;
            background: linear-gradient(120deg, #102a43, #176b87);
            color: white;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            text-align: center;
            padding: 40px 20px;
        }

        .hero h1 {
            font-size: 42px;
            margin-bottom: 20px;
        }

        .hero p {
            font-size: 18px;
            max-width: 650px;
            line-height: 1.7;
            margin-bottom: 30px;
        }

        .buttons a {
            display: inline-block;
            padding: 13px 25px;
            margin: 10px;
            border-radius: 6px;
            text-decoration: none;
            font-weight: bold;
        }

        .customer {
            background: #ffd166;
            color: #102a43;
        }

        .admin {
            border: 2px solid white;
            color: white;
        }

        .buttons a:hover {
            opacity: 0.85;
        }

        .about {
            padding: 55px 10%;
            text-align: center;
        }

        .about h2 {
            color: #102a43;
            margin-bottom: 20px;
            font-size: 28px;
        }

        .about p {
            max-width: 750px;
            margin: auto;
            line-height: 1.8;
            color: #555;
        }

        .features {
            display: flex;
            justify-content: center;
            flex-wrap: wrap;
            gap: 25px;
            padding: 20px 8% 60px;
        }

        .card {
            background: white;
            padding: 25px;
            width: 250px;
            text-align: center;
            border-radius: 10px;
            box-shadow: 0 3px 12px #00000015;
        }

        .card h3 {
            color: #176b87;
            margin-bottom: 12px;
        }

        footer {
            background: #102a43;
            color: white;
            text-align: center;
            padding: 20px;
        }

        @media(max-width: 700px) {
            header {
                flex-direction: column;
                gap: 15px;
            }

            nav a {
                margin: 8px;
            }

            .hero h1 {
                font-size: 30px;
            }
        }
    </style>
</head>

<body>

<header>
    <h2>⚡ E-Bill System</h2>

    <nav>
        <a href="index.jsp">Home</a>
        <a href="#about">About</a>
        <a href="#features">Features</a>
        <a href="#contact">Contact</a>
    </nav>
</header>

<section class="hero">
    <h1>Electricity Bill Management System</h1>

    <p>
        Manage your electricity bills easily and efficiently.
        View bill information, calculate electricity charges
        and manage your account in one place.
    </p>

    <div class="buttons">
        <a href="login.jsp" class="customer">
            Customer Login
        </a>

        <a href="login.jsp" class="admin">
            Admin Login
        </a>
    </div>
</section>

<section class="about" id="about">
    <h2>About Our System</h2>

    <p>
        The Electricity Bill Management System is designed
        to simplify electricity billing operations.
        It helps customers access their billing information
        and allows administrators to manage customer records
        and electricity bills efficiently.
    </p>
</section>

<section class="features" id="features">

    <div class="card">
        <h3>⚡ Easy Billing</h3>
        <p>Calculate electricity bills based on units consumed.</p>
    </div>

    <div class="card">
        <h3>📄 Bill Details</h3>
        <p>View electricity consumption and bill information.</p>
    </div>

    <div class="card">
        <h3>👤 Customer Management</h3>
        <p>Maintain customer information and account details.</p>
    </div>

</section>

<footer id="contact">
    <p>Electricity Bill Management System</p>
    <p>Contact: support@ebill.com</p>
    <p>© 2026 All Rights Reserved</p>
</footer>

</body>
</html>
