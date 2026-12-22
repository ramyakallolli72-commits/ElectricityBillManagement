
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

@WebServlet("/editCustomer")
public class EditCustomerServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            int customerId = Integer.parseInt(request.getParameter("customerId"));

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM customers WHERE customer_id = ?")) {

                ps.setInt(1, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    out.println("<html><head><title>Edit Customer</title>");
                    out.println("<style>");
                    out.println("body{font-family:Arial;background:#f2f5f9;padding:30px;}");
                    out.println(".box{max-width:500px;margin:30px auto;background:white;padding:25px;border-radius:10px;}");
                    out.println("h2{color:#1769aa;text-align:center;}");
                    out.println("input{width:100%;padding:10px;margin:10px 0;box-sizing:border-box;}");
                    out.println("button{width:100%;padding:12px;background:#1769aa;color:white;border:0;cursor:pointer;}");
                    out.println("a{color:#1769aa;}");
                    out.println("</style></head><body><div class='box'>");

                    if (rs.next()) {

                        out.println("<h2>Edit Customer Details</h2>");

                        out.println("<form action='editCustomer' method='post'>");

                        out.println("<input type='hidden' name='customerId' value='"
                                + rs.getInt("customer_id") + "'>");

                        out.println("<label>Full Name</label>");
                        out.println("<input type='text' name='fullName' value='"
                                + escape(rs.getString("full_name")) + "' required>");

                        out.println("<label>Mobile</label>");
                        out.println("<input type='text' name='mobile' value='"
                                + escape(rs.getString("mobile")) + "' required>");

                        out.println("<label>Email</label>");
                        out.println("<input type='email' name='email' value='"
                                + escape(rs.getString("email")) + "' required>");

                        out.println("<label>Address</label>");
                        out.println("<input type='text' name='address' value='"
                                + escape(rs.getString("address")) + "' required>");

                        out.println("<button type='submit'>Save Changes</button>");
                        out.println("</form>");

                    } else {
                        out.println("<h2>Customer Not Found</h2>");
                        out.println("<p>No customer exists with ID: " + customerId + "</p>");
                    }

                    out.println("<br><a href='edit_customer.jsp'>Search Another Customer</a>");
                    out.println("<br><br><a href='admin_dashboard.jsp'>Back to Dashboard</a>");
                    out.println("</div></body></html>");
                }

            } catch (NumberFormatException e) {
                out.println("Invalid Customer ID.");
            } catch (Exception e) {
                e.printStackTrace();
                out.println("Unable to retrieve customer details.");
            }
        }
    }

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            int customerId = Integer.parseInt(request.getParameter("customerId"));
            String name = request.getParameter("fullName");
            String mobile = request.getParameter("mobile");
            String email = request.getParameter("email");
            String address = request.getParameter("address");

            if (name == null || mobile == null || email == null || address == null
                    || name.trim().isEmpty() || mobile.trim().isEmpty()
                    || email.trim().isEmpty() || address.trim().isEmpty()
                    || !mobile.matches("\\d{10}")) {

                out.println("Invalid details. Please enter all fields and a valid 10-digit mobile number.");
                return;
            }

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "UPDATE customers SET full_name=?, mobile=?, email=?, address=? WHERE customer_id=?")) {

                ps.setString(1, name.trim());
                ps.setString(2, mobile.trim());
                ps.setString(3, email.trim());
                ps.setString(4, address.trim());
                ps.setInt(5, customerId);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    out.println("<html><body style='font-family:Arial;text-align:center;padding:40px;'>");
                    out.println("<h2 style='color:#1769aa;'>Customer Updated Successfully!</h2>");
                    out.println("<p>Customer ID: " + customerId + "</p>");
                    out.println("<a href='edit_customer.jsp'>Edit Another Customer</a><br><br>");
                    out.println("<a href='admin_dashboard.jsp'>Back to Dashboard</a>");
                    out.println("</body></html>");
                } else {
                    out.println("Customer not found.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                out.println("Unable to update customer. Check whether the email is already used.");
            }
        } catch (NumberFormatException e) {
            response.getWriter().println("Invalid Customer ID.");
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
