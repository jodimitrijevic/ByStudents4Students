using backend.Models;

namespace backend.Repository.UserDirectory.ReportDirectory
{
    public interface IUserReportRepository
    {
        Task<UserReport> CreateReportAsync(UserReport report);
        Task<List<UserReport>> GetReportsByReportedUserIdAsync(int reportedUserId);
        Task<int> GetReportCountForUserAsync(int userId);
        Task<bool> HasUserReportedAsync(int reporterUserId, int reportedUserId);
        Task<List<UserReport>> GetAllReportsAsync();
    }
}