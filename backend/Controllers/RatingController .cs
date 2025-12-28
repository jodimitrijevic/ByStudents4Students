using Microsoft.AspNetCore.Mvc;
using backend.DTOs.RatingDirectory;
using backend.Services.RatingDirectory;

namespace backend.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class RatingController : ControllerBase
    {
        private readonly IRatingService _service;

        public RatingController(IRatingService service)
        {
            _service = service;
        }

        //[HttpPost]
        //public async Task<ActionResult> SubmitRating([FromBody] RatingCreateDto dto)
        //{
        //    try
        //    {
        //        await _service.SubmitRatingAsync(dto);
        //        return Ok(new { message = "Ocena uspešno sačuvana" });
        //    }
        //    catch (InvalidOperationException ex)
        //    {
        //        return BadRequest(new { error = ex.Message });
        //    }
        //    catch (Exception ex)
        //    {
        //        return StatusCode(500, new { error = "Greška pri čuvanju ocene" });
        //    }
        //}

        //[HttpGet("check")]
        //public async Task<ActionResult<RatingCheckDto>> CheckIfRated(
        //    [FromQuery] int meetingId,
        //    [FromQuery] int ratedUserId,
        //    [FromQuery] int raterUserId)
        //{
        //    var result = await _service.CheckIfRatedAsync(meetingId, ratedUserId, raterUserId);
        //    return Ok(result);
        //}

        //[HttpGet("user/{userId}/summary")]
        //public async Task<ActionResult<UserRatingSummaryDto>> GetUserSummary(int userId)
        //{
        //    var summary = await _service.GetUserRatingSummaryAsync(userId);
        //    return Ok(summary);
        //}
    }
}