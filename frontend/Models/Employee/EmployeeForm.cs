using System.ComponentModel.DataAnnotations;

namespace Solutec.Frontend.Models.Employee;

public class EmployeeForm
{
    [Required(ErrorMessage = "Username is required")]
    [StringLength(50, MinimumLength = 3, ErrorMessage = "Username must be 3-50 characters")]
    public string UserName { get; set; } = "";

    public string Password { get; set; } = "";

    [Required(ErrorMessage = "Please select a role")]
    public string Role { get; set; } = "";
}