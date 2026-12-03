namespace Solutec.Frontend.Models.PaymentPlan;

public record PaymentPlanOverviewDto(
    long PaymentPlanId,
    long ProjectId,
    string ProjectName,
    string ClientName,
    int PaidCount,
    int TotalCount,
    int OverdueCount,
    decimal Outstanding);