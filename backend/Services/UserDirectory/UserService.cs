using AutoMapper;
using backend.DTOs.UserDirectory;
using backend.Models;
using backend.Repository.UserDirectory;
using Microsoft.EntityFrameworkCore;

namespace backend.Services.UserDirectory
{
    public class UserService : IUserService
    {
        private readonly IUserRepository _repository;
        private readonly IMapper _mapper;
        private readonly AppDbContext _context;
        private readonly string _baseUrl;

        public UserService(IUserRepository repository, IMapper mapper, AppDbContext context, IConfiguration configuration)
        {
            _repository = repository;
            _mapper = mapper;
            _context = context;
            _baseUrl = configuration.GetValue<string>("Backend:BaseUrl") ?? "";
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

        //public async Task<List<UserDTO>> GetBlockedUsersAsync(int blockerId)
        //{
        //    var blockedUsers = await _repository.GetBlockedUsersAsync(blockerId);
        //    return _mapper.Map<List<UserDTO>>(blockedUsers);
        //}

        //public async Task BlockUserAsync(int blockerId, int blockedId)
        //{
        //    if (blockerId == blockedId)
        //        throw new ArgumentException("Ne možete blokirati sebe.");

        //    await _repository.BlockUserAsync(blockerId, blockedId);
        //}

        //public async Task UnblockUserAsync(int blockerId, int blockedId)
        //{
        //    await _repository.UnblockUserAsync(blockerId, blockedId);
        //}

        public async Task<List<RecommendedUserDto>> GetRecommendedUsersAsync(int userId)
        {
            var currentUser = await _repository.GetByIdAsync(userId);
            if (currentUser == null)
                return new List<RecommendedUserDto>();

            var candidates = await _repository.GetRecommendedCandidatesAsync(userId);
            if (!candidates.Any())
                return new List<RecommendedUserDto>();

            var result = new List<RecommendedUserDto>();

            foreach (var candidate in candidates)
            {
                var dto = _mapper.Map<RecommendedUserDto>(candidate);
                dto.MatchScore = CalculateMatchScore(candidate, currentUser);

                if (!string.IsNullOrEmpty(dto.ProfileImage) && !dto.ProfileImage.StartsWith("http"))
                {
                    dto.ProfileImage = _baseUrl + dto.ProfileImage;
                }

                result.Add(dto);
            }

            return result
                .OrderByDescending(r => r.MatchScore)
                .ToList();
        }

        public async Task<List<RecommendedUserDto>> GetFilteredRecommendedUsersAsync(int userId, RecommendedUserFilterDto filters)
        {
            var currentUser = await _repository.GetByIdAsync(userId);
            if (currentUser == null)
                return new List<RecommendedUserDto>();

            var users = await _repository
                .GetFilteredRecommendedUsersAsync(userId, filters);

            var result = users.Select(u =>
            {
                var dto = _mapper.Map<RecommendedUserDto>(u);
                dto.MatchScore = CalculateMatchScore(u, currentUser);

                if (!string.IsNullOrEmpty(dto.ProfileImage) && !dto.ProfileImage.StartsWith("http"))
                {
                    dto.ProfileImage = _baseUrl + dto.ProfileImage;
                }

                return dto;
            });

            return result
                .OrderByDescending(r => r.MatchScore)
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
            return await _repository.UnblockUserAsync(userId, blockedUserId);
        }


        public async Task<bool> BlockUserAsync(int userId, int blockedUserId)
        {
            return await _repository.BlockUserAsync(userId, blockedUserId);
        }
    }
}