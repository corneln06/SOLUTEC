namespace Solutec.Frontend.Models.Installments;

public record CreateInstallmentRequest(
    long PaymentPlanId,
    string Method,
    decimal Amount,
    decimal InterestAmount,
    DateOnly DueDate);

public record UpdateInstallmentRequest(
    string Method,
    decimal Amount,
    decimal InterestAmount,
    DateOnly DueDate,
    bool IsPaid,
    DateOnly? PaidDate);