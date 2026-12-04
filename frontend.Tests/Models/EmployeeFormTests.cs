using System.ComponentModel.DataAnnotations;
using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Employee;

namespace Solutec.Frontend.Tests.Models;

public class EmployeeFormTests
{
    private static List<ValidationResult> Validate(object model)
    {
        List<ValidationResult> errors = new();
        Validator.TryValidateObject(model, new ValidationContext(model), errors, validateAllProperties: true);
        return errors;
    }

    [Fact(DisplayName = "FE_EMP01 Zero: an empty form is not valid")]
    public void EmptyForm_IsInvalid()
    {
        List<ValidationResult> errors = Validate(new EmployeeForm());

        Assert.Contains(errors, e => e.MemberNames.Contains(nameof(EmployeeForm.UserName)));
        Assert.Contains(errors, e => e.MemberNames.Contains(nameof(EmployeeForm.Role)));
    }

    [Fact(DisplayName = "FE_EMP02 One: a filled-in form is valid")]
    public void FilledForm_IsValid()
    {
        EmployeeForm form = new() { UserName = "anna", Password = "password123", Role = "SURVEYOR" };

        Assert.Empty(Validate(form));
    }

    [Theory(DisplayName = "FE_EMP03 Boundary: usernames of 3 and 50 characters are valid")]
    [InlineData(3)]
    [InlineData(50)]
    public void UserName_OnTheEdges_IsValid(int length)
    {
        EmployeeForm form = new() { UserName = new string('a', length), Role = "SURVEYOR" };

        Assert.Empty(Validate(form));
    }

    [Theory(DisplayName = "FE_EMP04 Boundary: usernames of 2 and 51 characters are not valid")]
    [InlineData(2)]
    [InlineData(51)]
    public void UserName_JustOutside_IsInvalid(int length)
    {
        EmployeeForm form = new() { UserName = new string('a', length), Role = "SURVEYOR" };

        ValidationResult error = Assert.Single(Validate(form));
        Assert.Equal("Username must be 3-50 characters", error.ErrorMessage);
    }

    [Fact(DisplayName = "FE_EMP05 Exceptions: a form without a role shows the role message")]
    public void NoRole_ShowsMessage()
    {
        EmployeeForm form = new() { UserName = "anna" };

        ValidationResult error = Assert.Single(Validate(form));
        Assert.Equal("Please select a role", error.ErrorMessage);
    }
}
