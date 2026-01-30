using AutoMapper;
using backend.DTOs.UserDirectory;
using backend.Hubs;
using backend.Models;
using backend.Repository.UserDirectory;
using backend.Services.AuthDirectory;
using Microsoft.AspNetCore.SignalR;
using Microsoft.EntityFrameworkCore;

namespace backend.Services.UserDirectory
{
    public class UserService : IUserService
    {
        private readonly IUserRepository _repository;
        private readonly IMapper _mapper;
        private readonly AppDbContext _context;
        private readonly string _baseUrl;
        private readonly IHttpClientFactory _httpClientFactory;
        private readonly IHubContext<ChatHub> _hubContext;
        private readonly IAuthService _authService;
        public UserService(IUserRepository repository, IMapper mapper, AppDbContext context, IHttpClientFactory httpClientFactory, IConfiguration configuration, IHubContext<ChatHub> hubContext, IAuthService authService)
        {
            _repository = repository;
            _mapper = mapper;
            _context = context;
            _baseUrl = configuration.GetValue<string>("Backend:BaseUrl") ?? "";
            _httpClientFactory = httpClientFactory;
            _hubContext = hubContext;
            _authService = authService;
        }

        public async Task<List<UserDTO>> GetAllAsync()
        {
            var users = await _repository.GetAllAsync();
            return _mapper.Map<List<UserDTO>>(users);
        }

        public async Task<UserDTO?> GetByIdAsync(int id)
        {
            var user = await _repository.GetByIdAsync(id);
            if (user == null) return null;

            var userDto = _mapper.Map<UserDTO>(user);

            if (!string.IsNullOrEmpty(userDto.ProfileImage) && !userDto.ProfileImage.StartsWith("http"))
            {
                userDto.ProfileImage = _baseUrl.TrimEnd('/') + "/" + userDto.ProfileImage.TrimStart('/');
            }

            return userDto;
        }

        public async Task<UserDTO> CreateAsync(UserCreateDTO dto)
        {
            var user = _mapper.Map<User>(dto);
            user.Rating1 = 3;
            user.Rating2 = 3;
            user.Rating3 = 3;

            if (dto.InterestIds.Any())
            {
                user.Interests = await _context.Interests
                    .Where(i => dto.InterestIds.Contains(i.Id))
                    .ToListAsync();
            }

            var created = await _repository.AddAsync(user);
            return _mapper.Map<UserDTO>(created);
        }

        public async Task<UserDTO?> UpdateAsync(int id, UserUpdateDTO dto)
        {
            var user = await _repository.GetByIdAsync(id);
            if (user == null) return null;

            _mapper.Map(dto, user);

            if (!string.IsNullOrEmpty(dto.ProfileImage))
            {
                user.ProfileImage = dto.ProfileImage;
            }

            if (dto.InterestIds != null)
            {
                user.Interests.Clear();

                var interests = await _context.Interests
                    .Where(i => dto.InterestIds.Contains(i.Id))
                    .ToListAsync();

                foreach (var interest in interests)
                {
                    user.Interests.Add(interest);
                }
            }

            await _repository.UpdateAsync(user);
            return _mapper.Map<UserDTO>(user);
        }

        public async Task<bool> DeleteAsync(int id)
        {
            return await _repository.DeleteAsync(id);
        }

