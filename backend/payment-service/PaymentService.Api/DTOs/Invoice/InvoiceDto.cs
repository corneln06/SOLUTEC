namespace PaymentService.Api.DTOs.Invoice;

public record InvoiceDto(
    long Id,
    DateOnly Date,
    long InstallmentId
);