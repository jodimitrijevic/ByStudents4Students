namespace backend.DTOs
{
    public class MeetingHistoryDto
    {
        public int Id { get; set; }
        public string Title { get; set; } = null!;
        public string Type { get; set; } = null!;
        public string Subject { get; set; } = null!;
        public DateOnly Date { get; set; }
    }
}