        public async Task<List<RecommendedUserDto>> GetRecommendedUsersAsync(int userId)
        {
            var currentUser = await _repository.GetByIdAsync(userId);
            if (currentUser == null) return new List<RecommendedUserDto>();

            var candidates = await _repository.GetRecommendedCandidatesAsync(userId);
            if (!candidates.Any()) return new List<RecommendedUserDto>();

            var allInterests = await _context.Interests.Select(i => i.Id).ToListAsync();
            var allActivityTypes = await _context.InterestCategories.Select(c => c.Id).ToListAsync();

            var aiRequest = new AiRecommendationRequest
            {
                CurrentUser = new UserAiVector
                {
                    UserId = currentUser.Id,
                    Vector = CreateAiVector(currentUser, allInterests, allActivityTypes)
                },
                Candidates = candidates.Select(c => new UserAiVector
                {
                    UserId = c.Id,
                    Vector = CreateAiVector(c, allInterests, allActivityTypes)
                }).ToList()
            };

            List<AiScoreResponse> aiScores = new List<AiScoreResponse>();

            try
            {
                var client = _httpClientFactory.CreateClient("AiServiceClient");

                var response = await client.PostAsJsonAsync("recommend", aiRequest);

                if (response.IsSuccessStatusCode)
                {
                    aiScores = await response.Content.ReadFromJsonAsync<List<AiScoreResponse>>();
                }
            }
            catch (Exception ex)
            {
                Console.WriteLine($"AI Server Error: {ex.Message}");
            }

            var result = new List<RecommendedUserDto>();
            foreach (var candidate in candidates)
            {
                var dto = _mapper.Map<RecommendedUserDto>(candidate);

                var aiResult = aiScores.FirstOrDefault(x => x.userId == candidate.Id);
                dto.MatchScore = aiResult?.matchScore ?? 0;
                int sharedMeetingsCount = candidate.Meetings
                    .Count(m => currentUser.Meetings.Any(um => um.Id == m.Id));

                double ratingBonus = candidate.UserRatingRatedUsers
                    .Where(r => r.RaterUserId == userId)
                    .Sum(r => (r.CommunicationQuality +
                               r.AccuracyAndReliability +
                               r.TeamWork) / 15.0);

                dto.MatchScore += sharedMeetingsCount * 0.5 + ratingBonus * 2;

                if (!string.IsNullOrEmpty(dto.ProfileImage) && !dto.ProfileImage.StartsWith("http"))
                {
                    dto.ProfileImage = _baseUrl + dto.ProfileImage;
                }

                result.Add(dto);
            }

            var recommended = result
                .Where(r => r.MatchScore > 22)
                .OrderByDescending(r => r.MatchScore)
                .ToList();

            if (!recommended.Any())
            {
                recommended = result
                    .OrderByDescending(r => r.MatchScore)
                    .ToList();
            }

            return recommended;
        }

        private List<double> CreateAiVector(User user, List<int> allPossibleInterests, List<int> allPossibleActivityTypes)
        {
            var vector = new List<double>();

            vector.Add((user.Faculty?.CityId ?? 0) / 100.0);
            vector.Add((user.FacultyId ?? 0) / 100.0);
            vector.Add((user.StudyProgramId ?? 0) / 100.0);

            foreach (var interestId in allPossibleInterests)
            {
                vector.Add(user.Interests.Any(i => i.Id == interestId) ? 1.0 : 0.0);
            }

            foreach (var typeId in allPossibleActivityTypes)
            {
                bool hasParticipated = user.Meetings.Any(m => m.ActivityTypeId == typeId);
                vector.Add(hasParticipated ? 1.0 : 0.0);
            }

            double avgRating = ((user.Rating1 ?? 0) + (user.Rating2 ?? 0) + (user.Rating3 ?? 0)) / 15.0;
            vector.Add(avgRating);

            return vector;
        }

        public async Task<List<RecommendedUserDto>> GetFilteredRecommendedUsersAsync(int userId, RecommendedUserFilterDto filters)
        {
            var current = await _repository.GetByIdAsync(userId);
            if (current == null)
                return new List<RecommendedUserDto>();

            var users = await _repository.GetFilteredUsersAsync(userId, filters);

            var rankedUsers = users
                .Select(u => new
                {
                    User = u,
                    Score = CalculateMatchScore(u, current)
                })
                .Where(x => x.Score >= 0)              
                .OrderByDescending(x => x.Score)
                .Select(x => x.User)
                .ToList();

            return rankedUsers
                .Select(u =>
                {
                    var dto = _mapper.Map<RecommendedUserDto>(u);
                    dto.MatchScore = CalculateMatchScore(u, current);
                    if (!string.IsNullOrWhiteSpace(dto.ProfileImage) && !dto.ProfileImage.StartsWith("http"))
                    {
                        dto.ProfileImage = _baseUrl.TrimEnd('/') + dto.ProfileImage;
                    }
                    return dto;
                })
                .ToList();
        }


        private int CalculateMatchScore(User candidate, User current)
        {
            int score = 0;

            if (candidate.Faculty.CityId == current.Faculty.CityId)
                score += 15;

            if (candidate.FacultyId == current.FacultyId)
                score += 30;

            if (candidate.StudyProgramId == current.StudyProgramId)
                score += 40;

            score += candidate.Interests
                .Where(i => i.InterestCategoryId == 1)
                .Select(i => i.Id)
                .Intersect(current.Interests
                    .Where(x => x.InterestCategoryId == 1)
                    .Select(x => x.Id))
                .Count() * 5;

            score += candidate.Interests
                .Where(i => i.InterestCategoryId == 2)
                .Select(i => i.Id)
                .Intersect(current.Interests
                    .Where(x => x.InterestCategoryId == 2)
                    .Select(x => x.Id))
                .Count() * 5;

            score += candidate.Interests
                .Where(i => i.InterestCategoryId == 3)
                .Select(i => i.Id)
                .Intersect(current.Interests
                    .Where(x => x.InterestCategoryId == 3)
                    .Select(x => x.Id))
                .Count() * 5;

            return score;
        }

