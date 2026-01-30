using System.ComponentModel.DataAnnotations;

namespace backend.DTOs.NotificationDirectory
{
    public class MeetingInvitationDto
    {
        [Required]
        public int SenderId { get; set; }

        [Required]
        public int ReceiverId { get; set; }

        [Required]
        public int MeetingId { get; set; }
    }
}
