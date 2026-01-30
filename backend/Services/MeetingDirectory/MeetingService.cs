using AutoMapper;
using backend.DTOs.MeetingDirectory;
using backend.Models;
using backend.Repository.MeetingDirectory;
using Microsoft.EntityFrameworkCore;
using backend.Extensions;
using backend.Hubs;
using Microsoft.AspNetCore.SignalR;
using System.Net.Http.Json;
using System.Collections.Generic;
using System.Linq;
using backend.DTOs.UserDirectory;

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
        private readonly IHttpClientFactory _httpClientFactory;

        public MeetingService(IMeetingRepository repository, IMapper mapper, AppDbContext context, IConfiguration configuration, IHttpContextAccessor httpContextAccessor, IHubContext<ChatHub> chatHubContext, IHttpClientFactory httpClientFactory)
        {
            _repository = repository;
            _mapper = mapper;
            _context = context;
            _baseUrl = configuration.GetValue<string>("Backend:BaseUrl") ?? "";
            _httpContextAccessor = httpContextAccessor;
            _chatHubContext = chatHubContext;
            _httpClientFactory = httpClientFactory;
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
            var dtos = _mapper.Map<List<MeetingDetailsDto>>(meetings);

            foreach (var dto in dtos)
            {
                var interest = await _context.Interests.FindAsync(dto.ActivityTypeId);
                dto.ActivityTypeName = interest?.Name ?? "Nepoznato";
            }

            return dtos;
        }

        public async Task<MeetingHistoryDetailsDto?> GetMeetingHistoryDetailsByIdAsync(int id)
        {
            var meeting = await _repository.GetByIdAsync(id);
            if (meeting == null) return null;

            var dto = _mapper.Map<MeetingHistoryDetailsDto>(meeting);

            var interest = await _context.Interests.FindAsync(dto.ActivityTypeId);
            dto.ActivityTypeName = interest?.Name ?? "Nepoznato";

            return dto;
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
                .Include(u => u.BlockedUsers)
                .FirstOrDefaultAsync(u => u.Id == userId);

            if (user == null)
                return new List<RecommendedMeetingDto>();

            var openMeetings = await _repository.GetOpenMeetingsExcludingUserAsync(userId);
            if (!openMeetings.Any()) return new List<RecommendedMeetingDto>();

            var filteredMeetings = openMeetings
                .Where(m =>
                    m.UsersNavigation.All(u => !user.BlockedUsers.Contains(u)) &&
                    m.UsersNavigation.Count < m.ParticipantCount           
                )
                .ToList();


            if (!filteredMeetings.Any())
                return new List<RecommendedMeetingDto>();

            var allInterests = await _context.Interests.OrderBy(i => i.Id).Select(i => i.Id).ToListAsync();
            var allActivityTypes = await _context.InterestCategories.OrderBy(c => c.Id).Select(c => c.Id).ToListAsync();

            var aiRequest = new RecommendationRequest
            {
                currentUser = new UserVectorModel
                {
                    userId = user.Id,
                    vector = CreateAiVector(user, allInterests, allActivityTypes)
                },
                candidates = filteredMeetings.Select(m => new UserVectorModel
                {
                    userId = m.Id,
                    vector = CreateMeetingVector(m, allInterests,allActivityTypes)
                }).ToList()
            };

            List<RecommendationResponse> aiScores = new List<RecommendationResponse>();
            try
            {
                var client = _httpClientFactory.CreateClient("AiServiceClient");
                var response = await client.PostAsJsonAsync("recommend", aiRequest);
                if (response.IsSuccessStatusCode)
                {
                    aiScores = await response.Content.ReadFromJsonAsync<List<RecommendationResponse>>();
                }
            }
            catch (Exception ex) { Console.WriteLine($"AI Server Error (Meetings): {ex.Message}"); }

            var result = new List<RecommendedMeetingDto>();
            foreach (var m in filteredMeetings)
            {
                var aiResult = aiScores.FirstOrDefault(x => x.userId == m.Id);
                double aiScore = aiResult?.matchScore ?? 0;

               double interactionBonus = m.UsersNavigation
                    .SelectMany(u => u.UserRatingRatedUsers
                        .Where(r => r.RaterUserId == userId)) 
                    .Sum(r => (double)(r.CommunicationQuality +
                                    r.AccuracyAndReliability +
                                    r.TeamWork) / 15.0);

                result.Add(new RecommendedMeetingDto
                {
                    Id = m.Id,
                    Title = m.Title,
                    Type = m.Type,
                    MatchScore = aiScore + (interactionBonus * 10),
                    SubjectId = m.SubjectId,
                    Location = m.Location,
                    Date = m.Date,
                    TimeFrom = m.TimeFrom,
                    TimeTo = m.TimeTo,
                    ParticipantCount = m.ParticipantCount
                });
            }

            var finalResult = result.Where(r => r.MatchScore > 22)
                        .OrderByDescending(r => r.MatchScore)
                        .ToList();

            if (!finalResult.Any())
            {
                finalResult = result.OrderBy(r => r.Date)
                                    .ThenBy(r => r.TimeFrom)
                                    .ToList();
            }

            return finalResult;
        }

        private List<double> CreateMeetingVector(Meeting meeting, List<int> allInterests, List<int> allActivityTypes)
        {
            var vector = new List<double>();

            var facultyId = meeting.User?.FacultyId ?? 0;
            vector.Add(facultyId / 100.0);

            foreach (var interestId in allInterests)
            {
                bool isMatch = meeting.ActivityTypeId == interestId ||
                            (meeting.User != null && meeting.User.Interests.Any(ui => ui.Id == interestId));
                vector.Add(isMatch ? 1.0 : 0.0);
            }
            
            foreach (var catId in allActivityTypes)
            {
                bool isCatMatch = meeting.ActivityTypeId == catId; 
                vector.Add(isCatMatch ? 1.0 : 0.0);
            }

            double ratingAvg = 0;
            if (meeting.User != null)
            {
                ratingAvg = ((meeting.User.Rating1 ?? 0.0f) +
                            (meeting.User.Rating2 ?? 0.0f) +
                            (meeting.User.Rating3 ?? 0.0f)) / 3.0;
            }
            vector.Add(ratingAvg);

            return vector;
        }

        private List<double> CreateAiVector(User user, List<int> allInterests, List<int> allActivityTypes)
        {
            var vector = new List<double>();
            
            vector.Add((user.FacultyId ?? 0) / 100.0);
            
            foreach (var id in allInterests)
            {
                vector.Add(user.Interests.Any(i => i.Id == id) ? 1.0 : 0.0);
            }
            
            foreach (var catId in allActivityTypes) 
            { 
                bool userHasInterestInCategory = user.Interests.Any(i => i.InterestCategoryId == catId);
                vector.Add(userHasInterestInCategory ? 1.0 : 0.0); 
            }
            double rating = ((user.Rating1 ?? 0.0) + (user.Rating2 ?? 0.0) + (user.Rating3 ?? 0.0)) / 3.0;
            vector.Add(rating);
            
            return vector;
        }

        public async Task<List<RecommendedMeetingDto>> GetFilteredRecommendedMeetingsAsync(int userId, RecommendedMeetingFilter filters)
        {
            var query = _repository.GetOpenMeetingsExcludingUserQuery(userId);
            query = ApplyFilters(query, filters);

            var filteredMeetings = await query.ToListAsync();

            if (filteredMeetings.Any())
            {
                return filteredMeetings
                    .Select(m => _mapper.Map<RecommendedMeetingDto>(m))
                    .ToList();
            }
            else
            {
                var recommended = await GetRecommendedMeetingsForUserAsync(userId);

                if (!recommended.Any())
                    return new List<RecommendedMeetingDto>();

                var recommendedIds = recommended.Select(r => r.Id).ToHashSet();

                var recommendedQuery = _repository.GetOpenMeetingsExcludingUserQuery(userId);

                var recommendedMeetings = await recommendedQuery
                    .Where(m => recommendedIds.Contains(m.Id))
                    .ToListAsync();

                var result = recommendedMeetings
                    .Select(m =>
                    {
                        var dto = _mapper.Map<RecommendedMeetingDto>(m);
                        dto.MatchScore = recommended.First(r => r.Id == m.Id).MatchScore;
                        return dto;
                    })
                    .OrderByDescending(m => m.MatchScore)
                    .ToList();

                return result;
            }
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
        public async Task<bool> InviteUsersAsync(InviteRequest request)
        {
            return await _repository.InviteUsersToMeetingAsync(request.MeetingId, request.UserIds);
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

            var meeting = await _repository.GetByIdAsync(meetingId);
            if (meeting == null) throw new Exception("Sastanak ne postoji.");

            if (meeting.UsersNavigation.Count >= meeting.ParticipantCount)
            {
                throw new InvalidOperationException("Sastanak je već popunjen.");
            }

            await _repository.AddUserToPublicMeetingNavigationAsync(meetingId, userId);

            
            await NotifyUserToJoinChatGroupAsync(userId, meetingId);
        }

        public async Task AddUserToPrivateMeetingNavigationAsync(int meetingId)
        {
            var user = _httpContextAccessor.HttpContext?.User;
            if (user == null) throw new UnauthorizedAccessException();

            int userId = user.GetUserId();

            var meeting = await _repository.GetByIdAsyncInv(meetingId);
            if (meeting == null) throw new Exception("Sastanak ne postoji.");

            if (meeting.UsersNavigation.Count >= meeting.ParticipantCount)
            {
                throw new InvalidOperationException("Sastanak je već popunjen, ne možete prihvatiti pozivnicu.");
            }

            //if ( !meeting.Users.Any(u => u.Id == userId))
            //{
            //    Console.WriteLine("SSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSS");
            //    throw new InvalidOperationException("Korisniku je opozvan poziv.");
            //}
            var invitedUser = meeting.Users.FirstOrDefault(u => u.Id == userId);
            if (invitedUser == null)
                throw new InvalidOperationException("Korisniku je opozvan poziv.");

            await _repository.AddUserToPrivateMeetingNavigationAsync(meetingId, userId);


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