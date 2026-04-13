package com.duoc.backend.invoice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class InvoiceMailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public InvoiceMailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendInvoicePdf(Invoice invoice, byte[] pdfBytes, String recipientEmail) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromAddress);
        helper.setTo(recipientEmail);
        helper.setSubject("Factura veterinaria Mi Mascota #" + invoice.getId());
        helper.setText(
                "Estimado/a cliente,\n\n"
                        + "Adjuntamos la factura en formato PDF correspondiente al paciente: "
                        + invoice.getPatientName()
                        + ".\n\n"
                        + "Saludos cordiales,\nVeterinaria Mi Mascota",
                false);

        String filename = "factura_" + invoice.getId() + ".pdf";
        helper.addAttachment(filename, new ByteArrayResource(pdfBytes), "application/pdf");

        mailSender.send(message);
    }
}
