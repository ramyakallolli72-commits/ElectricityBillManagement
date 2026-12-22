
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

@WebServlet("/viewBills")
public class ViewBillsServlet extends HttpServlet {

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

        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM electricity_bills "
                       + "WHERE customer_id = ? ORDER BY bill_id DESC";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, customerId);

            ResultSet rs = ps.executeQuery();

            var out = response.getWriter();

            out.println("<html><head><title>My Electricity Bills</title>");
            out.println("<style>");

            out.println("body{font-family:Arial;background:#f2f5f9;padding:30px;}");
            out.println("h2{color:#1769aa;}");
            out.println("table{width:100%;border-collapse:collapse;background:white;}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:center;}");
            out.println("th{background:#1769aa;color:white;}");
            out.println("button{background:#1769aa;color:white;border:none;"
                    + "padding:8px 15px;border-radius:5px;cursor:pointer;margin:3px;}");

            out.println("@media print{");
            out.println("body.printing tr:not(.selected){display:none;}");
            out.println("body.printing tr.selected{display:table-row;}");
            out.println("body.printing th:nth-child(7),body.printing td:nth-child(7){display:none;}");
            out.println("body.printing a{display:none;}");
            out.println("body.printing button{display:none;}");
            out.println("}");

            out.println("</style>");

            out.println("<script>");
            out.println("function printBill(button){");
            out.println("var row=button.closest('tr');");
            out.println("document.body.classList.add('printing');");
            out.println("row.classList.add('selected');");
            out.println("window.print();");
            out.println("document.body.classList.remove('printing');");
            out.println("row.classList.remove('selected');");
            out.println("}");
            out.println("</script>");

            out.println("</head><body>");

            out.println("<h2>My Electricity Bills</h2>");

            out.println("<table>");
            out.println("<tr><th>Bill ID</th><th>Month</th><th>Units</th>"
                    + "<th>Amount</th><th>Due Date</th><th>Status</th>"
                    + "<th>Action</th></tr>");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int billId = rs.getInt("bill_id");
                String status = rs.getString("status");

                out.println("<tr>");

                out.println("<td>" + billId + "</td>");
                out.println("<td>" + rs.getString("billing_month") + "</td>");
                out.println("<td>" + rs.getInt("units_consumed") + "</td>");
                out.println("<td>₹" + rs.getBigDecimal("amount") + "</td>");
                out.println("<td>" + rs.getDate("due_date") + "</td>");
                out.println("<td>" + status + "</td>");

                out.println("<td>");

                out.println("<button type='button' onclick='printBill(this)'>Print Bill</button>");

                out.println("<form action='downloadBill' method='get' style='display:inline;'>");
                out.println("<input type='hidden' name='billId' value='" + billId + "'>");
                out.println("<button type='submit'>Download PDF</button>");
                out.println("</form>");

                if ("Unpaid".equalsIgnoreCase(status)) {

                    out.println("<form action='payment.jsp' method='get' style='display:inline;'>");
                    out.println("<input type='hidden' name='billId' value='" + billId + "'>");
                    out.println("<button type='submit'>Pay Now</button>");
                    out.println("</form>");

                } else {
                    out.println("<br>Completed");
                }

                out.println("</td>");
                out.println("</tr>");
            }

            out.println("</table>");

            if (!found) {
                out.println("<p>No electricity bills found.</p>");
            }

            out.println("<br><a href='customer_dashboard.jsp'>Back to Dashboard</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            throw new ServletException("Unable to display bills.", e);
        }
    }
}
