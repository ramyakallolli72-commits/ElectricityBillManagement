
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
import java.sql.ResultSet;

@WebServlet("/viewAllPayments")
public class ViewAllPaymentsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        String sql = "SELECT p.payment_id, p.customer_id, c.full_name, " +
                "p.bill_id, p.amount, p.payment_date, " +
                "p.payment_method, p.status " +
                "FROM payments p " +
                "JOIN customers c ON p.customer_id = c.customer_id " +
                "ORDER BY p.payment_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            var out = response.getWriter();

            out.println("<html><head><title>All Payments</title>");
            out.println("<style>");
            out.println("body{font-family:Arial;background:#f2f5f9;padding:30px;}");
            out.println("h2{color:#1769aa;}");
            out.println("table{width:100%;border-collapse:collapse;background:white;}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:center;}");
            out.println("th{background:#1769aa;color:white;}");
            out.println("</style></head><body>");

            out.println("<h2>All Customer Payments</h2>");

            out.println("<table>");
            out.println("<tr><th>Payment ID</th><th>Customer ID</th>" +
                    "<th>Customer Name</th><th>Bill ID</th>" +
                    "<th>Amount</th><th>Payment Date</th>" +
                    "<th>Payment Method</th><th>Status</th></tr>");

            boolean found = false;

            while (rs.next()) {
                found = true;

                out.println("<tr>");
                out.println("<td>" + rs.getInt("payment_id") + "</td>");
                out.println("<td>" + rs.getInt("customer_id") + "</td>");
                out.println("<td>" + rs.getString("full_name") + "</td>");
                out.println("<td>" + rs.getInt("bill_id") + "</td>");
                out.println("<td>₹" + rs.getBigDecimal("amount") + "</td>");
                out.println("<td>" + rs.getTimestamp("payment_date") + "</td>");
                out.println("<td>" + rs.getString("payment_method") + "</td>");
                out.println("<td>" + rs.getString("status") + "</td>");
                out.println("</tr>");
            }

            out.println("</table>");

            if (!found) {
                out.println("<p>No payments found.</p>");
            }

            out.println("<br><a href='admin_dashboard.jsp'>Back to Dashboard</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            throw new ServletException("Unable to display all payments.", e);
        }
    }
}
