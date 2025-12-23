using backend.DTOs;
using backend.DTOs.MeetingDirectory;
using backend.Models;
using backend.Services.MeetingDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace backend.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]
    public class MeetingController : ControllerBase
    {
        private readonly IMeetingService _service;

        public MeetingController(IMeetingService service)
        {
            _service = service;
        }

        [HttpGet]
        public async Task<ActionResult<List<MeetingDetailsDto>>> GetAll()
        {
            var meetings = await _service.GetAllMeetingsAsync();
            return Ok(meetings);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<MeetingDetailsDto>> GetById(int id)
        {
            var meeting = await _service.GetMeetingByIdAsync(id);
            if (meeting == null) return NotFound();
            return Ok(meeting);
        }

        [HttpPost]
        public async Task<ActionResult<Meeting>> Create([FromBody] MeetingCreateDto meetingDto)
        {
            var created = await _service.CreateMeetingAsync(meetingDto);
            return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
        }

        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateMeeting(int id, MeetingUpdateDto dto)
        {
            var updated = await _service.UpdateMeetingAsync(id, dto);

            if (!updated)
                return NotFound();

            return NoContent(); 
        }

        [HttpDelete("{id}")]
        public async Task<ActionResult> Delete(int id)
        {
            var deleted = await _service.DeleteMeetingAsync(id);
            if (!deleted) return NotFound();
            return NoContent();
        }
        [HttpGet("history/{userId}")]
        public async Task<ActionResult<List<MeetingHistoryDto>>> GetMeetingHistory(int userId)
        {
            var history = await _service.GetMeetingHistoryForUserAsync(userId);
            return Ok(history);
        }
        [HttpGet("active/{userId}")]
        public async Task<ActionResult<List<MeetingDetailsDto>>> GetActiveMeetings(int userId)
        {
            var activeMeetings = await _service.GetActiveMeetingsForUserAsync(userId);
            return Ok(activeMeetings);
        }

        [HttpGet("update/{id}")]
        public async Task<ActionResult<MeetingViewUpdateDto>> GetMeetingForUpdate(int id)
        {
            var meeting = await _service.GetMeetingByIdForUpdateAsync(id);
            if (meeting == null)
            {
                return NotFound();
            }

            return Ok(meeting);
        }

        [HttpGet("{meetingId}/participants")]
        public async Task<ActionResult<List<MeetingParticipantDto>>> GetParticipants(int meetingId)
        {
            return Ok(await _service.GetParticipantsAsync(meetingId));
        }

        [HttpDelete("{meetingId}/participants/{userId}")]
        public async Task<IActionResult> RemoveParticipant(int meetingId, int userId)
        {
            var success = await _service.RemoveParticipantAsync(meetingId, userId);

            if (!success)
                return NotFound("Učesnik ili sastanak nisu pronađeni.");

            return NoContent();
        }
    }
}