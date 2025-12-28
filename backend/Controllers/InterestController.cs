using backend.DTOs.InterestDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

[Authorize]
[ApiController]
[Route("api/[controller]")]
public class InterestController : ControllerBase
{
    private readonly IInterestService _service;

    public InterestController(IInterestService service)
    {
        _service = service;
    }

    [HttpGet]
    public async Task<ActionResult<List<InterestDTO>>> GetAll()
    {
        var interests = await _service.GetAllAsync();
        return Ok(interests);
    }

    [HttpGet("{id}")]
    public async Task<ActionResult<InterestDTO>> GetById(int id)
    {
        var interest = await _service.GetByIdAsync(id);
        if (interest == null) return NotFound();

        return Ok(interest);
    }
    
    [HttpGet("category/{categoryId}")]
    public async Task<ActionResult<List<InterestDTO>>> GetByCategory(int categoryId)
    {
        return Ok(await _service.GetByCategoryAsync(categoryId));
    }
}