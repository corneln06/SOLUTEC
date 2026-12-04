namespace Solutec.Frontend.Models;

// what the backend sends back on successful login (password is never included)
public record LoginResponse(long Id, string UserName, string Role, List<string> ResponsibleFor);