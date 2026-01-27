namespace backend.DTOs.UserDirectory.Report
{
    public class BanCheckResponseDTO
    {
        public bool IsEmailBlocked { get; set; }
        public string? Reason { get; set; }
        public DateTime? BlockedAt { get; set; }
    }
}
