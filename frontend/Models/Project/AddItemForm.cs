using System.ComponentModel.DataAnnotations;

namespace Solutec.Frontend.Models.Project;

public class AddItemForm
{
    [Required(ErrorMessage = "Please select a product type.")]
    public long? ItemId { get; set; }

    [Range(1, 10000, ErrorMessage = "Quantity must be at least 1.")]
    public int Quantity { get; set; } = 1;
}