        public async Task<List<BlockedUserDTO>> GetBlockedUsersAsync(int userId)
        {
            var blockedUsers = await _repository.GetBlockedUsersAsync(userId);
            var dtos = _mapper.Map<List<BlockedUserDTO>>(blockedUsers);

            foreach (var dto in dtos)
            {
                if (!string.IsNullOrWhiteSpace(dto.ProfileImage) && !dto.ProfileImage.StartsWith("http"))
                {
                    dto.ProfileImage = _baseUrl.TrimEnd('/') + dto.ProfileImage;
                }
            }

            return dtos;

        }

        public async Task<List<BlockedUserDTO>> GetBlockerUsersAsync(int userId)
        {
            var blockerUsers = await _repository.GetBlockerUsersAsync(userId);
            return _mapper.Map<List<BlockedUserDTO>>(blockerUsers);
        }

        public async Task<bool> UnblockUserAsync(int userId, int blockedUserId)
        {
            var success = await _repository.UnblockUserAsync(userId, blockedUserId);
            if (success)
            {
                await _hubContext.Clients.User(userId.ToString()).SendAsync("UpdateChatList");
                await _hubContext.Clients.User(blockedUserId.ToString()).SendAsync("UpdateChatList");
            }

            return success;
        }


        public async Task<bool> BlockUserAsync(int userId, int blockedUserId)
        {
            var success = await _repository.BlockUserAsync(userId, blockedUserId);

            if (success)
            {
                await _hubContext.Clients.User(userId.ToString()).SendAsync("UpdateChatList");
                await _hubContext.Clients.User(blockedUserId.ToString()).SendAsync("UpdateChatList");
            }

            return success;
        }

        public async Task<List<NearbyUserDTO>> GetNearbyUsersAsync(int userId, NearbyUsersRequestDTO request)
        {
            var currentUser = await _repository.GetByIdAsync(userId);
            if (currentUser == null)
                return new List<NearbyUserDTO>();

            var users = await _repository.GetUsersInRadiusAsync(
                userId,
                request.Latitude,
                request.Longitude,
                request.RadiusKm,
                request.Filters
            );

            var nearbyUsers = new List<NearbyUserDTO>();

            foreach (var user in users)
            {
                var distance = CalculateDistance(
                    request.Latitude,
                    request.Longitude,
                    user.Latitude!.Value,
                    user.Longitude!.Value
                );

                if (distance <= request.RadiusKm)
                {
                    nearbyUsers.Add(new NearbyUserDTO
                    {
                        Id = user.Id,
                        FirstName = user.FirstName ?? "",
                        LastName = user.LastName ?? "",
                        ProfileImage = !string.IsNullOrEmpty(user.ProfileImage) && !user.ProfileImage.StartsWith("http")
                            ? _baseUrl.TrimEnd('/') + user.ProfileImage
                            : user.ProfileImage,
                        Latitude = user.Latitude.Value,
                        Longitude = user.Longitude.Value,
                        DistanceKm = Math.Round(distance, 2),
                        MatchScore = CalculateMatchScore(user, currentUser),
                        FacultyName = user.Faculty?.Name,
                        StudyProgramName = user.StudyProgram?.Name
                    });
                }
            }

            return nearbyUsers
                .OrderBy(u => u.DistanceKm)
                .ThenByDescending(u => u.MatchScore)
                .ToList();
        }

        private double CalculateDistance(double lat1, double lon1, double lat2, double lon2)
        {
            const double R = 6371;

            var lat = ToRadians(lat2 - lat1);
            var lon = ToRadians(lon2 - lon1);

            var a = Math.Sin(lat / 2) * Math.Sin(lat / 2) +
                    Math.Cos(ToRadians(lat1)) * Math.Cos(ToRadians(lat2)) *
                    Math.Sin(lon / 2) * Math.Sin(lon / 2);

            var c = 2 * Math.Atan2(Math.Sqrt(a), Math.Sqrt(1 - a));

            return R * c;
        }

        private double ToRadians(double degrees)
        {
            return degrees * Math.PI / 180;
        }
        public async Task<bool> UpdateUserLocationAsync(int userId, double latitude, double longitude)
        {
            return await _repository.UpdateUserLocationAsync(userId, latitude, longitude);
        }

