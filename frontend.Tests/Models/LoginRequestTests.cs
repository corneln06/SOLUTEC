using System.ComponentModel.DataAnnotations;
using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Login;

namespace Solutec.Frontend.Tests.Models;

public class LoginRequestTests
{
    private static List<ValidationResult> Validate(object model)
    {
        List<ValidationResult> errors = new();
        Validator.TryValidateObject(model, new ValidationContext(model), errors, validateAllProperties: true);
        return errors;
    }

    [Fact(DisplayName = "FE_LOG01 Zero: an empty login form has two errors")]
    public void EmptyLogin_HasTwoErrors()
    {
        Assert.Equal(2, Validate(new LoginRequest()).Count);
    }

    [Fact(DisplayName = "FE_LOG02 One: username and password filled in is valid")]
    public void FilledLogin_IsValid()
    {
        LoginRequest request = new() { UserName = "admin", Password = "admin123" };

        Assert.Empty(Validate(request));
    }

    [Fact(DisplayName = "FE_LOG03 Exceptions: a missing password shows the password message")]
    public void NoPassword_ShowsMessage()
    {
        LoginRequest request = new() { UserName = "admin" };

        ValidationResult error = Assert.Single(Validate(request));
        Assert.Equal("Password is required", error.ErrorMessage);
    }
}
