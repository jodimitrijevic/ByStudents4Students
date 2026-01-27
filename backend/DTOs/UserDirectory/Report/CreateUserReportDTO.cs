namespace backend.DTOs.UserDirectory.Report
{
    public class CreateUserReportDTO
    {
        public int ReportedUserId { get; set; }
        public string Reason { get; set; } = string.Empty;
        public string? Description { get; set; }
    }
}
