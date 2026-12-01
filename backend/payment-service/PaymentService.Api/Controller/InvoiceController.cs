using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Npgsql;
using PaymentService.Api.DTOs.Invoice;
using PaymentService.Api.Model;
using PaymentService.Api.RepositoryContracts;

namespace PaymentService.Api.Controller;

[ApiController]
[Route("/invoices")]
public class InvoiceController : ControllerBase
{
    private readonly IInvoiceRepository invoiceRepository;

    public InvoiceController(IInvoiceRepository invoiceRepository)
    {
        this.invoiceRepository = invoiceRepository;
    }

    [HttpPost]
    public async Task<ActionResult<InvoiceDto>> CreateInvoiceAsync(
        [FromBody] CreateInvoiceDto request)
    {
        try
        {
            Invoice invoice = new()
            {
                InstallmentId = request.InstallmentId,
                Date = request.Date ?? DateOnly.FromDateTime(DateTime.UtcNow)
            };

            Invoice created = await invoiceRepository.AddInvoiceAsync(invoice);
            return Created($"/invoices/{created.Id}", ToDto(created));
        }
        catch (DbUpdateException e) when (e.InnerException is PostgresException { SqlState: "23503" })
        {
            return BadRequest($"Installment {request.InstallmentId} does not exist.");
        }
        catch (DbUpdateException e) when (e.InnerException is PostgresException { SqlState: "23505" })
        {
            return Conflict($"Installment {request.InstallmentId} already has an invoice.");
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpGet("{id:long}")]
    public async Task<ActionResult<InvoiceDto>> GetInvoiceAsync([FromRoute] long id)
    {
        try
        {
            Invoice invoice = await invoiceRepository.GetInvoiceAsync(id);
            return Ok(ToDto(invoice));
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
    public ActionResult<IEnumerable<InvoiceDto>> GetInvoices(
        [FromQuery] long? installmentId)
    {
        try
        {
            IQueryable<Invoice> query = invoiceRepository.GetAllInvoices();

            if (installmentId is not null)
                query = query.Where(i => i.InstallmentId == installmentId);

            List<InvoiceDto> result = query.AsEnumerable().Select(ToDto).ToList();
            return Ok(result);
        }
        catch (Exception e)
        {
            return StatusCode(500, e.Message);
        }
    }

    [HttpPut("{id:long}")]
    public async Task<ActionResult> UpdateInvoiceAsync(
        [FromRoute] long id,
        [FromBody] UpdateInvoiceDto request)
    {
        try
        {
            Invoice existing = await invoiceRepository.GetInvoiceAsync(id);
            existing.Date = request.Date;

            await invoiceRepository.UpdateInvoiceAsync(existing);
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
    public async Task<ActionResult> DeleteInvoiceAsync([FromRoute] long id)
    {
        try
        {
            await invoiceRepository.DeleteInvoiceAsync(id);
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

    private static InvoiceDto ToDto(Invoice invoice)
    {
        return new InvoiceDto(
            Id: invoice.Id,
            Date: invoice.Date,
            InstallmentId: invoice.InstallmentId
        );
    }
}