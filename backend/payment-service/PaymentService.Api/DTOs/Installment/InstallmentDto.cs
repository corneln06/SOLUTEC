namespace PaymentService.Api.DTOs.Installment;

public record InstallmentDto(
    long Id,
    long PaymentPlanId,
    string Method,
    bool IsPaid,
    decimal Amount,
    decimal InterestAmount,
    DateOnly DueDate,
    DateOnly? PaidDate
);