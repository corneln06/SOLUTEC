using System.Net;
using Solutec.Frontend.Models;
using Solutec.Frontend.Models.Employee;
using Solutec.Frontend.Services;
using Solutec.Frontend.Tests.Fakes;
using Solutec.Frontend.Services.Employee;

namespace Solutec.Frontend.Tests.Services;

public class HttpEmployeeServiceTests
{
    private static readonly EmployeeRequest Anna = new("anna", "password123", "SURVEYOR");

    [Fact(DisplayName = "FE_SRV01 Zero: an empty list from the server gives an empty list")]
    public async Task GetAll_EmptyList_ReturnsEmpty()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.OK, "[]");

        List<EmployeeDto> employees = await new HttpEmployeeService(handler.CreateClient()).GetAllAsync();

        Assert.Empty(employees);
    }

    [Fact(DisplayName = "FE_SRV02 One: one employee from the server is read correctly")]
    public async Task GetAll_OneEmployee_ReadsIt()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.OK,
            "[{\"id\":5,\"userName\":\"anna\",\"role\":\"SURVEYOR\",\"responsibleFor\":[\"PLANNING_AND_BUDGET\",\"INSTALL\"]}]");

        List<EmployeeDto> employees = await new HttpEmployeeService(handler.CreateClient()).GetAllAsync();

        EmployeeDto anna = Assert.Single(employees);
        Assert.Equal(5, anna.Id);
        Assert.Equal("SURVEYOR", anna.Role);
        Assert.Equal(2, anna.ResponsibleFor.Count);
    }

    [Fact(DisplayName = "FE_SRV03 Many: several employees from the server are all read")]
    public async Task GetAll_ManyEmployees_ReadsAll()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.OK,
            "[{\"id\":1,\"userName\":\"boss\",\"role\":\"ADMIN\",\"responsibleFor\":[]}," +
            "{\"id\":2,\"userName\":\"anna\",\"role\":\"SURVEYOR\",\"responsibleFor\":[]}," +
            "{\"id\":3,\"userName\":\"bob\",\"role\":\"WORKSHOP\",\"responsibleFor\":[]}]");

        List<EmployeeDto> employees = await new HttpEmployeeService(handler.CreateClient()).GetAllAsync();

        Assert.Equal(3, employees.Count);
    }

    [Fact(DisplayName = "FE_SRV04 Interface: adding sends POST to api/v1/employees")]
    public async Task Add_SendsPost()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.Created, "{}");

        await new HttpEmployeeService(handler.CreateClient()).AddAsync(Anna);

        Assert.Equal(HttpMethod.Post, handler.LastRequest!.Method);
        Assert.Equal("/api/v1/employees", handler.LastRequest.RequestUri!.AbsolutePath);
    }

    [Fact(DisplayName = "FE_SRV05 Interface: editing sends PUT to api/v1/employees/{id}")]
    public async Task Update_SendsPutWithId()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.OK, "{}");

        await new HttpEmployeeService(handler.CreateClient()).UpdateAsync(5, Anna);

        Assert.Equal(HttpMethod.Put, handler.LastRequest!.Method);
        Assert.Equal("/api/v1/employees/5", handler.LastRequest.RequestUri!.AbsolutePath);
    }

    [Fact(DisplayName = "FE_SRV06 Interface: deleting sends DELETE to api/v1/employees/{id}")]
    public async Task Delete_SendsDeleteWithId()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.NoContent);

        await new HttpEmployeeService(handler.CreateClient()).DeleteAsync(5);

        Assert.Equal(HttpMethod.Delete, handler.LastRequest!.Method);
        Assert.Equal("/api/v1/employees/5", handler.LastRequest.RequestUri!.AbsolutePath);
    }

    [Fact(DisplayName = "FE_SRV07 Exceptions: the backend's error text is shown to the user")]
    public async Task Add_Conflict_ShowsBackendMessage()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.Conflict,
            "{\"status\":409,\"message\":\"This username is already taken\"}");

        ApiException error = await Assert.ThrowsAsync<ApiException>(
            () => new HttpEmployeeService(handler.CreateClient()).AddAsync(Anna));

        Assert.Equal("This username is already taken", error.Message);
    }

    [Fact(DisplayName = "FE_SRV08 Exceptions: the 'detail' field is used when there is no 'message'")]
    public async Task Add_ProblemDetails_ShowsDetail()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.BadRequest,
            "{\"status\":400,\"detail\":\"Password must be at least 8 characters\"}");

        ApiException error = await Assert.ThrowsAsync<ApiException>(
            () => new HttpEmployeeService(handler.CreateClient()).AddAsync(Anna));

        Assert.Equal("Password must be at least 8 characters", error.Message);
    }

    [Fact(DisplayName = "FE_SRV09 Exceptions: an error without text gives a general message")]
    public async Task Delete_ErrorWithoutBody_ShowsGeneralMessage()
    {
        FakeHttpHandler handler = FakeHttpHandler.Returns(HttpStatusCode.InternalServerError, "not json");

        ApiException error = await Assert.ThrowsAsync<ApiException>(
            () => new HttpEmployeeService(handler.CreateClient()).DeleteAsync(5));

        Assert.Equal("Something went wrong. Try again later.", error.Message);
    }

    [Fact(DisplayName = "FE_SRV10 Exceptions: when the server is down the user gets a friendly message")]
    public async Task GetAll_ServerDown_ShowsFriendlyMessage()
    {
        FakeHttpHandler handler = FakeHttpHandler.ServerDown();

        ApiException error = await Assert.ThrowsAsync<ApiException>(
            () => new HttpEmployeeService(handler.CreateClient()).GetAllAsync());

        Assert.Equal("Can't reach the server. Try again in a moment.", error.Message);
    }
}
