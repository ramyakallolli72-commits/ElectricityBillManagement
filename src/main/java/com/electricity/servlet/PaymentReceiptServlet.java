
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
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

@WebServlet("/downloadReceipt")
public class PaymentReceiptServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        try {
            int customerId = (Integer) session.getAttribute("customerId");
            int paymentId = Integer.parseInt(request.getParameter("paymentId"));

            if (paymentId <= 0) {
                response.sendError(400, "Invalid Payment ID");
                return;
            }

            String sql = "SELECT p.payment_id, p.amount, p.payment_date, "
                    + "p.payment_method, p.status, b.bill_id, "
                    + "b.billing_month, c.full_name, c.email "
                    + "FROM payments p "
                    + "JOIN electricity_bills b ON p.bill_id=b.bill_id "
                    + "JOIN customers c ON p.customer_id=c.customer_id "
                    + "WHERE p.payment_id=? AND p.customer_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, paymentId);
                ps.setInt(2, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        response.sendError(404, "Payment receipt not found");
                        return;
                    }

                    String name = rs.getString("full_name");
                    String email = rs.getString("email");
                    String method = rs.getString("payment_method");
                    String status = rs.getString("status");
                    String month = rs.getString("billing_month");
                    String paymentDate = rs.getTimestamp("payment_date").toString();

                    int billId = rs.getInt("bill_id");
                    double amount = rs.getDouble("amount");

                    response.setContentType("application/pdf");
                    response.setHeader("Content-Disposition",
                            "attachment; filename=Payment_Receipt_" + paymentId + ".pdf");

                    try (PDDocument document = new PDDocument()) {

                        PDPage page = new PDPage(PDRectangle.A4);
                        document.addPage(page);

                        try (PDPageContentStream stream =
                                     new PDPageContentStream(document, page)) {

                            PDType1Font boldFont = new PDType1Font(
                                    Standard14Fonts.FontName.HELVETICA_BOLD);

                            PDType1Font normalFont = new PDType1Font(
                                    Standard14Fonts.FontName.HELVETICA);

                            stream.beginText();
                            stream.setFont(boldFont, 22);
                            stream.newLineAtOffset(170, 760);
                            stream.showText("PAYMENT RECEIPT");
                            stream.endText();

                            stream.beginText();
                            stream.setFont(normalFont, 12);
                            stream.newLineAtOffset(70, 710);

                            stream.showText("Electricity Bill Management System");
                            stream.newLineAtOffset(0, -45);

                            stream.showText("----------------------------------------------");
                            stream.newLineAtOffset(0, -35);

                            stream.showText("Payment ID: " + paymentId);
                            stream.newLineAtOffset(0, -25);

                            stream.showText("Customer Name: " + name);
                            stream.newLineAtOffset(0, -25);

                            stream.showText("Email: " + email);
                            stream.newLineAtOffset(0, -25);

                            stream.showText("Bill ID: " + billId);
                            stream.newLineAtOffset(0, -25);

                            stream.showText("Billing Month: " + month);
                            stream.newLineAtOffset(0, -25);

                            stream.showText("Amount Paid: INR " + amount);
                            stream.newLineAtOffset(0, -25);

                            stream.showText("Payment Date: " + paymentDate);
                            stream.newLineAtOffset(0, -25);

                            stream.showText("Payment Method: " + method);
                            stream.newLineAtOffset(0, -25);

                            stream.showText("Payment Status: " + status);
                            stream.newLineAtOffset(0, -45);

                            stream.showText("----------------------------------------------");
                            stream.newLineAtOffset(0, -35);

                            stream.showText("Thank you for your payment!");
                            stream.endText();
                        }

                        document.save(response.getOutputStream());
                    }
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid Payment ID");
        } catch (Exception e) {
            e.printStackTrace();

            if (!response.isCommitted()) {
                response.sendError(500, "Unable to generate payment receipt");
            }
        }
    }
}
