using AutoMapper;
using backend.DTOs.MeetingDirectory;
using backend.Models;
using backend.Repository.MeetingDirectory;
using Microsoft.EntityFrameworkCore;

namespace backend.Services.MeetingDirectory
{
    public class MeetingService : IMeetingService
    {
        private readonly IMeetingRepository _repository;
        private readonly IMapper _mapper;
        private readonly AppDbContext _context;
        private readonly string _baseUrl;

        public MeetingService(IMeetingRepository repository, IMapper mapper, AppDbContext context, IConfiguration configuration)
        {
            _repository = repository;
            _mapper = mapper;
            _context = context;
            _baseUrl = configuration.GetValue<string>("Backend:BaseUrl") ?? "";
        }

        public async Task<List<MeetingDetailsDto>> GetAllMeetingsAsync()
        {
            var meetings = await _repository.GetAllAsync();
            return _mapper.Map<List<MeetingDetailsDto>>(meetings);
        }

        public async Task<MeetingViewDTO?> GetMeetingByIdAsync(int id)
        {
            var meeting = await _repository.GetByIdAsync(id);
            if (meeting == null) return null;

            return _mapper.Map<MeetingViewDTO>(meeting);
        }

        public async Task<Meeting> CreateMeetingAsync(MeetingCreateDto meetingDto)
        {
            Console.WriteLine($"[SERVICE] Creating meeting for userId: {meetingDto.UserId}");

            if (meetingDto.GroupType == "1-na-1")
                meetingDto.ParticipantCount = 2;

            var meeting = _mapper.Map<Meeting>(meetingDto);
            var creator = await _context.Users.FindAsync(meetingDto.UserId);
            if (creator == null)
            {
                throw new InvalidOperationException($"Korisnik sa ID {meetingDto.UserId} ne postoji.");
            }

            meeting.UsersNavigation = new List<User> { creator };

            var createdMeeting = await _repository.CreateAsync(meeting);

            return createdMeeting;
        }

        public async Task<bool> UpdateMeetingAsync(int id, MeetingUpdateDto dto)
        {
            var meeting = await _repository.GetByIdAsync(id);
            if (meeting == null) return false;

            meeting.Title = dto.Title;
            meeting.Gender = dto.Gender;
            meeting.TimeFrom = dto.TimeFrom;
            meeting.TimeTo = dto.TimeTo;
            meeting.Date = dto.Date;
            meeting.GroupType = dto.GroupType;
            meeting.ParticipantCount = dto.ParticipantCount;
            meeting.Type = dto.Type;
            meeting.Location = dto.Location.Trim();

            await _repository.UpdateAsync(meeting);
            return true;
        }

        public async Task<bool> DeleteMeetingAsync(int id)
            => await _repository.DeleteAsync(id);

        public async Task<List<MeetingDetailsDto>> GetMeetingHistoryForUserAsync(int userId)
        {
            var meetings = await _repository.GetMeetingHistoryForUserAsync(userId);
            return _mapper.Map<List<MeetingDetailsDto>>(meetings);
        }

        public async Task<List<MeetingViewDTO>> GetActiveMeetingsForUserAsync(int userId)
        {
            var meetings = await _repository.GetActiveMeetingsForUserAsync(userId);
            return meetings.Select(m => _mapper.Map<MeetingViewDTO>(m)).ToList();
        }

        public async Task<MeetingViewUpdateDto?> GetMeetingByIdForUpdateAsync(int id)
        {
            var meeting = await _repository.GetByIdAsync(id);
            return _mapper.Map<MeetingViewUpdateDto>(meeting);
        }

        public async Task<List<MeetingParticipantDto>> GetParticipantsAsync(int meetingId)
        {
            var users = await _repository.GetParticipantsAsync(meetingId);
            var dtos = _mapper.Map<List<MeetingParticipantDto>>(users);

            foreach (var dto in dtos)
            {
                if (!string.IsNullOrEmpty(dto.ProfileImage) && !dto.ProfileImage.StartsWith("http"))
                {
                    dto.ProfileImage = _baseUrl + dto.ProfileImage;
                }
            }

            return dtos;
        }

        public async Task<bool> RemoveParticipantAsync(int meetingId, int userId)
        {
            return await _repository.RemoveParticipantAsync(meetingId, userId);
        }

        public async Task<List<MeetingParticipantDto>> GetRequestsAsync(int meetingId)
        {
            var users = await _repository.GetRequestsAsync(meetingId);
            var dtos = _mapper.Map<List<MeetingParticipantDto>>(users);

            foreach (var dto in dtos)
            {
                if (!string.IsNullOrEmpty(dto.ProfileImage) && !dto.ProfileImage.StartsWith("http"))
                {
                    dto.ProfileImage = _baseUrl + dto.ProfileImage;
                }
            }

            return dtos;
        }

        public async Task<bool> RemoveRequestAsync(int meetingId, int userId)
        {
            return await _repository.RemoveRequestAsync(meetingId, userId);
        }

