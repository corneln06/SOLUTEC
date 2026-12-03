using System.ComponentModel.DataAnnotations;

namespace Solutec.Frontend.Models.Location;

public class LocationForm
{
    [Required(ErrorMessage = "Location name is required.")]
    [StringLength(100, ErrorMessage = "Location name can be at most 100 characters.")]
    public string LocationName { get; set; } = "";

    [StringLength(200, ErrorMessage = "Areas covered can be at most 200 characters.")]
    public string? AreaCovered { get; set; }
}