namespace Solutec.Frontend.Models.Installments;

public record InstallmentDto(
    long Id,
    long PaymentPlanId,
    string Method,
    bool IsPaid,
    decimal Amount,
    decimal InterestAmount,
    DateOnly DueDate,
    DateOnly? PaidDate);