using backend.DTOs.TokenDirectory;
using backend.DTOs.UserDirectory;
using backend.Models;
using backend.Services.AuthDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Identity;
using Microsoft.AspNetCore.Mvc;
using Microsoft.IdentityModel.Tokens;
using System.IdentityModel.Tokens.Jwt;
using System.Reflection.Metadata;
using System.Security.Claims;
using System.Text;

namespace backend.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class AuthController(IAuthService authService) : ControllerBase
    {

        [HttpPost("register-email")]
        public async Task<ActionResult> RegisterEmail([FromBody]string request)
        {
            var isValid = await authService.CheckAndSaveEmailAsync(request);
            if (!isValid)
                return BadRequest("Invalid email or domain.");

            return Ok("Activation email sent.");
        }

        [HttpPost("register")]
        public async Task<ActionResult<UserRegisterDTO>> Register (UserLoginDTO request)
        {
            var user = await authService.RegisterAsync(request);
            if(user is null)
            {
                return BadRequest("Email already exist or the password is weak!");
            }
            return Ok(user);
        }

        [HttpPost("login")]
        public async Task<ActionResult<TokenResponseDto>> Login (UserLoginDTO request)
        {
            var result = await authService.LoginAsync(request);
            if(result is null)
            {
                return BadRequest("Invalid username or password");
            }

            return Ok(result);
        }

        [HttpPost("refresh-token")]
        public async Task<ActionResult<TokenResponseDto>> RefreshToken(RefreshTokenRequestDto request)
        {
            var result = await authService.RefreshTokenAsync(request);
            if(result is null || result.AccessToken is null || result.RefreshToken is null)
            {
                return Unauthorized("Invalid refresh token");
            }
            return Ok(result);
        }
        [Authorize]
        [HttpGet]
        public IActionResult AuthenticatedEndPoint()
        {
            return Ok("You are authenticated!");
        }

        [HttpGet("activate")]
        public async Task<ActionResult> ActivateUser([FromQuery] string token)
        {
            var success = await authService.ValidateAndActivateUserAsync(token);
            if (!success)
                return BadRequest();

            return Content(
                "<html><script>window.close();</script></html>",
                "text/html"
            );
        }

        [HttpGet("check")]
        public async Task<ActionResult> CheckUser(string email)
        {
            var success = await authService.CheckUserAsync(email);
            if (!success)
                return BadRequest("Expired token or email already exists.");

            return Ok("User checked successfully.");
        }

    }
}
