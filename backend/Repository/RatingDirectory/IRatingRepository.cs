using backend.Models;

namespace backend.Repository.RatingDirectory
{
    public interface IRatingRepository
    {
        Task<UserRating?> GetRatingAsync(int meetingId, int ratedUserId, int raterUserId);
        Task<UserRating> CreateRatingAsync(UserRating rating);
        Task<UserRating> UpdateRatingAsync(UserRating rating);
        Task<List<UserRating>> GetRatingsForUserAsync(int userId);
        Task UpdateUserAverageRatingsAsync(int userId);
    }
}
