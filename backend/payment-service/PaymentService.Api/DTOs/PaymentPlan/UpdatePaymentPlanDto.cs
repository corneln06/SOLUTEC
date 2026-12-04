using System.ComponentModel.DataAnnotations;

namespace PaymentService.Api.DTOs.PaymentPlan;

public record UpdatePaymentPlanDto(
    [Range(0, double.MaxValue)] decimal BudgetWithoutTax,
    [Range(0, 1)] decimal? TaxRate
);