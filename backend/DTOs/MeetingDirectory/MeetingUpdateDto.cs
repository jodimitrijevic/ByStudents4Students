namespace backend.DTOs.MeetingDirectory
{
    public class MeetingUpdateDto
    {
        public int Id { get; set; } 
        public string Title { get; set; } = null!;
        public string Gender { get; set; } = null!;
        public TimeOnly TimeFrom { get; set; }
        public TimeOnly TimeTo { get; set; }
        public DateOnly Date { get; set; }
        public bool IsOnline { get; set; }
        public string? Location { get; set; }
        public string GroupType { get; set; } = null!;
        public int ParticipantCount { get; set; }
        public string Type { get; set; } = null!;
    }
}