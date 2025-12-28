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
        //Task<List<UserDTO>> GetBlockedUsersAsync(int blockerId);
        //Task BlockUserAsync(int blockerId, int blockedId);
        //Task UnblockUserAsync(int blockerId, int blockedId);
    }
}