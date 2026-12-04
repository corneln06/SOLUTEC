using System.ComponentModel.DataAnnotations;

namespace PaymentService.Api.DTOs.PaymentPlan;

public record CreatePaymentPlanDto(
    [Range(1, long.MaxValue)]long ProjectId,
    [Range(0, double.MaxValue)] decimal BudgetWithoutTax,
    [Range(0, 1)] decimal? TaxRate
);