using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Login;

namespace Solutec.Frontend.Services;

public interface IAuthService
{
    Task<LoginResponse> LoginAsync(LoginRequest request);
}