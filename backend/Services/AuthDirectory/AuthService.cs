using AutoMapper;
using backend.DTOs.TokenDirectory;
using backend.DTOs.UserDirectory;
using backend.Models;
using backend.Services.EmailDirectory;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Storage.ValueConversion.Internal;
using Microsoft.IdentityModel.Tokens;
using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Security.Cryptography;
using System.Text;

namespace backend.Services.AuthDirectory
{
    public class AuthService(IEmailService emailService ,AppDbContext context, IConfiguration configuration, IMapper _mapper) : IAuthService
    {
        public async Task<TokenResponseDto?> LoginAsync(UserLoginDTO request)
        {

            if (string.IsNullOrWhiteSpace(request.Email))
            {
                return new TokenResponseDto { Status = "INVALID_USER" };
            }
            var normalizedEmail = request.Email.Trim().ToLower();

            var user = await context.Users.FirstOrDefaultAsync(u => u.Email == normalizedEmail);

            if (user is null)
            {
                return new TokenResponseDto { Status = "INVALID_USER" };
            }
            if(user.PasswordHash is null)
            {
                return new TokenResponseDto { Status = "INVALID_USER" };
            }
            if (user.IsBanned)
            {
                return new TokenResponseDto { Status = "USER_BANNED" };
            }
            if (new PasswordHasher<User>().VerifyHashedPassword(user, user.PasswordHash!, request.PasswordHash) == PasswordVerificationResult.Failed)
            {
                return new TokenResponseDto { Status = "INVALID_USER" };
            }

            var response = await CreateTokenResponse(user);

            return response;
        }

        public async Task<TokenResponseDto> CreateTokenResponse(User? user)
        {
            return new TokenResponseDto
            {
                Status = "USER_SUCCESS",
                AccessToken = CreateToken(user),
                RefreshToken = await GenerateAndSaveRefreshTokenAsync(user),
                UserId = user.Id
            };
        }

        public async Task<TokenResponseDto?> RefreshTokenAsync(RefreshTokenRequestDto request)
        {
            var user = await ValidateRefreshTokenAsync(request.UserId, request.RefreshToken);
            if(user is null)
            {
                var actualUser = await context.Users.FindAsync(request.UserId);
                if (actualUser != null)
                {
                    actualUser.RefreshToken = null;
                    actualUser.RefreshTokenExpiryTime = null;
                    actualUser.FcmToken = null; 
                    await context.SaveChangesAsync();
                }
                return null;
            }

            return await CreateTokenResponse(user);
        }

        private async Task<User?> ValidateRefreshTokenAsync(int userId, string refreshToken)
        {
            var user = await context.Users.FindAsync(userId);
            if (user is null || user.RefreshToken != refreshToken || user.RefreshTokenExpiryTime
                <= DateTime.UtcNow)
            {
                return null;
            }

            return user;
        }

        private bool IsStrong(string input)
        {
            if (string.IsNullOrWhiteSpace(input))
                return false;

            bool hasUpper = input.Any(char.IsUpper);
            bool hasLower = input.Any(char.IsLower);
            bool hasDigit = input.Any(char.IsDigit);
            bool hasSpecial = input.Any(c => !char.IsLetterOrDigit(c));

            return hasUpper && hasLower && hasDigit && hasSpecial;
        }


        public async Task<UserRegisterDTO?> RegisterAsync(UserLoginDTO request)
        {

            var user = await context.Users.FirstOrDefaultAsync(u => u.Email == request.Email);
            if (user is null || user.Activated == false || user.PasswordHash != null)
            {
                return null;
            }

            if (!IsStrong(request.PasswordHash))
            {
                return null;
            }

            var hashedPassword = new PasswordHasher<User>()
                .HashPassword(user, request.PasswordHash);

            user.Email = request.Email;
            user.PasswordHash = hashedPassword;

            var domainName = request.Email.Split('@')[1].ToLower();

            var domain = await context.Domains
                .Include(d => d.Faculty)
                .ThenInclude(f => f.University)
                .FirstOrDefaultAsync(d => d.Name.ToLower() == domainName);

            if (domain == null)
                return null;

            user.FacultyId = domain.FacultyId;
            user.UniversityId = domain.Faculty.University.Id;

            
            await context.SaveChangesAsync();

            //var tokenResponse = await CreateTokenResponse(user);

            var userDto = new UserRegisterDTO
            {
                Id = user.Id,
                FacultyId =(int)user.FacultyId,
                UniversityId = (int)user.UniversityId,
                Email = user.Email,
                //AccessToken = tokenResponse.AccessToken,
                //RefreshToken = tokenResponse.RefreshToken
            };

            return userDto;
        }

