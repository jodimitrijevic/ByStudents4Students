namespace backend.DTOs.MeetingDirectory
{
    public class MeetingHistoryDetailsDto
    {
        public int Id { get; set; }
        public string Title { get; set; } = null!;
        public string Type { get; set; } = null!;
        public string? Subject { get; set; }
        public string Location { get; set; } = null!;
        public string Gender { get; set; } = null!;
        public DateOnly Date { get; set; }
        public TimeOnly TimeFrom { get; set; }
        public TimeOnly TimeTo { get; set; }
        public string GroupType { get; set; } = null!;
        public int ActivityTypeId { get; set; }
        public string? ActivityTypeName { get; set; }
    }
}