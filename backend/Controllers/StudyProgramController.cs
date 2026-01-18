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

        [HttpGet("faculty/{facultyId}/levels")]
        public async Task<ActionResult<List<string>>> GetStudyLevelsByFaculty(int facultyId)
        {
            var levels = await _service.GetStudyLevelsByFacultyAsync(facultyId);
            return Ok(levels);
        }

        [HttpGet("faculty/{facultyId}/level/{studyLevel}")]
        public async Task<ActionResult<List<StudyProgramDTO>>> GetByFacultyAndLevel(int facultyId, string studyLevel)
        {
            var programs = await _service.GetByFacultyAndLevelAsync(facultyId, studyLevel);
            return Ok(programs);
        }

        [HttpGet("{id}/duration")]
        public async Task<ActionResult<int>> GetDuration(int id)
        {
            var duration = await _service.GetProgramDurationAsync(id);
            return Ok(duration);
        }

        [HttpGet("by-level")]
        public async Task<IActionResult> GetProgramsByLevel([FromQuery] string level)
        {
            var programs = await _service.GetProgramsByLevelAsync(level);
            return Ok(programs);
        }
    }
}
