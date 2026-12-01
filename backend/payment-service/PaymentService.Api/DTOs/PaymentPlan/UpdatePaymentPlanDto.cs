using System.ComponentModel.DataAnnotations;

namespace PaymentService.Api.DTOs.PaymentPlan;

public record UpdatePaymentPlanDto(
    [property: Range(0, double.MaxValue)] decimal BudgetWithoutTax,
    [property: Range(0, 1)] decimal? TaxRate
);