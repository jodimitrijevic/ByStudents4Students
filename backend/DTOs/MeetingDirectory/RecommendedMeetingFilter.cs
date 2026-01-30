namespace backend.DTOs.MeetingDirectory
{
    public class RecommendedMeetingFilter
    {
        public string? Title { get; set; }
        public int? ActivityTypeId { get; set; }
        public int? SubjectId { get; set; }
        public string? Location { get; set; }
        public string? Gender { get; set; }
        public bool? IsOnline { get; set;  }
        public string? GroupType { get; set; }
        public string? TimeFrom { get; set; }
        public string? TimeTo { get; set; }
        public string? Date { get; set; }

    }
}
