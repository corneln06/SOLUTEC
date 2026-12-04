using System.ComponentModel.DataAnnotations;

namespace Solutec.Frontend.Models.Project;

public class ProjectForm
{
    [Required(ErrorMessage = "Project name is required")]
    [StringLength(100, ErrorMessage = "Project name can be at most 100 characters")]
    public string Name { get; set; } = "";

    [Required(ErrorMessage = "Phone number is required")]
    [Phone(ErrorMessage = "Enter a valid phone number")]
    public string Phone { get; set; } = "";

    public string? Email { get; set; }

    [Required(ErrorMessage = "Please select a zone")]
    public string Location { get; set; } = "";

    public DateOnly? ProjectStart { get; set; } = DateOnly.FromDateTime(DateTime.Today);

    [Required(ErrorMessage = "Deadline is required")]
    public DateOnly? ProjectDeadline { get; set; }
}