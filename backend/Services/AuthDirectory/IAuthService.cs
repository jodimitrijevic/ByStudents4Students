using backend.DTOs.UserDirectory;
using backend.Models;

namespace backend.Services.AuthDirectory
{
    public interface IAuthService
    {
        Task<User?> RegisterAsync(UserCreateDTO request);

        Task<string?> LoginAsync(UserCreateDTO request);


    }
}
