namespace PaymentService.Api.DTOs.PaymentPlan;

public record PaymentPlanDto(
    long Id,
    long ProjectId,
    decimal BudgetWithoutTax,
    decimal TaxRate,
    decimal Budget
);