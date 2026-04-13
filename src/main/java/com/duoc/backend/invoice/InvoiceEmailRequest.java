package com.duoc.backend.invoice;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class InvoiceEmailRequest {

    @NotBlank(message = "El correo del destinatario es obligatorio")
    @Email(message = "Debe ser un correo electrónico válido")
    private String recipientEmail;

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }
}
