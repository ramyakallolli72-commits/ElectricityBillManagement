
package com.electricity.servlet;

import com.electricity.util.DBConnection;
import com.electricity.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String fullName = request.getParameter("fullName");
        String mobile = request.getParameter("mobile");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (fullName == null || mobile == null || email == null ||
                address == null || password == null ||
                confirmPassword == null) {

            response.getWriter().println("All fields are required!");
            return;
        }

        fullName = fullName.trim();
        mobile = mobile.trim();
        email = email.trim();
        address = address.trim();

        if (fullName.isEmpty() || mobile.isEmpty() ||
                email.isEmpty() || address.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty()) {

            response.getWriter().println("All fields are required!");
            return;
        }

        if (!mobile.matches("[0-9]{10}")) {
            response.getWriter().println(
                    "Mobile number must contain exactly 10 digits!"
            );
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            response.getWriter().println("Enter a valid email address!");
            return;
        }

        if (password.length() < 8) {
            response.getWriter().println(
                    "Password must contain at least 8 characters!"
            );
            return;
        }

        if (!password.equals(confirmPassword)) {
            response.getWriter().println("Passwords do not match!");
            return;
        }

        if (fullName.length() > 100 || mobile.length() > 10 ||
                email.length() > 100 || address.length() > 255) {

            response.getWriter().println("One or more fields are too long!");
            return;
        }

        String sql = "INSERT INTO customers " +
                "(full_name, mobile, email, address, password) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            String hashedPassword = PasswordUtil.hashPassword(password);

            try (PreparedStatement ps = con.prepareStatement(
                    sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, fullName);
                ps.setString(2, mobile);
                ps.setString(3, email);
                ps.setString(4, address);
                ps.setString(5, hashedPassword);

                int result = ps.executeUpdate();

                if (result > 0) {

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {

                            int customerId = rs.getInt(1);

                            response.getWriter().println(
                                "<h2>Registration Successful!</h2>" +
                                "<h3>Your Customer ID: " +
                                customerId + "</h3>" +
                                "<p>Please remember your Customer ID.</p>" +
                                "<a href='login.jsp'>Go to Login</a>"
                            );
                        }
                    }
                }
            }

        } catch (Exception e) {
            getServletContext().log("Customer registration failed.", e);

            response.getWriter().println(
                    "Registration failed. Please check your details " +
                    "or whether the email is already registered."
            );
        }
    }
}
