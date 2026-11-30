namespace PaymentService.Api.DTOs.Invoice;

public record CreateInvoiceDto(
    long InstallmentId,
    DateOnly? Date
);