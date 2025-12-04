using backend.DTOs.TokenDirectory;
using backend.DTOs.UserDirectory;
using backend.Models;

namespace backend.Services.AuthDirectory
{
    public interface IAuthService
    {
        Task<User?> RegisterAsync(UserCreateDTO request);

        Task<TokenResponseDto?> LoginAsync(UserCreateDTO request);

        Task<TokenResponseDto?> RefreshTokenAsync(RefreshTokenRequestDto request);
    }
}
