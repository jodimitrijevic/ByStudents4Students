using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.UserDirectory.ReportDirectory
{
    public class UserReportRepository : IUserReportRepository
    {
        private readonly AppDbContext _context;

        public UserReportRepository(AppDbContext context)
        {
            _context = context;
        }

        public async Task<UserReport> CreateReportAsync(UserReport report)
        {
            report.CreatedAt = DateTime.UtcNow;
            _context.UserReports.Add(report);
            await _context.SaveChangesAsync();
            return report;
        }

        public async Task<List<UserReport>> GetReportsByReportedUserIdAsync(int reportedUserId)
        {
            return await _context.UserReports
                .Include(r => r.ReporterUser)
                .Include(r => r.ReportedUser)
                .Where(r => r.ReportedUserId == reportedUserId)
                .OrderByDescending(r => r.CreatedAt)
                .ToListAsync();
        }

        public async Task<int> GetReportCountForUserAsync(int userId)
        {
            return await _context.UserReports
                .Where(r => r.ReportedUserId == userId)
                .CountAsync();
        }

        public async Task<bool> HasUserReportedAsync(int reporterUserId, int reportedUserId)
        {
            return await _context.UserReports
                .AnyAsync(r => r.ReporterUserId == reporterUserId && r.ReportedUserId == reportedUserId);
        }

        public async Task<List<UserReport>> GetAllReportsAsync()
        {
            return await _context.UserReports
                .Include(r => r.ReporterUser)
                .Include(r => r.ReportedUser)
                .OrderByDescending(r => r.CreatedAt)
                .ToListAsync();
        }
    }
}