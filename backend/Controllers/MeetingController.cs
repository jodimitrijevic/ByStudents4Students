using Microsoft.AspNetCore.Mvc;
using backend.DTOs.MeetingDirectory;
using backend.Services.MeetingDirectory;
using AutoMapper;
using backend.DTOs.UserDirectory;
using Microsoft.EntityFrameworkCore;
using Microsoft.AspNetCore.Authorization;

namespace backend.Controllers
{
    [Authorize]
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
        [Authorize]
        [HttpGet]
        public async Task<ActionResult<List<MeetingDetailsDto>>> GetAllMeetings()
        {
            var meetings = await _service.GetAllMeetingsAsync();
            return Ok(meetings);
        }
        [Authorize]
        [HttpGet("{id}")]
        public async Task<ActionResult<MeetingDetailsDto>> GetMeetingById(int id)
        {
            var meeting = await _service.GetMeetingByIdAsync(id);
            if (meeting == null) return NotFound();
            return Ok(meeting);
        }
        [Authorize]
        [HttpPost]
        public async Task<ActionResult<MeetingDetailsDto>> CreateMeeting([FromBody] MeetingCreateDto dto)
        {
            Console.WriteLine($"[CONTROLLER] CreateMeeting called for userId: {dto.UserId}");

            try
            {
                var meeting = await _service.CreateMeetingAsync(dto);

                return Ok(meeting.Id);
            }
            catch (Exception ex)
            {
                return StatusCode(500, ex.Message);
            }
        }
        [Authorize]
        [HttpPut("{id}")]
        public async Task<ActionResult> UpdateMeeting(int id, [FromBody] MeetingUpdateDto dto)
        {
            var success = await _service.UpdateMeetingAsync(id, dto);
            if (!success) return NotFound();
            return NoContent();
        }
        [Authorize]
        [HttpDelete("{id}")]
        public async Task<ActionResult> DeleteMeeting(int id)
        {
            var success = await _service.DeleteMeetingAsync(id);
            if (!success) return NotFound();
            return NoContent();
        }
        [Authorize]
        [HttpGet("history/{userId}")]
        public async Task<ActionResult<List<MeetingViewDTO>>> GetMeetingHistory(int userId)
        {
            var meetings = await _service.GetMeetingHistoryForUserAsync(userId);
            return Ok(meetings);
        }
        [Authorize]
        [HttpGet("history-details/{id}")]
        public async Task<ActionResult<MeetingHistoryDetailsDto>> GetMeetingHistoryDetails(int id)
        {
            var details = await _service.GetMeetingHistoryDetailsByIdAsync(id);
            if (details == null) return NotFound();
            return Ok(details);
        }
        [Authorize]
        [HttpGet("active/{userId}")]
        public async Task<ActionResult<List<MeetingViewDTO>>> GetActiveMeetings(int userId)
        {
            var meetings = await _service.GetActiveMeetingsForUserAsync(userId);
            return Ok(meetings);
        }
        [Authorize]
        [HttpGet("update/{id}")]
        public async Task<ActionResult<MeetingViewUpdateDto>> GetMeetingForUpdate(int id)
        {
            var meeting = await _service.GetMeetingByIdForUpdateAsync(id);
            if (meeting == null) return NotFound();
            return Ok(meeting);
        }
        [Authorize]
        [HttpGet("{meetingId}/participants")]
        public async Task<ActionResult<List<MeetingParticipantDto>>> GetParticipants(int meetingId)
        {
            var participants = await _service.GetParticipantsAsync(meetingId);
            return Ok(participants);
        }
        [Authorize]
        [HttpDelete("{meetingId}/participants/{userId}")]
        public async Task<ActionResult> RemoveParticipant(int meetingId, int userId)
        {
            var success = await _service.RemoveParticipantAsync(meetingId, userId);
            if (!success) return NotFound();
            return NoContent();
        }
        [Authorize]
        [HttpGet("{meetingId}/requests")]
        public async Task<ActionResult<List<MeetingParticipantDto>>> GetRequests(int meetingId)
        {
            return Ok(await _service.GetRequestsAsync(meetingId));
        }
        [Authorize]
        [HttpDelete("{meetingId}/requests/{userId}")]
        public async Task<IActionResult> RemoveRequest(int meetingId, int userId)
        {
            var success = await _service.RemoveRequestAsync(meetingId, userId);

            if (!success)
                return NotFound("Učesnik ili sastanak nisu pronađeni.");

            return NoContent();
        }

        [HttpGet("recommended/{userId}")]
        public async Task<ActionResult<List<RecommendedMeetingDto>>> GetRecommendedMeetings(int userId)
        {
            var recommendedMeetings = await _service.GetRecommendedMeetingsForUserAsync(userId);
            return Ok(recommendedMeetings);
        }

        [HttpPost("recommended/{userId}/filter")]
        public async Task<IActionResult> GetFilteredRecommendedMeetings(int userId, [FromBody] RecommendedMeetingFilter filters)
        {
            var meetings = await _service.GetFilteredRecommendedMeetingsAsync(userId, filters);
            return Ok(meetings);
        }
        [Authorize]
        [HttpGet("is-user-member/{meetingId}")]
        public async Task<IActionResult> IsUserMeetingMemberAsync(int meetingId)
        {
            var result = await _service.IsUserMeetingMemberAsync(meetingId);
            return Ok(result);
        }
        [Authorize]
        [HttpPost("join-public/{meetingId}")]
        public async Task<IActionResult> JoinPublicMeeting(int meetingId)
        {
            try
            {
                await _service.AddUserToPublicMeetingNavigationAsync(meetingId);
                return Ok(new { message = "Uspešno ste se pridružili javnom sastanku." });
            }
            catch (UnauthorizedAccessException)
            {
                return Unauthorized();
            }
            catch (InvalidOperationException ex)
            {
                return BadRequest(new { message = ex.Message });
            }
            catch (Exception ex)
            {
                return NotFound(new { message = ex.Message });
            }
        }
        [Authorize]
        [HttpPost("join-private/{meetingId}")]
        public async Task<IActionResult> JoinPrivateMeeting(int meetingId)
        {
            Console.WriteLine($"[DEBUG] JoinPrivateMeeting endpoint called. meetingId={meetingId}");
            try
            {
                await _service.AddUserToPrivateMeetingNavigationAsync(meetingId);
                return Ok(new { message = "Uspešno ste se pridružili privatnom sastanku." });
            }
            catch (UnauthorizedAccessException)
            {
                Console.WriteLine("[DEBUG] UnauthorizedAccessException");
                return Unauthorized();
            }
            catch (InvalidOperationException ex)
            {
                Console.WriteLine($"[DEBUG] InvalidOperationException: {ex.Message}");
                return BadRequest(new { message = ex.Message });
            }
            catch (Exception ex)
            {
                Console.WriteLine($"[DEBUG] Exception: {ex.Message}");
                return NotFound(new { message = ex.Message });
            }
        }
        [Authorize]
        [HttpPost("invite")]
        public async Task<IActionResult> InviteUsers([FromBody] InviteRequest request)
        {
            var success = await _service.InviteUsersAsync(request);

            if (!success)
                return NotFound("Sastanak nije pronađen.");

            return Ok(new { message = "Korisnici su uspešno pozvani." });
        }
    }
}