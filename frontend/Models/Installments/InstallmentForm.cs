using System.ComponentModel.DataAnnotations;

namespace Solutec.Frontend.Models.Installments;

public class InstallmentForm
{
    [Required(ErrorMessage = "Choose a payment method.")]
    public string Method { get; set; } = "Bank transfer";

    [Required(ErrorMessage = "Enter an amount.")]
    [Range(0.01, 100_000_000, ErrorMessage = "Amount must be greater than 0.")]
    public decimal? Amount { get; set; }

    [Range(0, 100_000_000, ErrorMessage = "Interest cannot be negative.")]
    public decimal? InterestAmount { get; set; }

    [Required(ErrorMessage = "Choose a due date.")]
    public DateOnly? DueDate { get; set; }

    public bool IsPaid { get; set; }

    public DateOnly? PaidDate { get; set; }
}