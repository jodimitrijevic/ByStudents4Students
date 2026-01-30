
namespace backend.DTOs.MeetingDirectory
{
    public class MeetingViewUpdateDto
    {
        public int Id { get; set; }
        public string Title { get; set; } = null!;
        public int ActivityTypeId { get; set; } 
        public int? SubjectId { get; set; }
        public string Gender { get; set; } = null!;
        public TimeOnly TimeFrom { get; set; }
        public TimeOnly TimeTo { get; set; }
        public DateOnly Date { get; set; }
        public string Location { get; set; } = null!;
        public string GroupType { get; set; } = null!;
        public int ParticipantCount { get; set; }
        public string Type { get; set; } = null!;
        public int UserId { get; set; }
        public bool IsOnline { get; set; }
    }
}