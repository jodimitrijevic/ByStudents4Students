using backend.Models;
using backend.DTOs;
using backend.Services.ChatDirectory;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;

namespace backend.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]
    public class ChatController : ControllerBase
    {
        private readonly IChatService _service;

        public ChatController(IChatService service)
        {
            _service = service;
        }

        [HttpGet]
        public async Task<ActionResult<List<Chat>>> GetAll()
        {
            var chats = await _service.GetAllChatsAsync();
            return Ok(chats);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<Chat>> GetById(int id)
        {
            var chat = await _service.GetChatByIdAsync(id);
            if (chat == null) return NotFound();
            return Ok(chat);
        }

        [HttpPost]
        public async Task<ActionResult<Chat>> Create(ChatCreateDto chatDto) // Koristimo DTO
        {
            var created = await _service.CreateChatAsync(chatDto);
            return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
        }

        [HttpDelete("{id}")]
        public async Task<ActionResult> Delete(int id)
        {
            var deleted = await _service.DeleteChatAsync(id);
            if (!deleted) return NotFound();
            return NoContent();
        }
    }
}