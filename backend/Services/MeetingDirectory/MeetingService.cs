using AutoMapper;
using backend.DTOs.MeetingDirectory;
using backend.Models;
using backend.Repository.MeetingDirectory;
using Microsoft.EntityFrameworkCore;
using backend.Extensions;
using backend.Hubs;
using Microsoft.AspNetCore.SignalR;

namespace backend.Services.MeetingDirectory
{
    public class MeetingService : IMeetingService
    {
        private readonly IMeetingRepository _repository;
        private readonly IMapper _mapper;
        private readonly AppDbContext _context;
        private readonly string _baseUrl;
        private readonly IHttpContextAccessor _httpContextAccessor;
        private readonly IHubContext<ChatHub> _chatHubContext;

        public MeetingService(IMeetingRepository repository, IMapper mapper, AppDbContext context, IConfiguration configuration, IHttpContextAccessor httpContextAccessor, IHubContext<ChatHub> chatHubContext)
        {
            _repository = repository;
            _mapper = mapper;
            _context = context;
            _baseUrl = configuration.GetValue<string>("Backend:BaseUrl") ?? "";
            _httpContextAccessor = httpContextAccessor;
            _chatHubContext = chatHubContext;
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

            if (user == null) return new List<RecommendedMeetingDto>();

            var openMeetings = await _repository.GetOpenMeetingsExcludingUserAsync(userId);

            var recommended = openMeetings
                .Select(m =>
                {
                    int interestScore = user.Interests.Select(i => i.Id)
                                        .Intersect(m.UsersNavigation.SelectMany(u => u.Interests.Select(i => i.Id)))
                                        .Count();

                    int interactionScore = m.UsersNavigation
                        .SelectMany(u => u.UserRatingRaterUsers
                                            .Where(r => r.RaterUserId == userId && r.RatedUserId == u.Id))
                        .Sum(r => r.CommunicationQuality + r.AccuracyAndReliability + r.TeamWork);

                    int totalScore = interestScore + interactionScore;

                    return new { Meeting = m, Score = totalScore };
                })
                .OrderByDescending(x => x.Score) 
                .Take(10)                       
                .Select(x => new RecommendedMeetingDto
                {
                    Id = x.Meeting.Id,
                    Title = x.Meeting.Title,
                    Type = x.Meeting.Type,
                    Subject = x.Meeting.Subject?.Name,
                    Location = x.Meeting.Location,
                    Date = x.Meeting.Date,
                    TimeFrom = x.Meeting.TimeFrom,
                    TimeTo = x.Meeting.TimeTo,
                    ParticipantCount = x.Meeting.ParticipantCount
                })
                .ToList();

            return recommended;
        }

        public async Task<List<RecommendedMeetingDto>> GetFilteredRecommendedMeetingsAsync(int userId, RecommendedMeetingFilter filters)
        {
            var recommendedMeetings = await GetRecommendedMeetingsForUserAsync(userId);

            var query = recommendedMeetings.AsQueryable();

            if (!string.IsNullOrEmpty(filters.Type))
                query = query.Where(m => m.Type == filters.Type);

            if (!string.IsNullOrEmpty(filters.Subject))
                query = query.Where(m => m.Subject != null && m.Subject.Contains(filters.Subject));

            if (!string.IsNullOrEmpty(filters.Location))
                query = query.Where(m => m.Location != null && m.Location.Contains(filters.Location));

            if (filters.DateFrom.HasValue)
                query = query.Where(m => m.Date >= filters.DateFrom.Value);

            if (filters.DateTo.HasValue)
                query = query.Where(m => m.Date <= filters.DateTo.Value);

            if (filters.MinParticipants.HasValue)
                query = query.Where(m => m.ParticipantCount >= filters.MinParticipants.Value);

            if (filters.MaxParticipants.HasValue)
                query = query.Where(m => m.ParticipantCount <= filters.MaxParticipants.Value);

            return query.ToList();
        }

        public async Task<bool> IsUserMeetingMemberAsync( int meetingId)
        {
            var user = _httpContextAccessor.HttpContext?.User;

            if (user == null) return false;

            int userId = user.GetUserId();
            return await _repository.IsUserMeetingMemberAsync(userId, meetingId);
        }
        public async Task AddUserToPublicMeetingNavigationAsync(int meetingId)
        {
            var user = _httpContextAccessor.HttpContext?.User;
            if (user == null) throw new UnauthorizedAccessException();

            int userId = user.GetUserId();

            await _repository.AddUserToPublicMeetingNavigationAsync(meetingId, userId);

            
            await NotifyUserToJoinChatGroupAsync(userId, meetingId);
        }
        private async Task NotifyUserToJoinChatGroupAsync(int userId, int meetingId)
        {
            try
            {
                await _chatHubContext.Clients.User(userId.ToString())
                    .SendAsync("JoinMeetingGroup", new { MeetingId = meetingId });
            }
            catch (Exception)
            {
                //(OnConnectedAsync) ponovo ?
            }
        }
    }
}