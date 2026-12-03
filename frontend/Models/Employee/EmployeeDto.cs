namespace Solutec.Frontend.Models.Employee;

public record EmployeeDto(long Id, string UserName, string Role, List<string> ResponsibleFor);

public record EmployeeRequest(string UserName, string? Password, string Role);