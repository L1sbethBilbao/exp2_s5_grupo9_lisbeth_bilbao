package com.duoc.backend.invoice;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/invoice")
@Validated
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoicePdfService invoicePdfService;
    private final InvoiceMailService invoiceMailService;

    public InvoiceController(
            InvoiceService invoiceService,
            InvoicePdfService invoicePdfService,
            InvoiceMailService invoiceMailService) {
        this.invoiceService = invoiceService;
        this.invoicePdfService = invoicePdfService;
        this.invoiceMailService = invoiceMailService;
    }

    @GetMapping
    public List<Invoice> getAllInvoices() {
        return StreamSupport.stream(invoiceService.getAllInvoices().spliterator(), false).toList();
    }

    @GetMapping("/{id}")
    public Invoice getInvoiceById(@PathVariable Long id) {
        return invoiceService.getInvoiceById(id);
    }

    @PostMapping
    public Invoice saveInvoice(@RequestBody Invoice invoice) {
        return invoiceService.saveInvoice(invoice);
    }

    @DeleteMapping("/{id}")
    public void deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
    }

    /**
     * [Privada] Descarga la factura en PDF (requiere JWT).
     */
    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> generateInvoicePdf(@PathVariable Long id) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        if (invoice == null) {
            return ResponseEntity.notFound().build();
        }
        try {
            byte[] pdf = invoicePdfService.buildPdf(invoice);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "invoice_" + id + ".pdf");
            return ResponseEntity.ok().headers(headers).body(pdf);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * [Privada] Envía la factura por correo al destinatario indicado (requiere JWT).
     */
    @PostMapping("/{id}/email")
    public ResponseEntity<Map<String, String>> sendInvoiceByEmail(
            @PathVariable Long id,
            @Valid @RequestBody InvoiceEmailRequest request) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        if (invoice == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Factura no encontrada");
        }
        try {
            byte[] pdf = invoicePdfService.buildPdf(invoice);
            invoiceMailService.sendInvoicePdf(invoice, pdf, request.getRecipientEmail());
            return ResponseEntity.ok(Map.of(
                    "message", "Factura enviada correctamente",
                    "recipient", request.getRecipientEmail()));
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo enviar el correo. Revise la configuración SMTP o intente más tarde.");
        }
    }
}
