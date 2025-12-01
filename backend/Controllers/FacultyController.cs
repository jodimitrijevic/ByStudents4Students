using backend.Models;
using backend.Services.FacultyDirectory;
using Microsoft.AspNetCore.Mvc;

namespace backend.Controllers
{
    [ApiController]
    [Route("api/[controller]")] 
    public class FacultyController : ControllerBase
    {
        private readonly IFacultyService _service;

        public FacultyController(IFacultyService service)
        {
            _service = service;
        }

        [HttpGet]
        public async Task<ActionResult<List<Faculty>>> GetAll()
        {
           var faculties = await _service.GetAllFacultyAsync();
           return Ok(faculties);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<Faculty>> GetById(int id)
        {
            var faculty = await _service.GetFacultyByIdAsync(id);
            
            if (faculty == null) 
            {
               return NotFound();
            }

            return Ok(faculty);
        }

    }
}