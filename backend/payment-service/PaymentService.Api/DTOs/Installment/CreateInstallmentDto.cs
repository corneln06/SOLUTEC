namespace PaymentService.Api.DTOs.Installment;

public record CreateInstallmentDto(long InstallmentId, string Method, int Amount , DateOnly DueDate, DateOnly PaidDate);
