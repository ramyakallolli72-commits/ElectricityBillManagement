
package com.electricity.servlet;

import com.electricity.util.DBConnection;
import com.electricity.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String role = request.getParameter("role");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (role == null || username == null || password == null ||
                username.trim().isEmpty() || password.isEmpty()) {

            response.getWriter().println("All fields are required!");
            return;
        }

        username = username.trim();

        // CUSTOMER LOGIN
        if ("customer".equals(role)) {

            int customerId;

            try {
                customerId = Integer.parseInt(username);

                if (customerId <= 0) {
                    response.getWriter().println("Invalid Customer ID!");
                    return;
                }

            } catch (NumberFormatException e) {
                response.getWriter().println("Invalid Customer ID!");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                String sql = "SELECT customer_id, full_name, password " +
                             "FROM customers WHERE customer_id = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, customerId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            String storedPassword = rs.getString("password");

                            boolean passwordValid;

                            if (storedPassword != null &&
                                    storedPassword.matches(
                                    "^[0-9]+:[A-Za-z0-9+/=]+:[A-Za-z0-9+/=]+$")) {

                                passwordValid = PasswordUtil.verifyPassword(
                                        password, storedPassword);

                            } else {

                                passwordValid = password.equals(storedPassword);

                                if (passwordValid) {

                                    String hashedPassword =
                                            PasswordUtil.hashPassword(password);

                                    String updateSql =
                                            "UPDATE customers SET password = ? " +
                                            "WHERE customer_id = ?";

                                    try (PreparedStatement updatePs =
                                            con.prepareStatement(updateSql)) {

                                        updatePs.setString(1, hashedPassword);
                                        updatePs.setInt(2, customerId);
                                        updatePs.executeUpdate();
                                    }
                                }
                            }

                            if (passwordValid) {

                                HttpSession oldSession =
                                        request.getSession(false);

                                if (oldSession != null) {
                                    oldSession.invalidate();
                                }

                                HttpSession session =
                                        request.getSession(true);

                                session.setAttribute("customerId",
                                        rs.getInt("customer_id"));

                                session.setAttribute("customerName",
                                        rs.getString("full_name"));

                                response.sendRedirect(
                                        "customer_dashboard.jsp");
                                return;

                            } else {

                                response.getWriter().println(
                                        "Invalid Customer ID or Password!");
                            }

                        } else {

                            response.getWriter().println(
                                    "Invalid Customer ID or Password!");
                        }
                    }
                }

            } catch (Exception e) {

                getServletContext().log("Customer login failed.", e);

                response.getWriter().println(
                        "Customer login failed. Please try again.");
            }
        }

        // ADMIN LOGIN
        else if ("admin".equals(role)) {

            try (Connection con = DBConnection.getConnection()) {

                String sql = "SELECT admin_id, username, password " +
                             "FROM admins WHERE username = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            String storedPassword = rs.getString("password");

                            boolean passwordValid;

                            if (storedPassword != null &&
                                    storedPassword.matches(
                                    "^[0-9]+:[A-Za-z0-9+/=]+:[A-Za-z0-9+/=]+$")) {

                                passwordValid = PasswordUtil.verifyPassword(
                                        password, storedPassword);

                            } else {

                                passwordValid = password.equals(storedPassword);

                                if (passwordValid) {

                                    String hashedPassword =
                                            PasswordUtil.hashPassword(password);

                                    String updateSql =
                                            "UPDATE admins SET password = ? " +
                                            "WHERE admin_id = ?";

                                    try (PreparedStatement updatePs =
                                            con.prepareStatement(updateSql)) {

                                        updatePs.setString(1, hashedPassword);
                                        updatePs.setInt(2, rs.getInt("admin_id"));
                                        updatePs.executeUpdate();
                                    }
                                }
                            }

                            if (passwordValid) {

                                HttpSession oldSession =
                                        request.getSession(false);

                                if (oldSession != null) {
                                    oldSession.invalidate();
                                }

                                HttpSession session =
                                        request.getSession(true);

                                session.setAttribute("adminId",
                                        rs.getInt("admin_id"));

                                session.setAttribute("adminUsername",
                                        rs.getString("username"));

                                response.sendRedirect("admin_dashboard.jsp");

                            } else {

                                response.getWriter().println(
                                        "Invalid Admin Username or Password!");
                            }

                        } else {

                            response.getWriter().println(
                                    "Invalid Admin Username or Password!");
                        }
                    }
                }

            } catch (Exception e) {

                getServletContext().log("Admin login failed.", e);

                response.getWriter().println(
                        "Admin login failed. Please try again.");
            }
        }

        else {

            response.getWriter().println(
                    "Please select Customer or Admin.");
        }
    }
}
