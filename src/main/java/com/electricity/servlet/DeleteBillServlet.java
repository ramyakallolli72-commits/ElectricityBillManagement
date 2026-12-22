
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

@WebServlet("/deleteBill")
public class DeleteBillServlet extends HttpServlet {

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

            if (billId <= 0) {
                response.sendError(400, "Invalid Bill ID");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                String checkSql =
                    "SELECT COUNT(*) FROM payments WHERE bill_id=?";

                try (PreparedStatement check = con.prepareStatement(checkSql)) {
                    check.setInt(1, billId);

                    try (ResultSet rs = check.executeQuery()) {
                        rs.next();

                        if (rs.getInt(1) > 0) {
                            response.sendRedirect(
                                "viewAllBills?message=paymentExists");
                            return;
                        }
                    }
                }

                String sql =
                    "DELETE FROM electricity_bills WHERE bill_id=?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, billId);

                    if (ps.executeUpdate() > 0) {
                        response.sendRedirect(
                            "viewAllBills?message=deleted");
                    } else {
                        response.sendError(404, "Bill not found");
                    }
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid Bill ID");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Unable to delete bill");
        }
    }
}
