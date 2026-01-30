using backend.Models;
using backend.Services.UniversityDirectory;
using Microsoft.AspNetCore.Mvc;
using backend.DTOs.UniversityDirectory;
using Microsoft.AspNetCore.Authorization;

namespace backend.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]

    public class UniversityController : ControllerBase
    {
        public readonly IUniversityService _service;

        public UniversityController(IUniversityService service)
        {
            _service = service;
        }

        [HttpGet]
        public async Task<ActionResult<List<UniversityDto>>> GetAll()
        {
            var universities = await _service.GetAllUniversityAsync();
            return Ok(universities);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<UniversityDto>> GetById(int id)
        {
            var university = await _service.GetUniversityByIdAsync(id);

            if (university == null)
            {
                return NotFound();
            }

            return Ok(university);
        }
    }
}