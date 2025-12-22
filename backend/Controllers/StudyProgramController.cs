using backend.DTOs.StudyProgramDirectory;
using backend.Models;
using backend.Services.StudyProgramDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace backend.Controllers
{
    [Authorize]
    [Route("api/[controller]")]
    [ApiController]
    public class StudyProgramController : ControllerBase
    {
        private readonly IStudyProgramService _service;

        public StudyProgramController(IStudyProgramService service)
        {
            _service = service;
        }

        [HttpGet]
        public async Task<ActionResult<List<StudyProgramDTO>>> GetAll()
        {
            var programs = await _service.GetAllAsync();
            return Ok(programs);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<StudyProgramDTO>> GetById(int id)
        {
            var program = await _service.GetByIdAsync(id);
            if (program == null)
                return NotFound();
            return Ok(program);
        }

        [HttpGet("faculty/{facultyId}")]
        public async Task<ActionResult<List<StudyProgramDTO>>> GetByFacultyId(int facultyId)
        {
            var programs = await _service.GetByFacultyIdAsync(facultyId);
            return Ok(programs);
        }
    }
}
