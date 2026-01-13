namespace backend.DTOs.MeetingDirectory
{
    public class RecommendedMeetingFilter
    {
        public string? Type { get; set; }
        public string? Subject { get; set; }
        public string? Location { get; set; }
        public DateOnly? DateFrom { get; set; }
        public DateOnly? DateTo { get; set; }
        public int? MinParticipants { get; set; }
        public int? MaxParticipants { get; set; }
    }
}
