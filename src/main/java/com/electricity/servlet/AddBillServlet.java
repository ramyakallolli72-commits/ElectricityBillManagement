
package com.electricity.servlet;

import com.electricity.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;

@WebServlet("/addBill")
public class AddBillServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int customerId = Integer.parseInt(request.getParameter("customerId"));
        String billingMonth = request.getParameter("billingMonth");
        int unitsConsumed = Integer.parseInt(request.getParameter("unitsConsumed"));
        double amount = Double.parseDouble(request.getParameter("amount"));
        Date dueDate = Date.valueOf(request.getParameter("dueDate"));

        String sql = "INSERT INTO electricity_bills " +
                "(customer_id, billing_month, units_consumed, amount, due_date, status) " +
                "VALUES (?, ?, ?, ?, ?, 'Unpaid')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.setString(2, billingMonth);
            ps.setInt(3, unitsConsumed);
            ps.setDouble(4, amount);
            ps.setDate(5, dueDate);

            int result = ps.executeUpdate();

            if (result > 0) {
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().println("<h2>Bill Generated Successfully!</h2>");
                response.getWriter().println("<a href='add_bill.jsp'>Add Another Bill</a><br>");
                response.getWriter().println("<a href='admin_dashboard.jsp'>Admin Dashboard</a>");
            }

        } catch (SQLException e) {
            throw new ServletException("Unable to generate bill. Check the Customer ID and database connection.", e);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid date or number entered.");
        }
    }
}
