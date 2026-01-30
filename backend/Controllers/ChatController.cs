using backend.Models;
using backend.DTOs;
using backend.Services.ChatDirectory;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;
using backend.Extensions;
using static backend.DTOs.ChatDirectory.ChatDtos;

namespace backend.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]
    public class ChatController : ControllerBase
    {
        private readonly IChatService _chatService;
        private readonly ILogger<ChatController> _logger;


        public ChatController(IChatService service, ILogger<ChatController> logger)
        {
            _chatService = service;
            _logger = logger;
        }

        [HttpGet]
        public async Task<ActionResult<List<Chat>>> GetAll()
        {
            var chats = await _chatService.GetAllChatsAsync();
            return Ok(chats);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<Chat>> GetById(int id)
        {
            var chat = await _chatService.GetChatByIdAsync(id);
            if (chat == null) return NotFound();
            return Ok(chat);
        }

        [HttpPost]
        public async Task<ActionResult<Chat>> Create(ChatCreateDto chatDto) 
        {
            var created = await _chatService.CreateChatAsync(chatDto);
            return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
        }

        [HttpDelete("{id}")]
        public async Task<ActionResult> Delete(int id)
        {
            var deleted = await _chatService.DeleteChatAsync(id);
            if (!deleted) return NotFound();
            return NoContent();
        }
        [HttpGet("my-chats")]
        public async Task<ActionResult<List<ChatListItemDto>>> GetMyChats()
        {
            try
            {
                var userId = User.GetUserId();
                var chats = await _chatService.GetUserChatsAsync(userId);
                return Ok(chats);
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error getting user chats");
                return StatusCode(500, "Internal server error");
            }
        }

        [HttpGet("meeting/{meetingId}")]
        public async Task<ActionResult<ChatDetailsDto>> GetChatDetails(int meetingId)
        {
            try
            {
                var userId = User.GetUserId();
                var chatDetails = await _chatService.GetChatDetailsAsync(meetingId, userId);
                return Ok(chatDetails);
            }
            catch (UnauthorizedAccessException)
            {
                return Forbid();
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, $"Error getting chat details for meeting {meetingId}");
                return StatusCode(500, "Internal server error");
            }
        }

        [HttpGet("meeting/{meetingId}/messages")]
        public async Task<ActionResult<PaginatedMessagesDto>> GetMessages(
            int meetingId,
            [FromQuery] int page ,
            [FromQuery] int pageSize )
        {
            try
            {
                Console.WriteLine("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
                Console.WriteLine(meetingId);
                Console.WriteLine(page);
                Console.WriteLine(pageSize);
                Console.WriteLine("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
                var userId = User.GetUserId();
                var messages = await _chatService.GetMeetingMessagesAsync(meetingId, userId, page, pageSize);
                return Ok(messages);
            }
            catch (UnauthorizedAccessException)
            {
                return Forbid();
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, $"Error getting messages for meeting {meetingId}");
                return StatusCode(500, "Internal server error");
            }
        }

        [HttpPost("leave")]
        public async Task<ActionResult> LeaveChat([FromBody] LeaveChatDto dto)
        {
            try
            {
                var userId = User.GetUserId();
                await _chatService.RemoveUserFromMeetingAsync(userId, dto.MeetingID);
                return Ok(new { message = "Successfully left the chat" });
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, $"Error leaving chat for meeting {dto.MeetingID}");
                return StatusCode(500, "Internal server error");
            }
        }
    }
}