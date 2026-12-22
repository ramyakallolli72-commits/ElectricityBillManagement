
package com.electricity.servlet;

import com.electricity.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

@WebServlet("/downloadBill")
public class DownloadBillServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getSession(false) == null ||
            request.getSession(false).getAttribute("customerId") == null) {

            response.sendRedirect("login.jsp");
            return;
        }

        int customerId = (Integer) request.getSession(false)
                                          .getAttribute("customerId");

        try {
            int billId = Integer.parseInt(request.getParameter("billId"));

            String sql = "SELECT b.bill_id, b.billing_month, "
                       + "b.units_consumed, b.amount, b.due_date, b.status, "
                       + "c.full_name, c.address, c.mobile "
                       + "FROM electricity_bills b "
                       + "JOIN customers c ON b.customer_id = c.customer_id "
                       + "WHERE b.bill_id = ? AND b.customer_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, billId);
                ps.setInt(2, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Bill not found."
                        );
                        return;
                    }

                    String name = rs.getString("full_name");
                    String address = rs.getString("address");
                    String mobile = rs.getString("mobile");
                    String month = rs.getString("billing_month");
                    int units = rs.getInt("units_consumed");
                    double amount = rs.getDouble("amount");
                    String dueDate = rs.getString("due_date");
                    String status = rs.getString("status");

                    response.setContentType("application/pdf");
                    response.setHeader(
                        "Content-Disposition",
                        "attachment; filename=Electricity_Bill_"
                        + billId + ".pdf"
                    );

                    try (PDDocument document = new PDDocument()) {

                        PDPage page = new PDPage();
                        document.addPage(page);

                        PDType1Font bold = new PDType1Font(
                            Standard14Fonts.FontName.HELVETICA_BOLD
                        );

                        PDType1Font normal = new PDType1Font(
                            Standard14Fonts.FontName.HELVETICA
                        );

                        try (PDPageContentStream content =
                             new PDPageContentStream(document, page)) {

                            content.beginText();
                            content.setFont(bold, 20);
                            content.newLineAtOffset(150, 740);
                            content.showText("ELECTRICITY BILL");
                            content.endText();

                            content.beginText();
                            content.setFont(normal, 12);
                            content.newLineAtOffset(60, 680);

                            content.showText(
                                "Electricity Bill Management System"
                            );

                            content.newLineAtOffset(0, -45);
                            content.setFont(bold, 14);
                            content.showText("Customer Information");

                            content.setFont(normal, 12);
                            content.newLineAtOffset(0, -25);
                            content.showText("Customer ID: " + customerId);

                            content.newLineAtOffset(0, -22);
                            content.showText("Name: " + safe(name));

                            content.newLineAtOffset(0, -22);
                            content.showText("Mobile: " + safe(mobile));

                            content.newLineAtOffset(0, -22);
                            content.showText("Address: " + safe(address));

                            content.newLineAtOffset(0, -45);
                            content.setFont(bold, 14);
                            content.showText("Bill Information");

                            content.setFont(normal, 12);

                            content.newLineAtOffset(0, -25);
                            content.showText("Bill ID: " + billId);

                            content.newLineAtOffset(0, -22);
                            content.showText("Billing Month: " + safe(month));

                            content.newLineAtOffset(0, -22);
                            content.showText("Units Consumed: " + units);

                            content.newLineAtOffset(0, -22);
                            content.showText(
                                String.format("Total Amount: Rs. %.2f", amount)
                            );

                            content.newLineAtOffset(0, -22);
                            content.showText("Due Date: " + dueDate);

                            content.newLineAtOffset(0, -22);
                            content.showText("Payment Status: " + safe(status));

                            content.newLineAtOffset(0, -60);
                            content.setFont(bold, 12);
                            content.showText("Thank you for using our service!");

                            content.endText();
                        }

                        document.save(response.getOutputStream());
                    }
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid Bill ID."
            );

        } catch (Exception e) {
            e.printStackTrace();

            if (!response.isCommitted()) {
                response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to generate PDF bill."
                );
            }
        }
    }

    private String safe(String value) {
        if (value == null) return "";
        return value.replaceAll("[^\\x20-\\x7E]", "?");
    }
}
