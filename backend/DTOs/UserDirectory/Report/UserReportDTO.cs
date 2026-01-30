namespace backend.DTOs.UserDirectory.Report
{
    public class UserReportDTO
    {
        public int Id { get; set; }
        public int ReporterUserId { get; set; }
        public string ReporterName { get; set; } = string.Empty;
        public int ReportedUserId { get; set; }
        public string ReportedUserName { get; set; } = string.Empty;
        public string Reason { get; set; } = string.Empty;
        public string? Description { get; set; }
        public DateTime CreatedAt { get; set; }
    }
}
