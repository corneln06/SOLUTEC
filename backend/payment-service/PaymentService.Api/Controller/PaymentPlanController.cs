using Grpc.Core;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using PaymentService.Api.DTOs.PaymentPlan;
using PaymentService.Api.Model;
using PaymentService.Api.RepositoryContracts;
using PaymentService.Api.Service.Grpc;

namespace PaymentService.Api.Controller;

[ApiController]
[Route("/payment-plans")]
public class PaymentPlanController : ControllerBase
{
    private readonly IPaymentPlanRepository paymentPlanRepository;
    private readonly ICoreProjectClient coreProjectClient;
    

    public PaymentPlanController(IPaymentPlanRepository paymentPlanRepository,  ICoreProjectClient coreProjectClient)
    {
        this.paymentPlanRepository = paymentPlanRepository;
        this.coreProjectClient = coreProjectClient;
    }

    [HttpPost]
    public async Task<ActionResult<PaymentPlanDto>> CreatePaymentPlanAsync(
        [FromBody] CreatePaymentPlanDto request)
    {
        bool planExists = await paymentPlanRepository.GetAllPaymentPlans()
            .AnyAsync(p => p.ProjectId == request.ProjectId);
        if (planExists)
            return Conflict($"Project {request.ProjectId} already has a payment plan.");
        try
        {
            if (await coreProjectClient.GetProjectAsync(request.ProjectId) is null)
                return BadRequest($"Project {request.ProjectId} does not exist.");
        }
        catch (RpcException)
        {
            return StatusCode(503, "Core service is unavailable.");
        }
        try
        {
            PaymentPlan paymentPlan = new()
            {
                ProjectId = request.ProjectId,
                BudgetWithoutTax = request.BudgetWithoutTax
            };

            if (request.TaxRate is not null)
                paymentPlan.TaxRate = request.TaxRate.Value;

            PaymentPlan created = await paymentPlanRepository.AddPaymentPlanAsync(paymentPlan);
            return Created($"/payment-plans/{created.Id}", ToDto(created));
        }
        catch (RpcException e)
        {
            return StatusCode(503, $"Core service is unavailable ({e.StatusCode}: {e.Status.Detail}).");
        }
    }

    [HttpGet("{id:long}")]
    public async Task<ActionResult<PaymentPlanDto>> GetPaymentPlanAsync([FromRoute] long id)
    {
        try
        {
            PaymentPlan paymentPlan = await paymentPlanRepository.GetPaymentPlanAsync(id);
            return Ok(ToDto(paymentPlan));
        }
        catch (InvalidOperationException e)
        {
            return NotFound(e.Message);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpGet]
    public ActionResult<IEnumerable<PaymentPlanDto>> GetPaymentPlans(
        [FromQuery] long? projectId)
    {
        try
        {
            IQueryable<PaymentPlan> query = paymentPlanRepository.GetAllPaymentPlans();

            if (projectId is not null)
                query = query.Where(p => p.ProjectId == projectId);

            List<PaymentPlanDto> result = query.AsEnumerable().Select(ToDto).ToList();
            return Ok(result);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpPut("{id:long}")]
    public async Task<ActionResult> UpdatePaymentPlanAsync(
        [FromRoute] long id,
        [FromBody] UpdatePaymentPlanDto request)
    {
        try
        {
            PaymentPlan existing = await paymentPlanRepository.GetPaymentPlanAsync(id);

            existing.BudgetWithoutTax = request.BudgetWithoutTax;
            if (request.TaxRate is not null)
                existing.TaxRate = request.TaxRate.Value;

            await paymentPlanRepository.UpdatePaymentPlanAsync(existing);
            return NoContent();
        }
        catch (InvalidOperationException e)
        {
            return NotFound(e.Message);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpDelete("{id:long}")]
    public async Task<ActionResult> DeletePaymentPlanAsync([FromRoute] long id)
    {
        try
        {
            await paymentPlanRepository.DeletePaymentPlanAsync(id);
            return NoContent();
        }
        catch (InvalidOperationException e)
        {
            return NotFound(e.Message);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }
    [HttpGet("overview")]
    public async Task<ActionResult<IEnumerable<PaymentPlanOverviewDto>>> GetOverviewAsync()
    {
        try
        {
            var today = DateOnly.FromDateTime(DateTime.UtcNow);

            var plans = await paymentPlanRepository.GetAllPaymentPlans()
                .Select(p => new
                {
                    p.Id,
                    p.ProjectId,
                    PaidCount = p.Installments.Count(i => i.IsPaid),
                    TotalCount = p.Installments.Count,
                    OverdueCount = p.Installments.Count(i => !i.IsPaid && i.DueDate < today),
                    BudgetWithoutTax = p.BudgetWithoutTax,
                    TaxRate = p.TaxRate,
                    Budget = p.BudgetWithoutTax * (1 + p.TaxRate),
                    Paid = p.Installments.Where(i => i.IsPaid).Sum(i => (decimal?) i.Amount) ?? 0
                })
                .ToListAsync();

            Dictionary<long, PaymentService.Api.Grpc.ProjectSummary> projectsById = new();
            try
            {
                var projects = await coreProjectClient.GetProjectsAsync(plans.Select(p => p.ProjectId).Distinct());
                projectsById = projects.ToDictionary(p => p.Id);
            }
            catch (RpcException)
            {
            }

            var result = plans.Select(p =>
            {
                
                projectsById.TryGetValue(p.ProjectId, out var project);
                return new PaymentPlanOverviewDto(
                    p.Id,
                    p.ProjectId,
                    project?.Name ?? $"Project {p.ProjectId}",
                    p.PaidCount,
                    p.TotalCount,
                    p.OverdueCount,
                    p.BudgetWithoutTax,
                    p.TaxRate,
                    p.Budget,
                    p.Paid,
                    Math.Max(0,p.Budget - p.Paid));
            }).ToList();

            return Ok(result);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpGet("project/{projectId:long}/budget")]
    public async Task<ActionResult<decimal>> GetBudgetByProjectIdAsync([FromRoute] long projectId)
    {
        try
        {
            decimal budget = await paymentPlanRepository.GetBudgetByProjectIdAsync(projectId);
            return Ok(budget);
        }
        catch (InvalidOperationException e)
        {
            return NotFound(e.Message);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    private static PaymentPlanDto ToDto(PaymentPlan paymentPlan)
    {
        return new PaymentPlanDto(
            Id: paymentPlan.Id,
            ProjectId: paymentPlan.ProjectId,
            BudgetWithoutTax: paymentPlan.BudgetWithoutTax,
            TaxRate: paymentPlan.TaxRate,
            Budget: paymentPlan.Budget
        );
    }
}