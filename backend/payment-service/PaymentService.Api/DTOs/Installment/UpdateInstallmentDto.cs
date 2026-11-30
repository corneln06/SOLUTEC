namespace PaymentService.Api.DTOs.Installment;

public record UpdateInstallmentDto(string Method, Boolean IsPaid, decimal Amount, decimal InterestAmount, DateOnly DueDate, DateOnly? PaidDate);