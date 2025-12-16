using AutoMapper;
using backend.DTOs.SubjectDirectory;
using backend.Models;
using backend.Services.SubjectDirectory;
using Microsoft.AspNetCore.Mvc;

namespace backend.Controllers
{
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
    }
}
