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
        Task<List<User>> GetFilteredRecommendedUsersAsync(int currentUserId,RecommendedUserFilterDto filters);
        //Task<List<User>> GetBlockedUsersAsync(int blockerId);
        //Task BlockUserAsync(int blockerId, int blockedId);
        //Task UnblockUserAsync(int blockerId, int blockedId);
    }
}