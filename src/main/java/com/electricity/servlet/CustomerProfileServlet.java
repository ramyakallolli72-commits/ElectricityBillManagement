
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

@WebServlet("/customerProfile")
public class CustomerProfileServlet extends HttpServlet {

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

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                var out = response.getWriter();

                out.println("<html><head><title>My Profile</title>");
                out.println("<style>");
                out.println("body{font-family:Arial;background:#f2f5f9;padding:30px;}");
                out.println(".box{max-width:500px;margin:40px auto;background:white;padding:25px;border-radius:10px;}");
                out.println("h2{color:#1769aa;text-align:center;}");
                out.println("p{padding:10px;border-bottom:1px solid #ddd;}");
                out.println("a{color:#1769aa;}");
                out.println("</style></head><body>");

                out.println("<div class='box'>");
                out.println("<h2>My Profile</h2>");

                if (rs.next()) {
                    out.println("<p><b>Customer ID:</b> " + rs.getInt("customer_id") + "</p>");
                    out.println("<p><b>Full Name:</b> " + rs.getString("full_name") + "</p>");
                    out.println("<p><b>Mobile:</b> " + rs.getString("mobile") + "</p>");
                    out.println("<p><b>Email:</b> " + rs.getString("email") + "</p>");
                    out.println("<p><b>Address:</b> " + rs.getString("address") + "</p>");
                } else {
                    out.println("<p>Customer profile not found.</p>");
                }

                out.println("<br><a href='customer_dashboard.jsp'>Back to Dashboard</a>");
                out.println("</div></body></html>");
            }

        } catch (Exception e) {
            throw new ServletException("Unable to display customer profile.", e);
        }
    }
}
