using backend.DTOs;
using backend.DTOs.TokenDirectory;
using backend.DTOs.UserDirectory;
using backend.Models;
using backend.Services.AuthDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Identity;
using Microsoft.AspNetCore.Mvc;
using Microsoft.IdentityModel.Tokens;
using Org.BouncyCastle.Asn1.Ocsp;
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
            var result = await authService.CheckAndSaveEmailAsync(email.Email);
            return result switch
            {
                "SUCCESS" => Ok(new MessageResponse { Message = "Poslat je email sa aktivacionim linkom." }),
                "INVALID_FORMAT" => BadRequest(new MessageResponse { Message = "Format email-a nije ispravan." }),
                "DOMAIN_NOT_SUPPORTED" => BadRequest(new MessageResponse { Message = "Uneti email mora biti akademski (podržani fakultet)." }),
                "USER_IS_BANNED" => BadRequest(new MessageResponse { Message = "Vaš nalog je banovan." }),
                "USER_ALREADY_EXISTS" => BadRequest(new MessageResponse { Message = "Korisnik sa ovim email-om već postoji i aktiviran je." }),
                "EMAIL_SEND_FAILED" => StatusCode(500, new MessageResponse { Message = "Greška pri slanju email-a. Pokušajte kasnije." }),
                _ => BadRequest(new MessageResponse { Message = "Došlo je do nepoznate greške." })
            };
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
            return result.Status switch
            {
                "USER_SUCCESS" => Ok(result),
                "INVALID_USER" => BadRequest(new MessageResponse { Message = "Pogrešan email ili lozinka." }),
                "USER_BANNED" => BadRequest(new MessageResponse { Message = "Vaš nalog je banovan." }),
                _ => BadRequest(new MessageResponse { Message = "Došlo je do nepoznate greške." })
            };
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
            var status = await authService.CheckUserAsync(email);

            return status switch
            {
                "NOT_FOUND" => BadRequest(new MessageResponse
                {
                    Message = "Morate prvo da pošaljete aktivacioni link."
                }),
                "NOT_ACTIVATED" => BadRequest(new MessageResponse
                {
                    Message = "Morate da aktivirate nalog putem linka iz email-a."
                }),
                "ALREADY_EXISTS" => BadRequest(new MessageResponse
                {
                    Message = "Ovaj korisnik već postoji."
                }),

                "GO_TO_PASSWORD" => Ok(new MessageResponse { Message = "GO_TO_PASSWORD" }),
                "GO_TO_CREATE_ACCOUNT" => Ok(new MessageResponse { Message = "GO_TO_CREATE_ACCOUNT" }),

                _ => BadRequest(new MessageResponse { Message = "Došlo je do neočekivane greške." })
            };
        }

        [HttpGet("check-with-status")]
        public async Task<ActionResult<UserStatusResponse>> CheckUserWithStatus([FromQuery] string email)
        {
            Console.WriteLine("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
            var result = await authService.CheckUserWithInfoAsync(email.Trim().ToLower());

            return result.Status switch
            {
                "NOT_FOUND" => BadRequest(new { message = "Morate prvo poslati aktivacioni link." }),
                "NOT_ACTIVATED" => BadRequest(new { message = "Nalog nije aktiviran. Proverite email." }),
                "ALREADY_EXISTS" => BadRequest(new { message = "Korisnik već postoji." }),
                "USER_IS_BANNED" => BadRequest(new MessageResponse { Message = "Vaš nalog je banovan." }),


                "GO_TO_PASSWORD" => Ok(result),
                "GO_TO_CREATE_ACCOUNT" => Ok(result),

                _ => StatusCode(500, "Neočekivana greška na serveru.")
            };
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
