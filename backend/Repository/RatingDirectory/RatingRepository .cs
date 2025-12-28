using backend.Models;
using Microsoft.EntityFrameworkCore;

namespace backend.Repository.RatingDirectory
{
    public class RatingRepository : IRatingRepository
    {
        private readonly AppDbContext _context;

        public RatingRepository(AppDbContext context)
        {
            _context = context;
        }

        //public async Task<UserRating?> GetRatingAsync(int meetingId, int ratedUserId, int raterUserId)
        //{
        //    return await _context.UserRatings
        //        .FirstOrDefaultAsync(r =>
        //            r.MeetingId == meetingId &&
        //            r.RatedUserId == ratedUserId &&
        //            r.RaterUserId == raterUserId);
        //}

        //public async Task<UserRating> CreateRatingAsync(UserRating rating)
        //{
        //    rating.CreatedAt = DateTime.UtcNow;
        //    _context.UserRatings.Add(rating);
        //    await _context.SaveChangesAsync();

        //    await UpdateUserAverageRatingsAsync(rating.RatedUserId);

        //    return rating;
        //}

        //public async Task<UserRating> UpdateRatingAsync(UserRating rating)
        //{
        //    _context.UserRatings.Update(rating);
        //    await _context.SaveChangesAsync();

        //    await UpdateUserAverageRatingsAsync(rating.RatedUserId);

        //    return rating;
        //}

        //public async Task<List<UserRating>> GetRatingsForUserAsync(int userId)
        //{
        //    return await _context.UserRatings
        //        .Where(r => r.RatedUserId == userId)
        //        .ToListAsync();
        //}

        //public async Task UpdateUserAverageRatingsAsync(int userId)
        //{
        //    var ratings = await GetRatingsForUserAsync(userId);

        //    if (ratings.Count == 0)
        //    {
        //        var userr = await _context.Users.FindAsync(userId);
        //        if (userr != null)
        //        {
        //            userr.Rating1 = 0;
        //            userr.Rating2 = 0;
        //            userr.Rating3 = 0;
        //            userr.TotalRatings = 0;
        //            await _context.SaveChangesAsync();
        //        }
        //        return;
        //    }

        //    var avgCommunication = ratings.Average(r => r.CommunicationQuality);
        //    var avgAccuracy = ratings.Average(r => r.AccuracyAndReliability);
        //    var avgTeamWork = ratings.Average(r => r.TeamWork);

        //    var user = await _context.Users.FindAsync(userId);
        //    if (user != null)
        //    {
        //        user.Rating1 = (float)avgCommunication;
        //        user.Rating2 = (float)avgAccuracy;
        //        user.Rating3 = (float)avgTeamWork;
        //        user.TotalRatings = ratings.Count;

        //        Console.WriteLine($"[RATING] Updated user {userId}: R1={user.Rating1:F2}, R2={user.Rating2:F2}, R3={user.Rating3:F2}, Total={user.TotalRatings}");

        //        await _context.SaveChangesAsync();
        //    }
        //}
    }
}
