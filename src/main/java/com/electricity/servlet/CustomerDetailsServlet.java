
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

@WebServlet("/customerDetails")
public class CustomerDetailsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Admin session verification
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try {
            // Validate Customer ID
            int customerId = Integer.parseInt(
                    request.getParameter("customerId"));

            if (customerId <= 0) {
                throw new NumberFormatException();
            }

            String sql = "SELECT customer_id, full_name, mobile, email, address "
                       + "FROM customers WHERE customer_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    var out = response.getWriter();

                    out.println("<html><head><title>Customer Details</title>");
                    out.println("<style>");
                    out.println("body{font-family:Arial;background:#eff6ff;padding:30px;}");
                    out.println(".box{background:white;max-width:600px;margin:40px auto;"
                            + "padding:30px;border-radius:12px;box-shadow:0 3px 12px #ddd;}");
                    out.println("h2{color:#1769aa;text-align:center;}");
                    out.println("p{padding:12px;border-bottom:1px solid #ddd;}");
                    out.println("a{display:inline-block;background:#1769aa;color:white;"
                            + "padding:10px 18px;text-decoration:none;border-radius:5px;}");
                    out.println("</style></head><body>");

                    out.println("<div class='box'>");
                    out.println("<h2>Customer Details</h2>");

                    if (rs.next()) {

                        out.println("<p><b>Customer ID:</b> "
                                + rs.getInt("customer_id") + "</p>");

                        out.println("<p><b>Full Name:</b> "
                                + escape(rs.getString("full_name")) + "</p>");

                        out.println("<p><b>Mobile:</b> "
                                + escape(rs.getString("mobile")) + "</p>");

                        out.println("<p><b>Email:</b> "
                                + escape(rs.getString("email")) + "</p>");

                        out.println("<p><b>Address:</b> "
                                + escape(rs.getString("address")) + "</p>");

                    } else {
                        out.println("<h3>Customer not found!</h3>");
                    }

                    out.println("<br><a href='viewCustomers'>Back to Customers</a>");
                    out.println("</div></body></html>");
                }
            }

        } catch (NumberFormatException e) {

            response.getWriter().println("Invalid Customer ID!");

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to load customer details.", e);
        }
    }

    // Prevent HTML injection
    private String escape(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
