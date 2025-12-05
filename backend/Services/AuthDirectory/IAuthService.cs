using backend.DTOs.TokenDirectory;
using backend.DTOs.UserDirectory;
using backend.Models;

namespace backend.Services.AuthDirectory
{
    public interface IAuthService
    {
        Task<User?> RegisterAsync(UserCreateDTO request);

        Task<TokenResponseDto?> LoginAsync(UserLoginDTO request);

        Task<TokenResponseDto?> RefreshTokenAsync(RefreshTokenRequestDto request);
        Task<bool> CheckAndSaveEmailAsync(string email);
        public Task<bool> ValidateAndActivateUserAsync(string token);

    }
}
