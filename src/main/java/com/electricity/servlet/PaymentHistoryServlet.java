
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

@WebServlet("/paymentHistory")
public class PaymentHistoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int customerId = (Integer) session.getAttribute("customerId");

        response.setContentType("text/html;charset=UTF-8");

        String sql = "SELECT p.payment_id, p.bill_id, "
                + "p.amount, p.payment_date, p.payment_method, p.status, "
                + "b.billing_month "
                + "FROM payments p "
                + "JOIN electricity_bills b ON p.bill_id = b.bill_id "
                + "WHERE p.customer_id = ? "
                + "ORDER BY p.payment_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                var out = response.getWriter();

                out.println("<html><head><title>Payment History</title>");
                out.println("<style>");
                out.println("body{font-family:Arial;background:#f2f5f9;padding:30px;}");
                out.println("h2{color:#1769aa;}");
                out.println("table{width:100%;border-collapse:collapse;background:white;}");
                out.println("th,td{padding:12px;border:1px solid #ddd;text-align:center;}");
                out.println("th{background:#1769aa;color:white;}");
                out.println("button{background:#1769aa;color:white;border:0;padding:8px 12px;cursor:pointer;border-radius:4px;}");
                out.println("</style></head><body>");

                out.println("<h2>My Payment History</h2>");
                out.println("<table>");

                out.println("<tr><th>Payment ID</th><th>Bill ID</th>"
                        + "<th>Month</th><th>Amount</th><th>Date</th>"
                        + "<th>Method</th><th>Status</th><th>Receipt</th></tr>");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    int paymentId = rs.getInt("payment_id");
                    String status = rs.getString("status");

                    out.println("<tr>");
                    out.println("<td>" + paymentId + "</td>");
                    out.println("<td>" + rs.getInt("bill_id") + "</td>");
                    out.println("<td>" + rs.getString("billing_month") + "</td>");
                    out.println("<td>₹" + rs.getBigDecimal("amount") + "</td>");
                    out.println("<td>" + rs.getTimestamp("payment_date") + "</td>");
                    out.println("<td>" + rs.getString("payment_method") + "</td>");
                    out.println("<td>" + status + "</td>");

                    out.println("<td>");

                    if ("Successful".equalsIgnoreCase(status)) {
                        out.println("<form action='downloadReceipt' method='get'>");
                        out.println("<input type='hidden' name='paymentId' value='"
                                + paymentId + "'>");
                        out.println("<button type='submit'>Download Receipt</button>");
                        out.println("</form>");
                    } else {
                        out.println("Not Available");
                    }

                    out.println("</td>");
                    out.println("</tr>");
                }

                out.println("</table>");

                if (!found) {
                    out.println("<p>No payment history available.</p>");
                }

                out.println("<br><a href='customer_dashboard.jsp'>Back to Dashboard</a>");
                out.println("</body></html>");
            }

        } catch (Exception e) {
            throw new ServletException("Unable to display payment history.", e);
        }
    }
}
