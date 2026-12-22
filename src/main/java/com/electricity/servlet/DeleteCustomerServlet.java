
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

@WebServlet("/deleteCustomer")
public class DeleteCustomerServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Check admin session without creating a new session
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            // Get and validate Customer ID
            int customerId;

            try {
                customerId = Integer.parseInt(
                        request.getParameter("customerId"));

                if (customerId <= 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {
                out.println("<h2>Invalid Customer ID!</h2>");
                out.println("<a href='viewCustomers'>Back to Customers</a>");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                // Check whether the customer has existing bills
                String checkSql =
                        "SELECT COUNT(*) FROM electricity_bills "
                        + "WHERE customer_id = ?";

                try (PreparedStatement check =
                             con.prepareStatement(checkSql)) {

                    check.setInt(1, customerId);

                    try (ResultSet rs = check.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {

                            out.println("<html><body "
                                    + "style='font-family:Arial;padding:30px;'>");

                            out.println("<h2 style='color:#1769aa;'>"
                                    + "Cannot Delete Customer!</h2>");

                            out.println("<p>This customer has existing "
                                    + "electricity bills.</p>");

                            out.println("<a href='viewCustomers'>"
                                    + "Back to Customers</a>");

                            out.println("</body></html>");
                            return;
                        }
                    }
                }

                // Delete customer if no bills exist
                String deleteSql =
                        "DELETE FROM customers WHERE customer_id = ?";

                try (PreparedStatement delete =
                             con.prepareStatement(deleteSql)) {

                    delete.setInt(1, customerId);

                    int result = delete.executeUpdate();

                    out.println("<html><body "
                            + "style='font-family:Arial;text-align:center;"
                            + "padding:40px;'>");

                    if (result > 0) {

                        out.println("<h2 style='color:#1769aa;'>"
                                + "Customer Deleted Successfully!</h2>");

                    } else {

                        out.println("<h2>Customer Not Found!</h2>");
                    }

                    out.println("<br><a href='viewCustomers'>"
                            + "Back to Customers</a>");

                    out.println("</body></html>");
                }
            }

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to delete customer.", e);
        }
    }
}
