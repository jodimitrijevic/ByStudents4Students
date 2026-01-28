using backend.DTOs;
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
        public async Task<ActionResult<MessageResponse>> RegisterEmail([FromBody]StringRequest email)
        {
            var isValid = await authService.CheckAndSaveEmailAsync(email.Email);
            if (!isValid)
                return BadRequest( new MessageResponse { Message = "Uneti mejl mora biti akademski." } );

            return Ok(new MessageResponse { Message = "Poslat je mejl sa aktivacionim linkom." } );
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
        public async Task<ActionResult> CheckUser([FromQuery] string email)
        {
            var errorMessage = await authService.CheckUserAsync(email);

            if (errorMessage != null)
            {
                
                return BadRequest(new MessageResponse { Message = errorMessage });
            }

           
            return Ok(new MessageResponse { Message = "Uspešno ste aktivirali email." });
        }

        [Authorize]
        [HttpPost("logout/{userId}")]
        public async Task<ActionResult> Logout(int userId)
        {
            var result = await authService.LogoutAsync(userId);

            if (!result)
            {
                return BadRequest(new MessageResponse { Message = "Greška pri odjavi ili korisnik ne postoji." });
            }

            return Ok(new MessageResponse { Message = "Uspešna odjava. Tokeni su obrisani." });
        }

    }
}
