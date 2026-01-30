using backend.DTOs.RatingDirectory;
using backend.Models;

namespace backend.Services.RatingDirectory
{
    public interface IRatingService
    {
        Task<UserRating> SubmitRatingAsync(RatingCreateDto dto);
        Task<RatingCheckDto> CheckIfRatedAsync(int meetingId, int ratedUserId, int raterUserId);
        Task<UserRatingSummaryDto> GetUserRatingSummaryAsync(int userId);
    }
}
