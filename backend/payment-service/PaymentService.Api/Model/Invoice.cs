namespace PaymentService.Api.Model;

public class Invoice
{
    public long Id { get; set; }
    public DateOnly Date { get; set; }
    public Installment? Installment { get; set; }
    public long InstallmentId { get; set; }
}