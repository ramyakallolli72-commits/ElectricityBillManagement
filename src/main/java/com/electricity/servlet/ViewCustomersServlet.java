
package com.electricity.servlet;

import com.electricity.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/viewCustomers")
public class ViewCustomersServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        if (request.getSession(false) == null ||
            request.getSession(false).getAttribute("adminId") == null) {

            response.sendRedirect("login.jsp");
            return;
        }

        String sql = "SELECT customer_id, full_name, mobile, email, address "
                   + "FROM customers ORDER BY customer_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            var out = response.getWriter();

            out.println("<html><head><title>View Customers</title>");
            out.println("<style>");

            out.println("body{font-family:Arial;background:#eff6ff;padding:30px;}");
            out.println("h2{color:#1769aa;text-align:center;}");
            out.println("table{width:100%;background:white;border-collapse:collapse;}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:left;}");
            out.println("th{background:#1769aa;color:white;}");
            out.println("a{color:#1769aa;text-decoration:none;}");
            out.println(".delete{background:#dc2626;color:white;border:none;"
                    + "padding:9px 14px;border-radius:5px;cursor:pointer;}");
            out.println(".delete:hover{background:#b91c1c;}");

            out.println("</style></head><body>");

            out.println("<h2>Registered Customers</h2>");
            out.println("<table>");

            out.println("<tr><th>ID</th><th>Name</th><th>Mobile</th>"
                    + "<th>Email</th><th>Address</th><th>Action</th></tr>");

            boolean found = false;

            while (rs.next()) {
                found = true;

                int customerId = rs.getInt("customer_id");

                out.println("<tr>");

                out.println("<td><a href='customerDetails?customerId="+ customerId + "'>" + customerId + "</a></td>");
                out.println("<td>" + escape(rs.getString("full_name")) + "</td>");
                out.println("<td>" + escape(rs.getString("mobile")) + "</td>");
                out.println("<td>" + escape(rs.getString("email")) + "</td>");
                out.println("<td>" + escape(rs.getString("address")) + "</td>");

                out.println("<td>");
                out.println("<form action='deleteCustomer' method='post' "
                        + "onsubmit=\"return confirm('Are you sure you want to delete this customer?');\">");

                out.println("<input type='hidden' name='customerId' value='"
                        + customerId + "'>");

                out.println("<button type='submit' class='delete'>Delete</button>");

                out.println("</form>");
                out.println("</td>");

                out.println("</tr>");
            }

            if (!found) {
                out.println("<tr><td colspan='6'>No customers registered.</td></tr>");
            }

            out.println("</table>");

            out.println("<p><a href='admin_dashboard.jsp'>Back to Dashboard</a></p>");

            out.println("</body></html>");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Unable to load customers.");
        }
    }

    private String escape(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
