using System.ComponentModel.DataAnnotations;

namespace Solutec.Frontend.Models.Provider;

public class ProviderForm
{
    [Required(ErrorMessage = "Provider name is required.")]
    [StringLength(100, ErrorMessage = "Provider name can be at most 100 characters.")]
    public string ProviderName { get; set; } = "";
}