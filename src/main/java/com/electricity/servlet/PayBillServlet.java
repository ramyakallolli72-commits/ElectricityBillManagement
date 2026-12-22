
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

@WebServlet("/payBill")
public class PayBillServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int customerId = (Integer) session.getAttribute("customerId");
        int billId;

        try {
            billId = Integer.parseInt(request.getParameter("billId"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid bill ID.");
            return;
        }

        String paymentMethod = request.getParameter("paymentMethod");

        if (!"UPI".equals(paymentMethod)
                && !"Card".equals(paymentMethod)
                && !"Net Banking".equals(paymentMethod)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid payment method.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String checkSql =
                        "SELECT amount, status FROM electricity_bills " +
                        "WHERE bill_id = ? AND customer_id = ? FOR UPDATE";

                PreparedStatement check = con.prepareStatement(checkSql);
                check.setInt(1, billId);
                check.setInt(2, customerId);

                ResultSet rs = check.executeQuery();

                if (!rs.next()) {
                    con.rollback();
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "Bill not found.");
                    return;
                }

                if (!"Unpaid".equalsIgnoreCase(rs.getString("status"))) {
                    con.rollback();
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "This bill has already been paid.");
                    return;
                }

                java.math.BigDecimal amount = rs.getBigDecimal("amount");

                String paymentSql =
                        "INSERT INTO payments " +
                        "(bill_id, customer_id, amount, payment_method, status) " +
                        "VALUES (?, ?, ?, ?, 'Successful')";

                PreparedStatement payment = con.prepareStatement(paymentSql);
                payment.setInt(1, billId);
                payment.setInt(2, customerId);
                payment.setBigDecimal(3, amount);
                payment.setString(4, paymentMethod);
                payment.executeUpdate();

                String updateSql =
                        "UPDATE electricity_bills SET status = 'Paid' " +
                        "WHERE bill_id = ? AND customer_id = ?";

                PreparedStatement update = con.prepareStatement(updateSql);
                update.setInt(1, billId);
                update.setInt(2, customerId);
                update.executeUpdate();

                con.commit();

                response.sendRedirect("viewBills");

            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            throw new ServletException("Payment failed.", e);
        }
    }
}
