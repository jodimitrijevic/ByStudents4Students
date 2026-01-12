namespace backend.DTOs.MeetingDirectory
{
    public class MeetingParticipantDto
    {
        public int UserId { get; set; }
        public string FirstName { get; set; } = null!;
        public string LastName { get; set; } = null!;
        public string University { get; set; } = null!;
        public string Faculty { get; set; } = null!;
        public string? ProfileImage { get; set; }
        public string? Status { get; set; }
    }
}