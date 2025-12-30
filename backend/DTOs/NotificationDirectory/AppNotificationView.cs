namespace backend.DTOs.NotificationDirectory
{
    public class AppNotificationView
    {
        public int Id { get; set; }

        public int ReceiverId { get; set; }

        public int SenderId { get; set; }

        public int? MeetingId { get; set; }

        public string Title { get; set; } = null!;

        public string Message { get; set; } = null!;

        public string Type { get; set; } = null!;

        public bool? IsRead { get; set; }

        public bool? IsActioned { get; set; }

        public DateTime? CreatedAt { get; set; }
    }
}
