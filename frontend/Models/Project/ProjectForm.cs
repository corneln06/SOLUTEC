using System.ComponentModel.DataAnnotations;

namespace Solutec.Frontend.Models.Project;

public class ProjectForm
{
    [Required(ErrorMessage = "Client name is required.")]
    [StringLength(100, ErrorMessage = "Client name can be at most 100 characters.")]
    public string Name { get; set; } = "";

    [Required(ErrorMessage = "Client phone number is required.")]
    [Phone(ErrorMessage = "Please enter a valid phone number.")]
    public string Phone { get; set; } = "";

    public string? Email { get; set; }

    [Required(ErrorMessage = "Site address is required.")]
    public string Address { get; set; } = "";

    [Required(ErrorMessage = "Please select a location.")]
    public string Location { get; set; } = "";

    [Required(ErrorMessage = "Start date is required.")]
    public DateOnly? ProjectStart { get; set; } = DateOnly.FromDateTime(DateTime.Today);

    [Required(ErrorMessage = "Deadline is required.")]
    public DateOnly? ProjectDeadline { get; set; }
}