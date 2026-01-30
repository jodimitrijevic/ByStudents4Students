using backend.Models;
using backend.Services.FacultyDirectory;
using Microsoft.AspNetCore.Mvc;
using backend.DTOs.FacultyDirectory;
using Microsoft.AspNetCore.Authorization;

namespace backend.Controllers
{
    [Authorize]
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
        public async Task<ActionResult<List<FacultyDTO>>> GetAll()
        {
           var faculties = await _service.GetAllFacultyAsync();
           return Ok(faculties);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<FacultyDTO>> GetById(int id)
        {
            var faculty = await _service.GetFacultyByIdAsync(id);
            
            if (faculty == null) 
            {
               return NotFound();
            }

            return Ok(faculty);
        }

        [HttpGet("university/{universityId}")]
        public async Task<ActionResult<List<FacultyDTO>>> GetByUniversity(int universityId)
        {
            var faculties = await _service.GetFacultiesByUniversityIdAsync(universityId);
            return Ok(faculties);
        }

    }
}