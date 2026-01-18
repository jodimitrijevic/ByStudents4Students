namespace backend.DTOs.MeetingDirectory
{
    public class RecommendedMeetingDto
    {
        public int Id { get; set; }
        public string Title { get; set; } = null!;
        public string Type { get; set; } = null!;
        public int ActivityTypeId { get; set; }
        public int? SubjectId { get; set; }
        public string? Gender { get; set; }
        public string Location { get; set; } = null!;
        public DateOnly Date { get; set; }
        public TimeOnly TimeFrom { get; set; }
        public TimeOnly TimeTo { get; set; }
        public int ParticipantCount { get; set; }
        public string GroupType { get; set; } = null!;
        public double MatchScore { get; set; }
    }
}