        public string CreateToken(User user)
        {
            var claims = new List<Claim>
            {
                new Claim(ClaimTypes.NameIdentifier, user.Id.ToString()),
                new Claim(ClaimTypes.Name, user.Email)
            };

            var key = new SymmetricSecurityKey(
                Encoding.UTF8.GetBytes(configuration.GetValue<string>("AppSettings:Token")!)
            );

            var creds = new SigningCredentials(key, SecurityAlgorithms.HmacSha512);

           
            var tokenDescriptor = new JwtSecurityToken(
                issuer: configuration.GetValue<string>("AppSettings:Issuer"),
                audience: configuration.GetValue<string>("AppSettings:Audience"),
                claims: claims,
                //expires: DateTime.UtcNow.AddDays(1),
                expires: DateTime.UtcNow.AddMinutes(1),
                signingCredentials: creds
                );

            return new JwtSecurityTokenHandler().WriteToken(tokenDescriptor);
        }

        private  string GenerateRefreshToken ()
        {
            var randomNumber = new byte[32];
            using var rng = RandomNumberGenerator.Create();
            rng.GetBytes(randomNumber);
            return Convert.ToBase64String(randomNumber);
        }

        private async Task <string> GenerateAndSaveRefreshTokenAsync(User user)
        {
            var refreshToken = GenerateRefreshToken();
            user.RefreshToken = refreshToken;

            user.RefreshTokenExpiryTime = DateTime.UtcNow.AddMinutes(5);
            await context.SaveChangesAsync();
            return refreshToken;
        }

        public async Task<string> CheckAndSaveEmailAsync(string email)
        {
            if (string.IsNullOrWhiteSpace(email))
                return "INVALID_FORMAT";
            
            email = email.Trim().ToLower();

            var emailParts = email.Split('@');
            if (emailParts.Length != 2)
                return "INVALID_FORMAT";

            var domainName = emailParts[1].ToLower();

            var domainExists = await context.Domains.AnyAsync(d => d.Name.ToLower() == domainName);
            if (!domainExists)
                return "DOMAIN_NOT_SUPPORTED";

            var userExists = await context.Users.FirstOrDefaultAsync(u => u.Email == email);
            if (userExists is not null && userExists.IsBanned)
                return "USER_IS_BANNED";
            if (userExists is not null && userExists.Activated)
                return "USER_ALREADY_EXISTS";

            if (userExists is null)
            {
                var user = new User
                {
                    Email = email,
                    Activated = false
                };

                context.Users.Add(user);
                await context.SaveChangesAsync();
            }
            var activationToken = GenerateActivationToken(email);
            try
            {
                await emailService.SendActivationEmailAsync(email, activationToken);
                return "SUCCESS";
            }
            catch (Exception ex)
            {
               // user.Activated = false;
                await context.SaveChangesAsync();
                return "EMAIL_SEND_FAILED";
            }

        }

        private string GenerateActivationToken(string email)
        {
            var claims = new List<Claim>
            {
                new Claim(ClaimTypes.Email, email),
                new Claim("purpose", "activation")
            };

            var key = new SymmetricSecurityKey(
                Encoding.UTF8.GetBytes(configuration.GetValue<string>("AppSettings:Token")!)
            );

            var creds = new SigningCredentials(key, SecurityAlgorithms.HmacSha512);

            var tokenDescriptor = new JwtSecurityToken(
                claims: claims,
                expires: DateTime.UtcNow.AddMinutes(10),
                signingCredentials: creds
            );

            return new JwtSecurityTokenHandler().WriteToken(tokenDescriptor);
        }


