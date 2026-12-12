namespace PaymentService.Api.DTOs.PaymentPlan;

public record PaymentPlanOverviewDto(
    long PaymentPlanId,
    long ProjectId,
    string ProjectName,
    int PaidCount,
    int TotalCount,
    int OverdueCount,
    decimal BudgetWithoutTax,
    decimal TaxRate,
    decimal Budget,
    decimal Paid,
    decimal Outstanding
);