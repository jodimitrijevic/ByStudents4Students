using Microsoft.AspNetCore.Mvc;
using backend.DTOs.MeetingDirectory;
using backend.Services.MeetingDirectory;
using AutoMapper;

namespace backend.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class MeetingController : ControllerBase
    {
        private readonly IMeetingService _service;
        private readonly IMapper _mapper;

        public MeetingController(IMeetingService service, IMapper mapper)
        {
            _service = service;
            _mapper = mapper;
        }

        [HttpGet]
        public async Task<ActionResult<List<MeetingDetailsDto>>> GetAllMeetings()
        {
            var meetings = await _service.GetAllMeetingsAsync();
            return Ok(meetings);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<MeetingDetailsDto>> GetMeetingById(int id)
        {
            var meeting = await _service.GetMeetingByIdAsync(id);
            if (meeting == null) return NotFound();
            return Ok(meeting);
        }

        [HttpPost]
        public async Task<ActionResult<MeetingDetailsDto>> CreateMeeting([FromBody] MeetingCreateDto dto)
        {
            Console.WriteLine($"[CONTROLLER] CreateMeeting called for userId: {dto.UserId}");

            try
            {
                // Service vraća Meeting entitet
                var meeting = await _service.CreateMeetingAsync(dto);

                Console.WriteLine($"[CONTROLLER] Meeting created: ID={meeting.Id}");

                // ✅ Konvertuj u DTO pre slanja response-a!
                var meetingDto = _mapper.Map<MeetingDetailsDto>(meeting);

                Console.WriteLine($"[CONTROLLER] Returning DTO");

                return CreatedAtAction(nameof(GetMeetingById), new { id = meeting.Id }, meetingDto);
            }
            catch (Exception ex)
            {
                Console.WriteLine($"[CONTROLLER ERROR] {ex.Message}");
                return StatusCode(500, ex.Message);
            }
        }

        [HttpPut("{id}")]
        public async Task<ActionResult> UpdateMeeting(int id, [FromBody] MeetingUpdateDto dto)
        {
            var success = await _service.UpdateMeetingAsync(id, dto);
            if (!success) return NotFound();
            return NoContent();
        }

        [HttpDelete("{id}")]
        public async Task<ActionResult> DeleteMeeting(int id)
        {
            var success = await _service.DeleteMeetingAsync(id);
            if (!success) return NotFound();
            return NoContent();
        }

        [HttpGet("history/{userId}")]
        public async Task<ActionResult<List<MeetingDetailsDto>>> GetMeetingHistory(int userId)
        {
            var meetings = await _service.GetMeetingHistoryForUserAsync(userId);
            return Ok(meetings);
        }

        [HttpGet("active/{userId}")]
        public async Task<ActionResult<List<MeetingDetailsDto>>> GetActiveMeetings(int userId)
        {
            var meetings = await _service.GetActiveMeetingsForUserAsync(userId);
            return Ok(meetings);
        }

        [HttpGet("update/{id}")]
        public async Task<ActionResult<MeetingViewUpdateDto>> GetMeetingForUpdate(int id)
        {
            var meeting = await _service.GetMeetingByIdForUpdateAsync(id);
            if (meeting == null) return NotFound();
            return Ok(meeting);
        }

        [HttpGet("{meetingId}/participants")]
        public async Task<ActionResult<List<MeetingParticipantDto>>> GetParticipants(int meetingId)
        {
            var participants = await _service.GetParticipantsAsync(meetingId);
            return Ok(participants);
        }

        [HttpDelete("{meetingId}/participants/{userId}")]
        public async Task<ActionResult> RemoveParticipant(int meetingId, int userId)
        {
            var success = await _service.RemoveParticipantAsync(meetingId, userId);
            if (!success) return NotFound();
            return NoContent();
        }
    }
}