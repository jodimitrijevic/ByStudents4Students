using backend.DTOs.TokenDirectory;
using backend.DTOs.UserDirectory;
using backend.Models;

namespace backend.Services.AuthDirectory
{
    public interface IAuthService
    {
        Task<UserRegisterDTO?> RegisterAsync(UserLoginDTO request);

        Task<TokenResponseDto?> LoginAsync(UserLoginDTO request);

        Task<TokenResponseDto?> RefreshTokenAsync(RefreshTokenRequestDto request);
        Task<string> CheckAndSaveEmailAsync(string email);
        Task<bool> ValidateAndActivateUserAsync(string token);
        Task<string?> CheckUserAsync(string email);
        Task<bool> LogoutAsync(int userId);
        Task<UserStatusResponse?> CheckUserWithInfoAsync(string email);
        Task<TokenResponseDto> CreateTokenResponse(User user);

    }
}
