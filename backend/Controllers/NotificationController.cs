using backend.DTOs.NotificationDirectory;
using backend.Services.NotificationDirectory;
using FirebaseAdmin.Messaging;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace backend.Controllers
{
    [Authorize]
    [ApiController]
    [Route("api/[controller]")]
    public class NotificationController : ControllerBase
    {
        private readonly INotificationService _notificationService;
        public NotificationController(INotificationService service)
        {
            _notificationService = service;
        }
        [HttpPost("send-test")]
        public async Task<IActionResult> SendNotification()
        {
            
            var mojToken = "dDohh8yTQmicWuQI67kt25:APA91bHnZWkS1j6K5CdgE2WWAODMP9GNWZWZrcl5agJwLpERxVjx7-UcLhQAH0VlkjDJglQE2DbO17FUZbdgjVz7ReOf-hbEE2QtwpLlNqHqNOPNolT75xQ";

            var message = new Message()
            {
                Token = mojToken,
                Notification = new Notification()
                {
                    Title = "Zdravo!",
                    Body = "Ovo je prva notifikacija sa .NET 8 backenda!"
                },
                
                Android = new AndroidConfig()
                {
                    Priority = Priority.High,
                    Notification = new AndroidNotification()
                    {
                        ChannelId = "notifikacije_id" 
                    }
                }
            };

            try
            {
                string response = await FirebaseMessaging.DefaultInstance.SendAsync(message);
                return Ok(new { Success = true, Response = response });
            }
            catch (Exception ex)
            {
                return BadRequest(new { Success = false, Error = ex.Message });
            }
        }
        [HttpPost("token")]
        public async Task<IActionResult> UpdateToken([FromBody] FcmTokenRequest request)
        {
            await _notificationService.UpdateUserFcmToken(request);
            return Ok();
        }

        [HttpPost("invite")]
        public async Task<IActionResult> InviteToMeeting([FromBody] MeetingInvitationDto invitation)
        {
            await _notificationService.SendMeetingInvitation(invitation);
            return Ok(new { message = "Notifikacija procesuirana" });
        }
        [HttpDelete("{id}")]
        public async Task<IActionResult> Delete(int id)
        {
            var result = await _notificationService.RemoveNotification(id);
            if (!result) return BadRequest("Nije moguće obrisati notifikaciju.");

            return Ok(new { message = "Notifikacija obrisana" });
        }

        [HttpGet("by-user")]
        public async Task<IActionResult> GetByUserId()
        {
            try
            {
                var notifications = await _notificationService.GetByUserId();
                return Ok(notifications);
            }
            catch (Exception ex)
            {
                return StatusCode(500, "Internal server error: " + ex.Message);
            }
        }
        
        [HttpDelete("request/{meetingId}/{receiverId}")]
        public async Task<IActionResult> DeleteRequestNotification(int meetingId, int receiverId)
        {
            var result = await _notificationService.RemoveRequestNotification(meetingId, receiverId);

            if (!result) return BadRequest("Greška pri brisanju notifikacije.");
            return Ok(new { message = "Notifikacija obrisana." });
        }
    }
}
