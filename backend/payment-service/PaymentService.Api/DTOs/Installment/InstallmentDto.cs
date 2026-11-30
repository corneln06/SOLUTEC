namespace PaymentService.Api.DTOs.Installment;

public record InstallmentDto(long Id, long PaymentId, string Method, Boolean IsPaid, decimal Amount, decimal InterestAmount, DateOnly DueDate, DateOnly PaidDate);