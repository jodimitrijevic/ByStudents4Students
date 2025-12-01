using backend.Models;
using Microsoft.AspNetCore.Mvc;

[ApiController]
[Route("api/[controller]")]
public class InterestCategoryController : ControllerBase
{
    private readonly IInterestCategoryService _service;

    public InterestCategoryController(IInterestCategoryService service)
    {
        _service = service;
    }

    [HttpGet]
    public async Task<ActionResult<List<InterestCategory>>> GetAll()
    {
        var categories = await _service.GetAllAsync();
        return Ok(categories);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetById(int id)
    {
        var category = await _service.GetByIdAsync(id);
        if (category == null) return NotFound();

        return Ok(category);
    }
}