        public async Task<RecommendedUsersResponseDto> GetRankedPartnersAsync(int currentUserId, int activityTypeId, int? interestId, string gender,int meetingId)
        {

            var meeting = await _context.Meetings
                .Include(m => m.UsersNavigation)
                .Include(m => m.Users)
                .FirstOrDefaultAsync(m => m.Id == meetingId);

            if (meeting == null)
            {
                return new RecommendedUsersResponseDto { Users = new List<RecommendedUserDto>(), AvailableSlots = 0 };
            }

            var participantsIds = meeting.UsersNavigation.Select(u => u.Id);
            var invitedIds = meeting.Users.Select(u => u.Id);
            var busyUserIds = participantsIds.Union(invitedIds).ToList();
            var recommendedUsers = await GetRecommendedUsersAsync(currentUserId);

            if (recommendedUsers == null || !recommendedUsers.Any())
            {
                return new RecommendedUsersResponseDto { Users = new List<RecommendedUserDto>(), AvailableSlots = 0 };
            }

            var baseFilteredList = recommendedUsers.Where(u => !busyUserIds.Contains(u.UserId)).ToList();
            var filteredResult = baseFilteredList.AsEnumerable();

            if (activityTypeId > 0)
            {
                var validUserIds = await _context.Users
                    .Where(u => u.Interests.Any(i => i.Id == activityTypeId))
                    .Select(u => u.Id)
                    .ToListAsync();

                filteredResult = filteredResult.Where(u => validUserIds.Contains(u.UserId));
            }

            if (!string.IsNullOrEmpty(gender) && gender != "Nije bitno")
            {
                filteredResult = filteredResult.Where(u => u.Gender == gender);
            }

            if (interestId.HasValue && interestId.Value > 0)
            {
                var validUserIdsWithInterest = await _context.Users
                    .Where(u => u.Interests.Any(i => i.Id == interestId.Value))
                    .Select(u => u.Id)
                    .ToListAsync();

                filteredResult = filteredResult.Where(u => validUserIdsWithInterest.Contains(u.UserId));
            }

            var finalUserList = filteredResult.ToList();
            if (!finalUserList.Any())
            {
                finalUserList = baseFilteredList;
            }

            int availableSlots = 0;
            if (meeting != null)
            {
                int occupied = meeting.UsersNavigation.Count;
                int pending = meeting.Users.Count;
                
                availableSlots = meeting.ParticipantCount - (occupied + pending);
            }

            return new RecommendedUsersResponseDto
            {
                Users = finalUserList,
                AvailableSlots = availableSlots > 0 ? availableSlots : 0
            };
        }

        public async Task UpdateActivityStatusAsync(int userId, UserStatusUpdateDto dto)
        {
            var user = await _repository.GetByIdAsync(userId);
            if (user == null)
                throw new KeyNotFoundException($"User sa ID={userId} ne postoji.");

            user.Status = dto.Status;

            await _repository.UpdateAsync(user);
        }
        public async Task<List<RecommendedUserDto>> SearchUsersByNameAsync(int currentUserId, string query, RecommendedUserFilterDto? filters = null)
        {
            var currentUser = await _repository.GetByIdAsync(currentUserId);
            if (currentUser == null)
                return new List<RecommendedUserDto>();

            var users = await _repository.SearchUsersByNameAsync(currentUserId, query, filters);

            if (!users.Any())
                return new List<RecommendedUserDto>();

            var result = new List<RecommendedUserDto>();
            foreach (var user in users)
            {
                var dto = _mapper.Map<RecommendedUserDto>(user);
                dto.MatchScore = CalculateMatchScore(user, currentUser);

                if (!string.IsNullOrWhiteSpace(dto.ProfileImage) && !dto.ProfileImage.StartsWith("http"))
                {
                    dto.ProfileImage = _baseUrl.TrimEnd('/') + dto.ProfileImage;
                }

                result.Add(dto);
            }

            return result
                .OrderByDescending(r => r.MatchScore)
                .ToList();
        }

        public async Task<UserWithToken?> CreateProfile(int id, UserUpdateDTO dto)
        {
            var user = await _repository.GetByIdAsync(id);
            if (user == null) return null;

            _mapper.Map(dto, user);

            if (!string.IsNullOrEmpty(dto.ProfileImage))
            {
                user.ProfileImage = dto.ProfileImage;
            }

            if (dto.InterestIds != null)
            {
                user.Interests.Clear();

                var interests = await _context.Interests
                    .Where(i => dto.InterestIds.Contains(i.Id))
                    .ToListAsync();

                foreach (var interest in interests)
                {
                    user.Interests.Add(interest);
                }
            }

            await _repository.UpdateAsync(user);

            var response = _mapper.Map<UserWithToken>(user);
            var tokenData = await _authService.CreateTokenResponse(user);

            response.AccessToken = tokenData.AccessToken;
            response.RefreshToken = tokenData.RefreshToken;

            return response;
        }

        public async Task<bool> CheckIfBanned(int userId)
        {
            return await _repository.IsUserBannedAsync(userId);
        }
    }
}