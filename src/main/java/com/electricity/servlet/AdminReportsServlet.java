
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

@WebServlet("/adminReports")
public class AdminReportsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int totalCustomers = 0;
        int totalBills = 0;
        int paidBills = 0;
        int unpaidBills = 0;
        int successfulPayments = 0;
        double totalRevenue = 0;

        try (Connection con = DBConnection.getConnection()) {

            String[] queries = {
                "SELECT COUNT(*) FROM customers",
                "SELECT COUNT(*) FROM electricity_bills",
                "SELECT COUNT(*) FROM electricity_bills WHERE status='Paid'",
                "SELECT COUNT(*) FROM electricity_bills WHERE status='Unpaid'",
                "SELECT COUNT(*) FROM payments WHERE status='Successful'"
            };

            try (PreparedStatement ps = con.prepareStatement(queries[0]);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalCustomers = rs.getInt(1);
            }

            try (PreparedStatement ps = con.prepareStatement(queries[1]);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalBills = rs.getInt(1);
            }

            try (PreparedStatement ps = con.prepareStatement(queries[2]);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) paidBills = rs.getInt(1);
            }

            try (PreparedStatement ps = con.prepareStatement(queries[3]);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) unpaidBills = rs.getInt(1);
            }

            try (PreparedStatement ps = con.prepareStatement(queries[4]);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) successfulPayments = rs.getInt(1);
            }

            String revenueSql =
                "SELECT COALESCE(SUM(amount),0) FROM payments WHERE status='Successful'";

            try (PreparedStatement ps = con.prepareStatement(revenueSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalRevenue = rs.getDouble(1);
            }

        } catch (Exception e) {
            throw new ServletException("Unable to generate reports.", e);
        }

        int totalStatusBills = paidBills + unpaidBills;

        double paidPercentage = totalStatusBills == 0
                ? 0 : (paidBills * 100.0 / totalStatusBills);

        double unpaidPercentage = totalStatusBills == 0
                ? 0 : (unpaidBills * 100.0 / totalStatusBills);

        response.setContentType("text/html;charset=UTF-8");

        var out = response.getWriter();

        out.println("<html><head><title>Admin Reports</title>");
        out.println("<style>");

        out.println("body{font-family:Arial;background:#f2f5f9;padding:30px;}");
        out.println("h2{color:#1769aa;text-align:center;}");
        out.println(".container{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:20px;}");
        out.println(".card{background:white;padding:25px;border-radius:10px;text-align:center;box-shadow:0 2px 8px #ddd;}");
        out.println(".card h3{color:#1769aa;}");
        out.println(".number{font-size:28px;font-weight:bold;color:#333;}");
        out.println(".chart{background:white;padding:25px;margin:30px auto;border-radius:10px;max-width:750px;box-shadow:0 2px 8px #ddd;}");
        out.println(".bar-bg{background:#e5e7eb;height:25px;border-radius:5px;overflow:hidden;margin:10px 0 20px;}");
        out.println(".paid-bar{background:#219653;height:25px;}");
        out.println(".unpaid-bar{background:#e05252;height:25px;}");
        out.println(".label{font-weight:bold;color:#333;}");
        out.println("</style></head><body>");

        out.println("<h2>Electricity Bill Management Reports</h2>");

        out.println("<div class='container'>");

        out.println("<div class='card'><h3>Total Customers</h3><p class='number'>" + totalCustomers + "</p></div>");

        out.println("<div class='card'><h3>Total Bills</h3><p class='number'>" + totalBills + "</p></div>");

        out.println("<div class='card'><h3>Paid Bills</h3><p class='number'>" + paidBills + "</p></div>");

        out.println("<div class='card'><h3>Unpaid Bills</h3><p class='number'>" + unpaidBills + "</p></div>");

        out.println("<div class='card'><h3>Successful Payments</h3><p class='number'>" + successfulPayments + "</p></div>");

        out.println("<div class='card'><h3>Total Revenue</h3><p class='number'>₹" + String.format("%.2f", totalRevenue) + "</p></div>");

        out.println("</div>");

        out.println("<div class='chart'>");
        out.println("<h3 style='color:#1769aa;'>Bill Payment Status Chart</h3>");

        out.println("<p class='label'>Paid Bills: " + paidBills
                + " (" + String.format("%.1f", paidPercentage) + "%)</p>");

        out.println("<div class='bar-bg'><div class='paid-bar' style='width:"
                + paidPercentage + "%;'></div></div>");

        out.println("<p class='label'>Unpaid Bills: " + unpaidBills
                + " (" + String.format("%.1f", unpaidPercentage) + "%)</p>");

        out.println("<div class='bar-bg'><div class='unpaid-bar' style='width:"
                + unpaidPercentage + "%;'></div></div>");

        out.println("</div>");

        out.println("<br><a href='admin_dashboard.jsp' style='color:#1769aa;'>Back to Dashboard</a>");

        out.println("</body></html>");
    }
}
