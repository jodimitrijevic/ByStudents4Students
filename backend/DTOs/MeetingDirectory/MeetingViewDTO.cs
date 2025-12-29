namespace backend.DTOs.MeetingDirectory
{
    public class MeetingViewDTO
    {
        public int Id { get; set; }
        public string Title { get; set; } = null!;
        public int ActivityTypeId { get; set; }
        public string Type { get; set; } = null!;
        public int? SubjectId { get; set; }
        public string Gender { get; set; } = null!;
        public string Location { get; set; } = null!;
        public DateOnly Date { get; set; }
        public TimeOnly TimeFrom { get; set; }
        public TimeOnly TimeTo { get; set; }
        public string GroupType { get; set; } = null!;
        public int ParticipantCount { get; set; }
        public int UserId { get; set; }
    }
}