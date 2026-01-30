using AutoMapper;
using backend.DTOs.SubjectDirectory;
using backend.Models;
using backend.Services.SubjectDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace backend.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]
    public class SubjectController : ControllerBase
    {
        private readonly ISubjectService _service;
        

        public SubjectController(ISubjectService service)
        {
            _service = service;
            
        }

        [HttpGet]
        public async Task<ActionResult<List<SubjectDTO>>> GetAll()
        {
            var subjects = await _service.GetAllSubjectsAsync();
            return Ok(subjects);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<SubjectDTO>> GetById(int id)
        {
            var subject = await _service.GetSubjectByIdAsync(id);
            if (subject == null) return NotFound();
            return Ok(subject);
        }

        [HttpGet("study-program/{studyProgramId}")]
        public async Task<ActionResult<List<SubjectDTO>>> GetByStudyProgramId(int studyProgramId)
        {
            var subjects = await _service.GetByStudyProgramIdAsync(studyProgramId);
            return Ok(subjects);
        }

        [HttpGet("study-programs/{programId}/years")]
        public async Task<IActionResult> GetYearsByProgram(int programId)
        {
            var years = await _service.GetYearsByProgramAsync(programId);
            return Ok(years);
        }

        [HttpGet("study-programs/{programId}/subjects")]
        public async Task<ActionResult<List<SubjectDTO>>> GetSubjectsByProgramAndYear(int programId, [FromQuery] int year)
        {
            var subjects = await _service.GetSubjectsByProgramAndYearAsync(programId, year);
            return Ok(subjects);
        }
    }
}
