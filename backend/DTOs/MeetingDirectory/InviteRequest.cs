namespace backend.DTOs.MeetingDirectory
{
    public class InviteRequest
    {
        public int MeetingId { get; set; }
        public List<int> UserIds { get; set; } = new List<int>();
    }
}