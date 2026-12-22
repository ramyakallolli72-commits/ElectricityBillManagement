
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

@WebServlet("/searchBills")
public class SearchBillServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String keyword = request.getParameter("keyword");

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>Search Bills</title>");
        out.println("<style>");
        out.println("body{font-family:Arial;background:#f4f7fb;padding:30px;}");
        out.println("h2{color:#1769aa;text-align:center;}");
        out.println(".search{text-align:center;margin:25px;}");
        out.println("input{padding:10px;width:300px;}");
        out.println("button{padding:10px 18px;background:#1769aa;color:white;border:0;cursor:pointer;}");
        out.println("table{width:100%;border-collapse:collapse;background:white;}");
        out.println("th,td{padding:12px;border:1px solid #ddd;text-align:center;}");
        out.println("th{background:#1769aa;color:white;}");
        out.println("a{color:#1769aa;}");
        out.println("</style></head><body>");

        out.println("<h2>Search Electricity Bills</h2>");

        out.println("<div class='search'>");
        out.println("<form action='searchBills' method='get'>");
        out.println("<input type='text' name='keyword' placeholder='Enter Bill ID, Customer ID or Name' required>");
        out.println("<button type='submit'>Search</button>");
        out.println("</form></div>");

        if (keyword != null && !keyword.isBlank()) {

            String sql = "SELECT b.bill_id, b.customer_id, c.full_name, "
                    + "b.billing_month, b.units_consumed, b.amount, "
                    + "b.due_date, b.status "
                    + "FROM electricity_bills b "
                    + "JOIN customers c ON b.customer_id=c.customer_id "
                    + "WHERE CAST(b.bill_id AS CHAR) LIKE ? "
                    + "OR CAST(b.customer_id AS CHAR) LIKE ? "
                    + "OR c.full_name LIKE ? "
                    + "ORDER BY b.bill_id DESC";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                String search = "%" + keyword.trim() + "%";

                ps.setString(1, search);
                ps.setString(2, search);
                ps.setString(3, search);

                try (ResultSet rs = ps.executeQuery()) {

                    out.println("<table>");
                    out.println("<tr><th>Bill ID</th><th>Customer ID</th>");
                    out.println("<th>Customer Name</th><th>Month</th>");
                    out.println("<th>Units</th><th>Amount</th>");
                    out.println("<th>Due Date</th><th>Status</th></tr>");

                    boolean found = false;

                    while (rs.next()) {
                        found = true;

                        out.println("<tr>");
                        out.println("<td>" + rs.getInt("bill_id") + "</td>");
                        out.println("<td>" + rs.getInt("customer_id") + "</td>");
                        out.println("<td>" + rs.getString("full_name") + "</td>");
                        out.println("<td>" + rs.getString("billing_month") + "</td>");
                        out.println("<td>" + rs.getInt("units_consumed") + "</td>");
                        out.println("<td>₹" + rs.getBigDecimal("amount") + "</td>");
                        out.println("<td>" + rs.getDate("due_date") + "</td>");
                        out.println("<td>" + rs.getString("status") + "</td>");
                        out.println("</tr>");
                    }

                    out.println("</table>");

                    if (!found) {
                        out.println("<p style='text-align:center;color:red;'>No bills found!</p>");
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                out.println("<p style='color:red;text-align:center;'>Unable to search bills.</p>");
            }
        }

        out.println("<br><a href='admin_dashboard.jsp'>Back to Dashboard</a>");
        out.println("<br><br><a href='viewAllBills'>View All Bills</a>");
        out.println("</body></html>");
    }
}
