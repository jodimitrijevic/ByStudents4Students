using backend.DTOs.UserDirectory;
using backend.Services.UserDirectory;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

[Authorize]
[ApiController]
[Route("api/[controller]")]
public class BlockedUserController : ControllerBase
{
    private readonly IUserService _userService;

    public BlockedUserController(IUserService userService)
    {
        _userService = userService;
    }

    [HttpGet("list/{blockerId}")]
    [ProducesResponseType(StatusCodes.Status200OK)]
    public async Task<ActionResult<List<string>>> GetBlockedUsers(int blockerId)
    {
        //int blockerId = GetUserIdFromToken();
       // var blockedUsers = await _userService.GetBlockedUsersAsync(blockerId);
        return Ok(new List<string> { });
    }

    [HttpDelete("unblock/{blockerId}/{blockedId}")]
    [ProducesResponseType(StatusCodes.Status204NoContent)]
    public async Task<IActionResult> UnblockUser(int blockerId, int blockedId)
    {
        //int blockerId = GetUserIdFromToken();
       // await _userService.UnblockUserAsync(blockerId, blockedId);
        return NoContent();
    }

    [HttpPost("block/{blockerId}/{blockedId}")]
    [ProducesResponseType(StatusCodes.Status204NoContent)]
    public async Task<IActionResult> BlockUser(int blockerId, int blockedId)
    {
        try
        {
            //await _userService.BlockUserAsync(blockerId, blockedId);
            return NoContent();
        }
        catch (ArgumentException ex)
        {
            return BadRequest(ex.Message);
        }
    }
}