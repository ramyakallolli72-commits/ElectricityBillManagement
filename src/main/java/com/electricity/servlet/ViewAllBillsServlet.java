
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

@WebServlet("/viewAllBills")
public class ViewAllBillsServlet extends HttpServlet {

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
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>All Electricity Bills</title>");
        out.println("<style>");
        out.println("body{font-family:Arial;background:#f4f7fb;padding:30px;}");
        out.println("h2{color:#1769aa;text-align:center;}");
        out.println("table{width:100%;border-collapse:collapse;background:white;}");
        out.println("th,td{padding:12px;border:1px solid #ddd;text-align:center;}");
        out.println("th{background:#1769aa;color:white;}");
        out.println("button{background:#1769aa;color:white;border:0;padding:8px 12px;cursor:pointer;border-radius:4px;}");
        out.println(".edit{background:#e69500;}");
        out.println(".delete{background:#d32f2f;}");
        out.println("a{color:#1769aa;}");
        out.println("</style></head><body>");

        out.println("<h2>All Electricity Bills</h2>");

        String message = request.getParameter("message");

        if ("updated".equals(message)) {
            out.println("<p style='color:green;text-align:center;'>Bill updated successfully!</p>");
        } else if ("deleted".equals(message)) {
            out.println("<p style='color:green;text-align:center;'>Bill deleted successfully!</p>");
        } else if ("paymentExists".equals(message)) {
            out.println("<p style='color:red;text-align:center;'>Cannot delete this bill because payment records exist.</p>");
        }

        out.println("<table>");
        out.println("<tr><th>Bill ID</th><th>Customer ID</th>");
        out.println("<th>Customer Name</th><th>Month</th>");
        out.println("<th>Units</th><th>Amount</th>");
        out.println("<th>Due Date</th><th>Status</th><th>Action</th></tr>");

        String sql = "SELECT b.bill_id, b.customer_id, c.full_name, "
                + "b.billing_month, b.units_consumed, b.amount, "
                + "b.due_date, b.status "
                + "FROM electricity_bills b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "ORDER BY b.bill_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int billId = rs.getInt("bill_id");

                out.println("<tr>");
                out.println("<td><a href='billDetails?billId="+ billId + "'>" + billId + "</a></td>");
                out.println("<td>" + rs.getInt("customer_id") + "</td>");
                out.println("<td>" + rs.getString("full_name") + "</td>");
                out.println("<td>" + rs.getString("billing_month") + "</td>");
                out.println("<td>" + rs.getInt("units_consumed") + "</td>");
                out.println("<td>₹" + rs.getBigDecimal("amount") + "</td>");
                out.println("<td>" + rs.getDate("due_date") + "</td>");
                out.println("<td>" + rs.getString("status") + "</td>");

                out.println("<td>");

                out.println("<form action='adminDownloadBill' method='get'>");
                out.println("<input type='hidden' name='billId' value='" + billId + "'>");
                out.println("<button type='submit'>Download PDF</button>");
                out.println("</form><br>");

                out.println("<form action='editBill.jsp' method='get'>");
                out.println("<input type='hidden' name='billId' value='" + billId + "'>");
                out.println("<button type='submit' class='edit'>Edit Bill</button>");
                out.println("</form><br>");

                out.println("<form action='deleteBill' method='post' "
                        + "onsubmit=\"return confirm('Are you sure you want to delete this bill?');\">");
                out.println("<input type='hidden' name='billId' value='" + billId + "'>");
                out.println("<button type='submit' class='delete'>Delete Bill</button>");
                out.println("</form>");

                out.println("</td>");
                out.println("</tr>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<tr><td colspan='9'>Unable to load bills.</td></tr>");
        }

        out.println("</table>");
        out.println("<br><a href='admin_dashboard.jsp'>Back to Dashboard</a>");
        out.println("</body></html>");
    }
}