        public async Task<bool> ValidateAndActivateUserAsync(string token)
        {
            if (!ValidateActivationToken(token, out var email))
                return false;

            var user = await context.Users.FirstOrDefaultAsync(u => u.Email == email);
            if (user is null || user.Activated)
                return false;

            user.Activated = true;
            await context.SaveChangesAsync();

            return true;
        }


        private bool ValidateActivationToken(string token, out string? email)
        {
            email = null;

            var tokenHandler = new JwtSecurityTokenHandler();
            var key = Encoding.UTF8.GetBytes(configuration.GetValue<string>("AppSettings:Token")!);

            try
            {
                var principal = tokenHandler.ValidateToken(
                    token,
                    new TokenValidationParameters
                    {
                        ValidateIssuer = false,
                        ValidateAudience = false,
                        ValidateIssuerSigningKey = true,
                        IssuerSigningKey = new SymmetricSecurityKey(key),
                        ValidateLifetime = true,
                        ClockSkew = TimeSpan.Zero
                    },
                    out _
                );

                var claimsList = principal.Claims.ToList();
                foreach (var c in claimsList)
                {
                    Console.WriteLine($"Type: {c.Type}, Value: {c.Value}");
                }

                var purpose = principal.Claims.FirstOrDefault(c => c.Type == "purpose")?.Value;
                if (purpose != "activation")
                    return false;

                email = principal.Claims.FirstOrDefault(c => c.Type == ClaimTypes.Email)?.Value;
                return !string.IsNullOrEmpty(email);
            }
            catch
            {
                return false;
            }
        }

        public async Task<string?> CheckUserAsync(string email)
        {
            var user = await context.Users.FirstOrDefaultAsync(u => u.Email == email);

            if (user == null)
                return "NOT_FOUND";

            
            if (!user.Activated)
                return "NOT_ACTIVATED";

            
            if (user.PasswordHash != null)
            {
               
                if (!string.IsNullOrEmpty(user.FirstName)) 
                {
                    return "ALREADY_EXISTS";
                }

               
                return "GO_TO_CREATE_ACCOUNT";
            }

            
            return "GO_TO_PASSWORD";
        }

        public async Task<UserStatusResponse?> CheckUserWithInfoAsync(string email)
        {
            
            if (string.IsNullOrWhiteSpace(email))
            {
                
                return new UserStatusResponse { Status = "NOT_FOUND" };
                
            }

            var normalizedEmail = email.Trim().ToLower();

            var user = await context.Users.FirstOrDefaultAsync(u => u.Email == normalizedEmail);

            if (user == null)
                return new UserStatusResponse { Status = "NOT_FOUND" };

            if (!user.Activated)
                return new UserStatusResponse { Status = "NOT_ACTIVATED" };
            if(user.IsBanned)
                return new UserStatusResponse { Status = "USER_IS_BANNED" };


            var response = new UserStatusResponse
            {
                UserId = user.Id,
                FacultyId = user.FacultyId,
                UniversityId = user.UniversityId 
            };

           
            if (string.IsNullOrEmpty(user.PasswordHash))
            {
                response.Status = "GO_TO_PASSWORD";
                return response;
            }

            
            if (string.IsNullOrEmpty(user.FirstName))
            {
                
                response.Status = "GO_TO_CREATE_ACCOUNT";
                return response;
            }

            
            response.Status = "ALREADY_EXISTS";
            return response;
        }

        public async Task<bool> LogoutAsync(int userId)
        {
            var user = await context.Users.FindAsync(userId);

            if (user == null)
                return false;

            user.RefreshToken = null;
            user.RefreshTokenExpiryTime = null;
            user.FcmToken = null;

            context.Users.Update(user);
            return await context.SaveChangesAsync() > 0;
        }
    }
}
