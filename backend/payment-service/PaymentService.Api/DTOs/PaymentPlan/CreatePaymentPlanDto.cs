namespace PaymentService.Api.DTOs.PaymentPlan;

public record CreatePaymentPlanDto(
    long ProjectId,
    decimal BudgetWithoutTax,
    decimal? TaxRate
);