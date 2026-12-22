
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

@WebServlet("/changePassword")
public class ChangePasswordServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("customerId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int customerId = (Integer) session.getAttribute("customerId");

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (currentPassword == null || newPassword == null ||
                confirmPassword == null ||
                currentPassword.isEmpty() ||
                newPassword.isEmpty() ||
                confirmPassword.isEmpty()) {

            response.sendRedirect(
                    "change_password.jsp?error=All+fields+are+required");
            return;
        }

        if (newPassword.length() < 8 || newPassword.length() > 128) {
            response.sendRedirect(
                    "change_password.jsp?error=Password+must+be+8+to+128+characters");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            response.sendRedirect(
                    "change_password.jsp?error=New+passwords+do+not+match");
            return;
        }

        if (currentPassword.equals(newPassword)) {
            response.sendRedirect(
                    "change_password.jsp?error=Choose+a+different+password");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            String checkSql =
                    "SELECT password FROM customers WHERE customer_id = ?";

            try (PreparedStatement checkPs = con.prepareStatement(checkSql)) {

                checkPs.setInt(1, customerId);

                try (ResultSet rs = checkPs.executeQuery()) {

                    if (!rs.next()) {
                        session.invalidate();
                        response.sendRedirect("login.jsp");
                        return;
                    }

                    String storedPassword = rs.getString("password");

                    boolean passwordValid;

                    if (storedPassword != null &&
                            storedPassword.matches(
                            "^[0-9]+:[A-Za-z0-9+/=]+:[A-Za-z0-9+/=]+$")) {

                        passwordValid = PasswordUtil.verifyPassword(
                                currentPassword, storedPassword);

                    } else {
                        passwordValid =
                                currentPassword.equals(storedPassword);
                    }

                    if (!passwordValid) {
                        response.sendRedirect(
                                "change_password.jsp?error=Current+password+is+incorrect");
                        return;
                    }
                }
            }

            String hashedPassword =
                    PasswordUtil.hashPassword(newPassword);

            String updateSql =
                    "UPDATE customers SET password = ? WHERE customer_id = ?";

            try (PreparedStatement updatePs =
                    con.prepareStatement(updateSql)) {

                updatePs.setString(1, hashedPassword);
                updatePs.setInt(2, customerId);

                int updated = updatePs.executeUpdate();

                if (updated > 0) {

                    // Invalidate the session after password change
                    session.invalidate();

                    response.sendRedirect(
                            "login.jsp?message=passwordChanged");

                } else {
                    response.sendRedirect(
                            "change_password.jsp?error=Password+update+failed");
                }
            }

        } catch (Exception e) {

            getServletContext().log("Password change failed.", e);

            response.sendRedirect(
                    "change_password.jsp?error=Unable+to+change+password");
        }
    }
}
