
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

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

@WebServlet("/adminDownloadBill")
public class AdminDownloadBillServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("adminId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String billId = request.getParameter("billId");

        if (billId == null || !billId.matches("\\d+")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid Bill ID");
            return;
        }

        String sql = "SELECT b.bill_id, b.customer_id, c.full_name, "
                + "c.address, c.mobile, b.billing_month, "
                + "b.units_consumed, b.amount, b.due_date, b.status "
                + "FROM electricity_bills b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "WHERE b.bill_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(billId));

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "Bill not found");
                    return;
                }

                int id = rs.getInt("bill_id");
                int customerId = rs.getInt("customer_id");
                String name = rs.getString("full_name");
                String address = rs.getString("address");
                String mobile = rs.getString("mobile");
                String month = rs.getString("billing_month");
                int units = rs.getInt("units_consumed");
                String amount = rs.getBigDecimal("amount").toString();
                String dueDate = rs.getDate("due_date").toString();
                String status = rs.getString("status");

                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition",
                        "attachment; filename=Electricity_Bill_" + id + ".pdf");

                try (PDDocument document = new PDDocument()) {

                    PDPage page = new PDPage();
                    document.addPage(page);

                    try (PDPageContentStream content =
                                 new PDPageContentStream(document, page)) {

                        content.beginText();
                        content.setFont(
                                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),
                                20);
                        content.newLineAtOffset(180, 750);
                        content.showText("ELECTRICITY BILL");
                        content.endText();

                        String[] lines = {
                            "Bill ID: " + id,
                            "Customer ID: " + customerId,
                            "Customer Name: " + name,
                            "Address: " + address,
                            "Mobile: " + mobile,
                            "Billing Month: " + month,
                            "Units Consumed: " + units,
                            "Amount: Rs. " + amount,
                            "Due Date: " + dueDate,
                            "Payment Status: " + status
                        };

                        float y = 690;

                        for (String line : lines) {
                            content.beginText();
                            content.setFont(
                                    new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                                    12);
                            content.newLineAtOffset(70, y);
                            content.showText(line.replaceAll("[^\\x20-\\x7E]", "?"));
                            content.endText();
                            y -= 35;
                        }
                    }

                    document.save(response.getOutputStream());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();

            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to generate bill PDF");
            }
        }
    }
}
