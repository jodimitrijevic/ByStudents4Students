namespace backend.DTOs.UserDirectory.Report
{
    public class ReportResponseDTO
    {
        public bool Success { get; set; }
        public string Message { get; set; } = string.Empty;
        public int TotalReports { get; set; }
        public bool UserBanned { get; set; }
    }
}
