using AutoMapper;
using backend.DTOs.UserDirectory;
using backend.DTOs.UserDirectory.Report;
using backend.Models;
using backend.Repository.UserDirectory;
using backend.Repository.UserDirectory.ReportDirectory;
using backend.Services.UserDirectory.ReportDirectory;
using Microsoft.EntityFrameworkCore;

namespace backend.Services.UserDirectory.ReportDirectory
{
    public class UserReportService : IUserReportService
    {
        private readonly IUserReportRepository _reportRepository;
        private readonly IBlockedIdentityRepository _blockedIdentityRepository;
        private readonly IUserRepository _userRepository;
        private readonly AppDbContext _context;
        private readonly IMapper _mapper;
        private const int MAX_REPORTS_BEFORE_BAN = 5;

        public UserReportService(
            IUserReportRepository reportRepository,
            IBlockedIdentityRepository blockedIdentityRepository,
            IUserRepository userRepository,
            AppDbContext context,
            IMapper mapper)
        {
            _reportRepository = reportRepository;
            _blockedIdentityRepository = blockedIdentityRepository;
            _userRepository = userRepository;
            _context = context;
            _mapper = mapper;
        }

        public async Task<ReportResponseDTO> CreateReportAsync(int reporterUserId, CreateUserReportDTO dto)
        {
            if (reporterUserId == dto.ReportedUserId)
            {
                return new ReportResponseDTO
                {
                    Success = false,
                    Message = "Ne možete prijaviti samog sebe.",
                    TotalReports = 0,
                    UserBanned = false
                };
            }

            var reportedUser = await _context.Users.FindAsync(dto.ReportedUserId);
            if (reportedUser == null)
            {
                return new ReportResponseDTO
                {
                    Success = false,
                    Message = "Korisnik koji se prijavljuje ne postoji.",
                    TotalReports = 0,
                    UserBanned = false
                };
            }

            if (reportedUser.IsBanned)
            {
                return new ReportResponseDTO
                {
                    Success = false,
                    Message = "Ovaj korisnik je već banovan.",
                    TotalReports = reportedUser.ReportCount ?? 0,
                    UserBanned = true
                };
            }

            var hasReported = await _reportRepository.HasUserReportedAsync(reporterUserId, dto.ReportedUserId);
            if (hasReported)
            {
                return new ReportResponseDTO
                {
                    Success = false,
                    Message = "Već ste prijavili ovog korisnika.",
                    TotalReports = await _reportRepository.GetReportCountForUserAsync(dto.ReportedUserId),
                    UserBanned = false
                };
            }

            var report = new UserReport
            {
                ReporterUserId = reporterUserId,
                ReportedUserId = dto.ReportedUserId,
                Reason = dto.Reason,
                Description = dto.Description,
                CreatedAt = DateTime.UtcNow
            };

            await _reportRepository.CreateReportAsync(report);

            reportedUser.ReportCount = (reportedUser.ReportCount ?? 0) + 1;
            await _context.SaveChangesAsync();

            var totalReports = reportedUser.ReportCount.Value;
            var userBanned = false;

            if (totalReports >= MAX_REPORTS_BEFORE_BAN)
            {
                await BanUserAsync(reportedUser);
                userBanned = true;
            }

            return new ReportResponseDTO
            {
                Success = true,
                Message = userBanned
                    ? $"Korisnik je uspešno prijavljen i banovan nakon {totalReports} prijava."
                    : $"Korisnik je uspešno prijavljen. Ukupno prijava: {totalReports}/{MAX_REPORTS_BEFORE_BAN}",
                TotalReports = totalReports,
                UserBanned = userBanned
            };
        }

        private async Task BanUserAsync(User user)
        {
            user.IsBanned = true;
            user.Status = "Banovan";
            user.RefreshToken = null;
            user.RefreshTokenExpiryTime = null;
            user.FcmToken = null;

            var blockedIdentity = new BlockedIdentity
            {
                Email = user.Email.ToLower(),
                EmailDomain = GetEmailDomain(user.Email),
                UserId = user.Id,
                Reason = $"Korisnik je dobio {user.ReportCount} prijava od različitih korisnika.",
                BlockedAt = DateTime.UtcNow
            };

            await _blockedIdentityRepository.CreateBlockedIdentityAsync(blockedIdentity);

            user.FcmToken = null;

            user.RefreshToken = null;
            user.RefreshTokenExpiryTime = null;

            await _context.SaveChangesAsync();
        }

        public async Task<List<UserReportDTO>> GetReportsByUserIdAsync(int reportedUserId)
        {
            var reports = await _reportRepository.GetReportsByReportedUserIdAsync(reportedUserId);

            return reports.Select(r => new UserReportDTO
            {
                Id = r.Id,
                ReporterUserId = r.ReporterUserId,
                ReporterName = $"{r.ReporterUser.FirstName} {r.ReporterUser.LastName}",
                ReportedUserId = r.ReportedUserId,
                ReportedUserName = $"{r.ReportedUser.FirstName} {r.ReportedUser.LastName}",
                Reason = r.Reason ?? string.Empty,
                Description = r.Description,
                CreatedAt = r.CreatedAt ?? DateTime.MinValue
            }).ToList();
        }

        public async Task<BanCheckResponseDTO> CheckIfEmailBlockedAsync(string email)
        {
            var blockedIdentity = await _blockedIdentityRepository.GetBlockedIdentityByEmailAsync(email.ToLower());

            if (blockedIdentity != null)
            {
                return new BanCheckResponseDTO
                {
                    IsEmailBlocked = true,
                    Reason = blockedIdentity.Reason,
                    BlockedAt = blockedIdentity.BlockedAt
                };
            }

            var emailDomain = GetEmailDomain(email);
            var isDomainBlocked = await _blockedIdentityRepository.IsEmailDomainBlockedAsync(emailDomain);

            if (isDomainBlocked)
            {
                return new BanCheckResponseDTO
                {
                    IsEmailBlocked = true,
                    Reason = "Email domen je blokiran.",
                    BlockedAt = null
                };
            }

            return new BanCheckResponseDTO
            {
                IsEmailBlocked = false,
                Reason = null,
                BlockedAt = null
            };
        }

        private string GetEmailDomain(string email)
        {
            var parts = email.Split('@');
            return parts.Length > 1 ? parts[1].ToLower() : string.Empty;
        }
    }
}