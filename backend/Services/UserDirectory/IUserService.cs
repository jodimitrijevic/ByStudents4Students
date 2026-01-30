using backend.DTOs.UserDirectory;

namespace backend.Services.UserDirectory
{
    public interface IUserService
    {
        Task<List<UserDTO>> GetAllAsync();
        Task<UserDTO?> GetByIdAsync(int id);
        Task<UserDTO> CreateAsync(UserCreateDTO dto);
        Task<UserDTO?> UpdateAsync(int id, UserUpdateDTO dto);
        Task<bool> DeleteAsync(int id);
        Task<List<RecommendedUserDto>> GetRecommendedUsersAsync(int userId);
        Task<List<RecommendedUserDto>> GetFilteredRecommendedUsersAsync(int userId,RecommendedUserFilterDto filters);
        Task<List<BlockedUserDTO>> GetBlockedUsersAsync(int userId);
        Task<List<BlockedUserDTO>> GetBlockerUsersAsync(int userId);
        Task<bool> UnblockUserAsync(int userId, int blockedUserId);
        Task<bool> BlockUserAsync(int userId, int blockedUserId);
        Task<List<NearbyUserDTO>> GetNearbyUsersAsync(int userId, NearbyUsersRequestDTO request);
        Task<bool> UpdateUserLocationAsync(int userId, double latitude, double longitude);
        Task<RecommendedUsersResponseDto> GetRankedPartnersAsync(int currentUserId, int activityTypeId, int? interestId, string gender, int meetingId);
        Task UpdateActivityStatusAsync(int userId, UserStatusUpdateDto dto);
        Task<List<RecommendedUserDto>> SearchUsersByNameAsync(int currentUserId, string query, RecommendedUserFilterDto? filters = null);
       // Task<List<RecommendedUserDto>> SearchUsersByNameAsync(int currentUserId, string query);

        Task<UserWithToken?> CreateProfile(int id, UserUpdateDTO dto);
        Task<bool> CheckIfBanned(int userId);
    }
}