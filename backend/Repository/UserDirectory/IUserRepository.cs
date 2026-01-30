using backend.Models;
using backend.DTOs.UserDirectory;

namespace backend.Repository.UserDirectory
{
    public interface IUserRepository
    {
        Task<List<User>> GetAllAsync();
        Task<User?> GetByIdAsync(int id);
        Task<User> AddAsync(User user);
        Task<User> UpdateAsync(User user);
        Task<bool> DeleteAsync(int id);
        Task<List<User>> GetRecommendedCandidatesAsync(int currentUserId);
        Task<List<User>> GetFilteredUsersAsync(int currentUserId, RecommendedUserFilterDto filters);
        Task<List<User>> GetBlockedUsersAsync(int userId);
        Task<List<User>> GetBlockerUsersAsync(int userId);
        Task<List<User>> GetBlockedWithBannedUsersAsync(int userId);
        Task<List<User>> GetBlockerWithBannedUsersAsync(int userId);
        Task<bool> UnblockUserAsync(int userId, int blockedUserId);
        Task<bool> BlockUserAsync(int userId, int blockedUserId);
        Task<bool> UpdateUserLocationAsync(int userId, double latitude, double longitude);
        Task<List<User>> GetUsersInRadiusAsync(int currentUserId, double latitude, double longitude, double radiusKm, RecommendedUserFilterDto? filters);
        Task<List<User>> SearchUsersByNameAsync(int currentUserId, string query, RecommendedUserFilterDto? filters = null);
        //Task<List<User>> SearchUsersByNameAsync(int currentUserId, string query);
        Task<HashSet<int>> GetBlockedUserIdsAsync(int userId);
        Task<HashSet<int>> GetBlockerUserIdsAsync(int userId);
        Task<bool> CheckIfBlockedAsync(int userId1, int userId2);
        Task<bool> IsUserBannedAsync(int userId);
       
    }
}