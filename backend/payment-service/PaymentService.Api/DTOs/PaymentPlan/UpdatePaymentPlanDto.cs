namespace PaymentService.Api.DTOs.PaymentPlan;

public record UpdatePaymentPlanDto(
    decimal BudgetWithoutTax,
    decimal TaxRate
);