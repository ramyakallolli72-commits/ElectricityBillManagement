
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

@WebServlet("/updateBill")
public class UpdateBillServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        try {
            int billId = Integer.parseInt(request.getParameter("billId"));
            String month = request.getParameter("billingMonth");
            int units = Integer.parseInt(request.getParameter("units"));
            double amount = Double.parseDouble(request.getParameter("amount"));
            String dueDate = request.getParameter("dueDate");
            String status = request.getParameter("status");

            if (billId <= 0 || units < 0 || amount < 0 ||
                    month == null || month.isBlank() ||
                    dueDate == null || dueDate.isBlank() ||
                    !("Paid".equals(status) || "Unpaid".equals(status))) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid bill details");
                return;
            }

            String sql = "UPDATE electricity_bills SET "
                    + "billing_month=?, units_consumed=?, amount=?, "
                    + "due_date=?, status=? WHERE bill_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, month);
                ps.setInt(2, units);
                ps.setDouble(3, amount);
                ps.setDate(4, java.sql.Date.valueOf(dueDate));
                ps.setString(5, status);
                ps.setInt(6, billId);

                int result = ps.executeUpdate();

                if (result > 0) {
                    response.sendRedirect("viewAllBills?message=updated");
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "Bill not found");
                }
            }

        } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
            "Please enter valid bill details");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to update bill");
        }
    }
}
