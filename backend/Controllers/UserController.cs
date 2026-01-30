using backend.DTOs.UserDirectory;
using backend.Services.UserDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace backend.Controllers
{
    
    [ApiController]
    [Route("api/[controller]")]
    public class UserController : ControllerBase
    {
        private readonly IUserService _service;
        private readonly IWebHostEnvironment _env;

        public UserController(IUserService service, IWebHostEnvironment env)
        {
            _service = service;
            _env = env;
        }

        [HttpGet]
        [AllowAnonymous]
        public async Task<ActionResult<List<UserDTO>>> GetAll()
        {
            return Ok(await _service.GetAllAsync());
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<UserDTO>> GetById(int id)
        {
            var user = await _service.GetByIdAsync(id);
            if (user == null) return NotFound();
            return Ok(user);
        }

        [HttpPost]
        [AllowAnonymous]
        public async Task<ActionResult<UserDTO>> Create(UserCreateDTO dto)
        {
            var created = await _service.CreateAsync(dto);
            return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
        }
        [Authorize]
        [HttpPut("{id}")]
        public async Task<ActionResult<UserDTO>> Update(
            int id,
            [FromForm] UserUpdateDTO dto,
            IFormFile? profileImage
        )
        {
            if (profileImage != null)
            {
                var uploadsFolder = Path.Combine(_env.WebRootPath, "uploads/profiles");

                if (!Directory.Exists(uploadsFolder))
                    Directory.CreateDirectory(uploadsFolder);

                var fileName = $"{Guid.NewGuid()}{Path.GetExtension(profileImage.FileName)}";
                var filePath = Path.Combine(uploadsFolder, fileName);

                using var stream = new FileStream(filePath, FileMode.Create);
                await profileImage.CopyToAsync(stream);

                dto.ProfileImage = $"/uploads/profiles/{fileName}";
            }

            var updated = await _service.UpdateAsync(id, dto);
            if (updated == null) return NotFound();

            return Ok(updated);
        }

        

        [HttpDelete("{id}")]
        public async Task<ActionResult> Delete(int id)
        {
            var ok = await _service.DeleteAsync(id);
            if (!ok) return NotFound();
            return NoContent();
        }

        [Authorize]
        [HttpGet("{userId}/recommended")]
        public async Task<IActionResult> GetRecommendations(int userId)
        {
            try
            {
                var recommendations = await _service.GetRecommendedUsersAsync(userId);

                if (recommendations == null || !recommendations.Any())
                    return NotFound("Nema dostupnih preporuka.");

                return Ok(recommendations);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Greška kod AI servera: {ex.Message}");
            }
        }
        [Authorize]
        [HttpPost("{id}/recommended/filter")]
        public async Task<IActionResult> FilterRecommendedUsers(int id, [FromBody] RecommendedUserFilterDto filters)
        {
            var users = await _service
                .GetFilteredRecommendedUsersAsync(id, filters);

            return Ok(users);
        }

        [Authorize]
        [HttpPost("search")]
        public async Task<IActionResult> SearchUsersByName(
            [FromBody] UserSearchRequestDto request)
        {
            if (string.IsNullOrWhiteSpace(request.Query))
                return BadRequest("Query parametar je obavezan.");

            var users = await _service.SearchUsersByNameAsync(
                request.CurrentUserId, 
                request.Query,
                request.Filters
            );
            return Ok(users);
        }
        [Authorize]
        [HttpGet("{userId}/blocked")]
        public async Task<IActionResult> GetBlockedUsers(int userId)
        {
            var blockedUsers = await _service.GetBlockedUsersAsync(userId);
            return Ok(blockedUsers);
        }
        [Authorize]
        [HttpGet("{userId}/blockers")]
        public async Task<IActionResult> GetBlockerUsers(int userId)
        {
            var blockerUsers = await _service.GetBlockerUsersAsync(userId);
            return Ok(blockerUsers);
        }
        [Authorize]
        [HttpDelete("{userId}/blocked/{blockedUserId}")]
        public async Task<IActionResult> UnblockUser(int userId, int blockedUserId)
        {
            var result = await _service.UnblockUserAsync(userId, blockedUserId);
            if (!result)
                return NotFound("Korisnik nije pronadjen ili nije blokiran.");

            return NoContent();
        }
        [Authorize]
        [HttpPost("{userId}/blocked/{blockedUserId}")]
        public async Task<IActionResult> BlockUser(int userId, int blockedUserId)
        {
            var result = await _service.BlockUserAsync(userId, blockedUserId);
            if (!result)
                return BadRequest("Neuspešno blokiranje korisnika.");

            return NoContent();
        }
        [Authorize]
        [HttpPost("{userId}/nearby")]
        public async Task<IActionResult> GetNearbyUsers(int userId, [FromBody] NearbyUsersRequestDTO request)
        {
            var users = await _service.GetNearbyUsersAsync(userId, request);
            return Ok(users);
        }

        [Authorize]
        [HttpPut("{userId}/location")]
        public async Task<IActionResult> UpdateUserLocation(int userId, [FromBody] LocationDTO location)
        {
            var result = await _service.UpdateUserLocationAsync(userId, location.Latitude, location.Longitude);

            if (!result)
                return NotFound("Korisnik nije pronađen");

            return NoContent();
        }
        [Authorize]
        [HttpGet("recommend-partners")]
        public async Task<ActionResult<List<RecommendedUsersResponseDto>>> GetRecommendedPartners(
        [FromQuery] int activityTypeId,
        [FromQuery] int? interestId,
        [FromQuery] string gender,
        [FromQuery] int currentUserId,
        [FromQuery] int meetingId)
        {
            var response = await _service.GetRankedPartnersAsync(currentUserId, activityTypeId, interestId, gender, meetingId);
            return Ok(response);
        }
        [Authorize]
        [HttpPut("{id}/activity-status")]
        public async Task<IActionResult> UpdateStatus(int id, UserStatusUpdateDto dto)
        {
            await _service.UpdateActivityStatusAsync(id, dto);
            return NoContent();
        }
        
        [HttpPut("create-profile/{id}")]
        public async Task<ActionResult<UserWithToken>> CreateProfile(
            int id,
            [FromForm] UserUpdateDTO dto,
            IFormFile? profileImage
        )
        {
            if (profileImage != null)
            {
                var uploadsFolder = Path.Combine(_env.WebRootPath, "uploads/profiles");

                if (!Directory.Exists(uploadsFolder))
                    Directory.CreateDirectory(uploadsFolder);

                var fileName = $"{Guid.NewGuid()}{Path.GetExtension(profileImage.FileName)}";
                var filePath = Path.Combine(uploadsFolder, fileName);

                using var stream = new FileStream(filePath, FileMode.Create);
                await profileImage.CopyToAsync(stream);

                dto.ProfileImage = $"/uploads/profiles/{fileName}";
            }

            var updated = await _service.CreateProfile(id, dto);
            if (updated == null) return NotFound();

            return Ok(updated);
        }

        [HttpGet("{id}/is-banned")]
        public async Task<ActionResult<bool>> IsBanned(int id)
        {
            var result = await _service.CheckIfBanned(id);
            return Ok(result);
        }
    }
}