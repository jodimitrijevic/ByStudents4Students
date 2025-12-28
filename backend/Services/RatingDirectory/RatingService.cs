using AutoMapper;
using backend.DTOs.RatingDirectory;
using backend.Models;
using backend.Repository.RatingDirectory;

namespace backend.Services.RatingDirectory
{
    public class RatingService : IRatingService
    {
        private readonly IRatingRepository _repository;
        private readonly IMapper _mapper;

        public RatingService(IRatingRepository repository, IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        //public async Task<UserRating> SubmitRatingAsync(RatingCreateDto dto)
        //{
        //    if (dto.CommunicationQuality < 1 || dto.CommunicationQuality > 5 ||
        //        dto.AccuracyAndReliability < 1 || dto.AccuracyAndReliability > 5 ||
        //        dto.TeamWork < 1 || dto.TeamWork > 5)
        //    {
        //        throw new InvalidOperationException("Ocene moraju biti između 1 i 5");
        //    }

        //    if (dto.RatedUserId == dto.RaterUserId)
        //    {
        //        throw new InvalidOperationException("Ne možete oceniti sami sebe");
        //    }

        //    var existing = await _repository.GetRatingAsync(
        //        dto.MeetingId,
        //        dto.RatedUserId,
        //        dto.RaterUserId
        //    );

        //    if (existing != null)
        //    {
        //        existing.CommunicationQuality = dto.CommunicationQuality;
        //        existing.AccuracyAndReliability = dto.AccuracyAndReliability;
        //        existing.TeamWork = dto.TeamWork;

        //        return await _repository.UpdateRatingAsync(existing);
        //    }
        //    else
        //    {
        //        var rating = _mapper.Map<UserRating>(dto);
        //        return await _repository.CreateRatingAsync(rating);
        //    }
        //}

        //public async Task<RatingCheckDto> CheckIfRatedAsync(int meetingId, int ratedUserId, int raterUserId)
        //{
        //    var existing = await _repository.GetRatingAsync(meetingId, ratedUserId, raterUserId);

        //    return new RatingCheckDto
        //    {
        //        MeetingId = meetingId,
        //        RatedUserId = ratedUserId,
        //        RaterUserId = raterUserId,
        //        HasRated = existing != null,
        //        ExistingRating = existing != null ? _mapper.Map<RatingCreateDto>(existing) : null
        //    };
        //}

        //public async Task<UserRatingSummaryDto> GetUserRatingSummaryAsync(int userId)
        //{
        //    var ratings = await _repository.GetRatingsForUserAsync(userId);

        //    if (ratings.Count == 0)
        //    {
        //        return new UserRatingSummaryDto
        //        {
        //            UserId = userId,
        //            CommunicationQuality = 0,
        //            AccuracyAndReliability = 0,
        //            TeamWork = 0,
        //            TotalRatings = 0,
        //            OverallAverage = 0
        //        };
        //    }

        //    var avgComm = (float)ratings.Average(r => r.CommunicationQuality);
        //    var avgAcc = (float)ratings.Average(r => r.AccuracyAndReliability);
        //    var avgTeam = (float)ratings.Average(r => r.TeamWork);

        //    return new UserRatingSummaryDto
        //    {
        //        UserId = userId,
        //        CommunicationQuality = avgComm,
        //        AccuracyAndReliability = avgAcc,
        //        TeamWork = avgTeam,
        //        TotalRatings = ratings.Count,
        //        OverallAverage = (avgComm + avgAcc + avgTeam) / 3
        //    };
        //}
    }
}
