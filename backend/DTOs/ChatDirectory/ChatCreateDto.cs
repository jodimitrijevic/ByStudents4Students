using System.ComponentModel.DataAnnotations;

namespace backend.DTOs
{
    public class ChatCreateDto
    {
        [Required]
        public int MeetingId { get; set; }

        [Required]
        public int UserId { get; set; }

        [Required]
        public string Text { get; set; } = null!;

        // Timestamp i Id se ne šalju, već se generišu
    }
}