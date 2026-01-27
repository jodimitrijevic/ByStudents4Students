using backend.DTOs.UserDirectory.Report;

namespace backend.Services.UserDirectory.ReportDirectory
{
    public interface IUserReportService
    {
        Task<ReportResponseDTO> CreateReportAsync(int reporterUserId, CreateUserReportDTO dto);
        Task<List<UserReportDTO>> GetReportsByUserIdAsync(int reportedUserId);
        Task<BanCheckResponseDTO> CheckIfEmailBlockedAsync(string email);
    }
}
