
package com.electricity.servlet;

import com.electricity.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/overdueBills")
public class OverdueBillsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter();
             Connection con = DBConnection.getConnection()) {

            String sql = "SELECT b.bill_id, b.customer_id, c.full_name, " +
                    "c.mobile, b.billing_month, b.amount, b.due_date, " +
                    "DATEDIFF(CURRENT_DATE, b.due_date) AS days_overdue " +
                    "FROM electricity_bills b " +
                    "JOIN customers c ON b.customer_id = c.customer_id " +
                    "WHERE b.status = 'Unpaid' " +
                    "AND b.due_date < CURRENT_DATE " +
                    "ORDER BY b.due_date ASC";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            out.println("<!DOCTYPE html><html><head>");
            out.println("<title>Overdue Bills</title>");
            out.println("<style>");
            out.println("body{font-family:Arial;background:#f4f7fb;padding:25px;}");
            out.println("h2{color:#1769aa;}");
            out.println("table{width:100%;border-collapse:collapse;background:white;margin-top:20px;}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:left;}");
            out.println("th{background:#1769aa;color:white;}");
            out.println(".overdue{color:#d32f2f;font-weight:bold;}");
            out.println("a{color:#1769aa;text-decoration:none;font-weight:bold;}");
            out.println("</style></head><body>");

            out.println("<h2>Overdue Electricity Bills</h2>");
            out.println("<p>List of unpaid bills whose due dates have passed.</p>");

            out.println("<table>");
            out.println("<tr><th>Bill ID</th><th>Customer ID</th>");
            out.println("<th>Customer Name</th><th>Mobile</th>");
            out.println("<th>Billing Month</th><th>Amount</th>");
            out.println("<th>Due Date</th><th>Days Overdue</th></tr>");

            boolean found = false;

            while (rs.next()) {
                found = true;

                out.println("<tr>");
                out.println("<td>" + rs.getInt("bill_id") + "</td>");
                out.println("<td>" + rs.getInt("customer_id") + "</td>");
                out.println("<td>" + rs.getString("full_name") + "</td>");
                out.println("<td>" + rs.getString("mobile") + "</td>");
                out.println("<td>" + rs.getString("billing_month") + "</td>");
                out.println("<td>₹" + rs.getBigDecimal("amount") + "</td>");
                out.println("<td>" + rs.getDate("due_date") + "</td>");
                out.println("<td class='overdue'>" +
                        rs.getInt("days_overdue") + " days</td>");
                out.println("</tr>");
            }

            if (!found) {
                out.println("<tr><td colspan='8' style='text-align:center;'>");
                out.println("No overdue bills found.</td></tr>");
            }

            out.println("</table>");
            out.println("<br><a href='admin_dashboard.jsp'>Back to Dashboard</a>");
            out.println("</body></html>");

            rs.close();
            ps.close();

        } catch (Exception e) {
            throw new ServletException("Unable to display overdue bills.", e);
        }
    }
}
