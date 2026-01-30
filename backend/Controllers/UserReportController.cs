using backend.DTOs.UserDirectory;
using backend.DTOs.UserDirectory.Report;
using backend.Services.UserDirectory;
using backend.Services.UserDirectory.ReportDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using System.Security.Claims;

namespace backend.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]
    public class UserReportController : ControllerBase
    {
        private readonly IUserReportService _reportService;

        public UserReportController(IUserReportService reportService)
        {
            _reportService = reportService;
        }

        [HttpPost]
        public async Task<ActionResult<ReportResponseDTO>> ReportUser([FromBody] CreateUserReportDTO dto)
        {
            var reporterUserIdClaim = User.FindFirst(ClaimTypes.NameIdentifier)?.Value;

            if (string.IsNullOrEmpty(reporterUserIdClaim) || !int.TryParse(reporterUserIdClaim, out int reporterUserId))
            {
                return Unauthorized("Korisnik nije autentifikovan.");
            }

            var result = await _reportService.CreateReportAsync(reporterUserId, dto);

            if (!result.Success)
            {
                return BadRequest(result);
            }

            return Ok(result);
        }
        [HttpGet("user/{userId}")]
        public async Task<ActionResult<List<UserReportDTO>>> GetReportsByUserId(int userId)
        {
            var reports = await _reportService.GetReportsByUserIdAsync(userId);
            return Ok(reports);
        }

        [AllowAnonymous]
        [HttpGet("check-email/{email}")]
        public async Task<ActionResult<BanCheckResponseDTO>> CheckEmailBlocked(string email)
        {
            if (string.IsNullOrWhiteSpace(email))
            {
                return BadRequest("Email je obavezan.");
            }

            var result = await _reportService.CheckIfEmailBlockedAsync(email);
            return Ok(result);
        }
    }
}