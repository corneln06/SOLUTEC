namespace Solutec.Frontend.Models;

public record EmployeeDto(long Id, string UserName, string Role, List<string> ResponsibleFor);

public record EmployeeRequest(string UserName, string? Password, string Role);