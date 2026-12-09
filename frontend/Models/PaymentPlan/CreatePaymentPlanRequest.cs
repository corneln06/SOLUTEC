namespace Solutec.Frontend.Models.PaymentPlan;

public record CreatePaymentPlanRequest(long ProjectId, decimal BudgetWithoutTax, decimal? TaxRate);