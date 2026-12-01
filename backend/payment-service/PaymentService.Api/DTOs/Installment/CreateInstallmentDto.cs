using System.ComponentModel.DataAnnotations;

namespace PaymentService.Api.DTOs.Installment;

public record CreateInstallmentDto(
    long PaymentPlanId,
    [Required] string Method,
    [Range(0.01, double.MaxValue)] decimal Amount,
    [Range(0, double.MaxValue)] decimal InterestAmount,
    DateOnly DueDate
);