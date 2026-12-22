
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

@WebServlet("/billDetails")
public class BillDetailsServlet extends HttpServlet {

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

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

        String billIdText = request.getParameter("billId");

        if (billIdText == null || !billIdText.matches("\\d+")) {
            response.sendError(400, "Invalid Bill ID");
            return;
        }

        int billId = Integer.parseInt(billIdText);

        String sql = "SELECT b.bill_id, b.billing_month, "
                + "b.units_consumed, b.amount, b.due_date, b.status, "
                + "c.customer_id, c.full_name, c.mobile, c.email, c.address "
                + "FROM electricity_bills b "
                + "JOIN customers c ON b.customer_id=c.customer_id "
                + "WHERE b.bill_id=?";

        out.println("<!DOCTYPE html><html><head>");
        out.println("<title>Bill Details</title>");
        out.println("<style>");
        out.println("body{font-family:Arial;background:#f4f7fb;padding:30px;}");
        out.println(".container{background:white;max-width:650px;margin:auto;padding:25px;border-radius:10px;box-shadow:0 2px 10px #ccc;}");
        out.println("h2{color:#1769aa;text-align:center;}");
        out.println("h3{color:#1769aa;border-bottom:1px solid #ddd;padding-bottom:8px;}");
        out.println("p{padding:7px;border-bottom:1px solid #eee;}");
        out.println("a{color:#1769aa;}");
        out.println("</style></head><body>");

        out.println("<div class='container'>");
        out.println("<h2>Complete Bill Details</h2>");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, billId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    response.sendError(404, "Bill not found");
                    return;
                }

                out.println("<h3>Customer Information</h3>");
                out.println("<p><b>Customer ID:</b> "
                        + rs.getInt("customer_id") + "</p>");
                out.println("<p><b>Name:</b> "
                        + escape(rs.getString("full_name")) + "</p>");
                out.println("<p><b>Mobile:</b> "
                        + escape(rs.getString("mobile")) + "</p>");
                out.println("<p><b>Email:</b> "
                        + escape(rs.getString("email")) + "</p>");
                out.println("<p><b>Address:</b> "
                        + escape(rs.getString("address")) + "</p>");

                out.println("<h3>Electricity Bill Information</h3>");
                out.println("<p><b>Bill ID:</b> "
                        + rs.getInt("bill_id") + "</p>");
                out.println("<p><b>Billing Month:</b> "
                        + escape(rs.getString("billing_month")) + "</p>");
                out.println("<p><b>Units Consumed:</b> "
                        + rs.getInt("units_consumed") + "</p>");
                out.println("<p><b>Amount:</b> ₹"
                        + rs.getBigDecimal("amount") + "</p>");
                out.println("<p><b>Due Date:</b> "
                        + rs.getDate("due_date") + "</p>");
                out.println("<p><b>Status:</b> "
                        + escape(rs.getString("status")) + "</p>");
            }

            out.println("<h3>Payment Information</h3>");

            String paymentSql =
                    "SELECT payment_id, amount, payment_date, "
                    + "payment_method, status FROM payments "
                    + "WHERE bill_id=? ORDER BY payment_date DESC";

            try (PreparedStatement paymentPs =
                         con.prepareStatement(paymentSql)) {

                paymentPs.setInt(1, billId);

                try (ResultSet paymentRs = paymentPs.executeQuery()) {

                    boolean found = false;

                    while (paymentRs.next()) {
                        found = true;

                        out.println("<p><b>Payment ID:</b> "
                                + paymentRs.getInt("payment_id") + "</p>");
                        out.println("<p><b>Payment Amount:</b> ₹"
                                + paymentRs.getBigDecimal("amount") + "</p>");
                        out.println("<p><b>Payment Date:</b> "
                                + paymentRs.getTimestamp("payment_date") + "</p>");
                        out.println("<p><b>Payment Method:</b> "
                                + escape(paymentRs.getString("payment_method")) + "</p>");
                        out.println("<p><b>Payment Status:</b> "
                                + escape(paymentRs.getString("status")) + "</p>");
                    }

                    if (!found) {
                        out.println("<p>No payment records found for this bill.</p>");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p style='color:red;'>Unable to load bill details.</p>");
        }

        out.println("<br><a href='viewAllBills'>Back to All Bills</a>");
        out.println("</div></body></html>");
    }
}