        public async Task<List<RecommendedMeetingDto>> GetRecommendedMeetingsForUserAsync(int userId)
        {
            var user = await _context.Users
                .Include(u => u.Interests)
                .FirstOrDefaultAsync(u => u.Id == userId);

            if (user == null)
                return new List<RecommendedMeetingDto>();

            var query = _repository.GetOpenMeetingsExcludingUser(userId);

            var recommended = query
                .AsEnumerable()
                .Select(m => new
                {
                    Meeting = m,
                    Score = CalculateScore(m, user, userId)
                })
                .OrderByDescending(x => x.Score)
                .Take(10)
                .Select(x => MapToDto(x.Meeting))
                .ToList();

            return recommended;
        }

        public async Task<List<RecommendedMeetingDto>> GetFilteredRecommendedMeetingsAsync(int userId, RecommendedMeetingFilter filters)
        {
            var user = await _context.Users
                .Include(u => u.Interests)
                .FirstOrDefaultAsync(u => u.Id == userId);

            if (user == null)
                return new List<RecommendedMeetingDto>();

            var query = _repository.GetOpenMeetingsExcludingUser(userId);

            query = ApplyFilters(query, filters);

            var recommended = query
                .AsEnumerable() 
                .Select(m => new
                {
                    Meeting = m,
                    Score = CalculateScore(m, user, userId)
                })
                .OrderByDescending(x => x.Score)
                .Take(10)
                .Select(x => MapToDto(x.Meeting))
                .ToList();

            return recommended;
        }

        private IQueryable<Meeting> ApplyFilters(IQueryable<Meeting> query, RecommendedMeetingFilter filters)
        {
            if (!string.IsNullOrWhiteSpace(filters.Title))
            {
                Console.WriteLine($"Filter Title: {filters.Title}");
                var titleLower = filters.Title.ToLower();
                query = query.Where(m => m.Title != null && m.Title.ToLower().Contains(titleLower));
            }

            if (filters.ActivityTypeId.HasValue)
                query = query.Where(m => m.ActivityTypeId == filters.ActivityTypeId.Value);

            if (filters.SubjectId.HasValue)
                query = query.Where(m => m.SubjectId == filters.SubjectId.Value);

            if (!string.IsNullOrWhiteSpace(filters.Gender))
                query = query.Where(m => m.Gender == filters.Gender);

            if (!string.IsNullOrWhiteSpace(filters.GroupType))
                query = query.Where(m => m.GroupType == filters.GroupType);

            if (filters.IsOnline.HasValue)
            {
                if (filters.IsOnline.Value)
                    query = query.Where(m => m.Location != null && EF.Functions.Like(m.Location.ToLower(), "http%"));
                else
                    query = query.Where(m => m.Location == null || !EF.Functions.Like(m.Location.ToLower(), "http%"));
            }


            if (filters.IsOnline == false && !string.IsNullOrWhiteSpace(filters.Location))
            {
                var locWords = filters.Location.ToLower().Split(' ', StringSplitOptions.RemoveEmptyEntries);

                foreach (var word in locWords)
                {
                    var temp = word;
                    query = query.Where(m => m.Location != null && EF.Functions.Like(m.Location.ToLower(), $"%{temp}%"));
                }
            }

            if (!string.IsNullOrWhiteSpace(filters.Date) && DateOnly.TryParse(filters.Date, out var date))
                query = query.Where(m => m.Date == date);

            if (!string.IsNullOrWhiteSpace(filters.TimeFrom) && TimeOnly.TryParse(filters.TimeFrom, out var timeFrom))
                query = query.Where(m => m.TimeFrom >= timeFrom);

            if (!string.IsNullOrWhiteSpace(filters.TimeTo) && TimeOnly.TryParse(filters.TimeTo, out var timeTo))
                query = query.Where(m => m.TimeTo <= timeTo);

            return query;
        }

        private int CalculateScore(Meeting meeting, User user, int userId)
        {
            int interestScore = user.Interests.Select(i => i.Id)
                .Intersect(meeting.UsersNavigation.SelectMany(u => u.Interests.Select(i => i.Id)))
                .Count();

            int interactionScore = meeting.UsersNavigation
                .SelectMany(u => u.UserRatingRaterUsers.Where(r => r.RaterUserId == userId && r.RatedUserId == u.Id))
                .Sum(r => r.CommunicationQuality + r.AccuracyAndReliability + r.TeamWork);

            return interestScore + interactionScore;
        }

        private RecommendedMeetingDto MapToDto(Meeting m)
        {
            return new RecommendedMeetingDto
            {
                Id = m.Id,
                Title = m.Title,
                ActivityTypeId = m.ActivityTypeId,
                SubjectId = m.SubjectId,
                Gender = m.Gender,
                Location = m.Location,
                GroupType = m.GroupType,
                Date = m.Date,
                TimeFrom = m.TimeFrom,
                TimeTo = m.TimeTo
            };
        }
    }
}