namespace PaymentService.Api.Model;

public class Installment
{
    public long Id { get; set; }
    public long PaymentPlanId { get; set; }
    public PaymentPlan? PaymentPlan { get; set; }
    public string Method { get; set; } = string.Empty;
    public decimal Amount { get; set; }
    public decimal InterestAmount { get; set; }
    public DateOnly DueDate { get; set; }
    public bool IsPaid { get; set; }
    public DateOnly? PaidDate { get; set; }
}