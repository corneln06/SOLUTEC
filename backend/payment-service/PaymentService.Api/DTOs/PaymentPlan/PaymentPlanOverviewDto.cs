namespace PaymentService.Api.DTOs.PaymentPlan;

public record PaymentPlanOverviewDto(
    long PaymentPlanId,
    long ProjectId,
    string ProjectName,
    int PaidCount,
    int TotalCount,
    int OverdueCount,
    decimal Outstanding
);