
package com.electricity.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.electricity.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/searchCustomer")
public class SearchCustomerServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String search = request.getParameter("search");

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            out.println("<html><head><title>Search Results</title>");
            out.println("<style>");
            out.println("body{font-family:Arial;background:#f2f5f9;padding:30px;}");
            out.println("h2{color:#1769aa;text-align:center;}");
            out.println("table{width:100%;background:white;border-collapse:collapse;}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:left;}");
            out.println("th{background:#1769aa;color:white;}");
            out.println("a{color:#1769aa;}");
            out.println("</style></head><body>");

            out.println("<h2>Customer Search Results</h2>");

            if (search == null || search.trim().isEmpty()) {
                out.println("<p>Please enter a Customer ID or Name.</p>");
            } else {
                String sql = "SELECT customer_id, full_name, mobile, email, address "
                           + "FROM customers WHERE CAST(customer_id AS CHAR) = ? "
                           + "OR full_name LIKE ? ORDER BY customer_id";

                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, search.trim());
                    ps.setString(2, "%" + search.trim() + "%");

                    try (ResultSet rs = ps.executeQuery()) {

                        out.println("<table>");
                        out.println("<tr><th>Customer ID</th><th>Name</th>"
                                  + "<th>Mobile</th><th>Email</th><th>Address</th></tr>");

                        boolean found = false;

                        while (rs.next()) {
                            found = true;
                            out.println("<tr>");
                            out.println("<td>" + rs.getInt("customer_id") + "</td>");
                            out.println("<td>" + rs.getString("full_name") + "</td>");
                            out.println("<td>" + rs.getString("mobile") + "</td>");
                            out.println("<td>" + rs.getString("email") + "</td>");
                            out.println("<td>" + rs.getString("address") + "</td>");
                            out.println("</tr>");
                        }

                        out.println("</table>");

                        if (!found) {
                            out.println("<p>No customer found.</p>");
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    out.println("<p>Unable to search customers. Please try again.</p>");
                }
            }

            out.println("<br><a href='search_customer.jsp'>Search Again</a>");
            out.println("<br><br><a href='admin_dashboard.jsp'>Back to Dashboard</a>");
            out.println("</body></html>");
        }
    }
}
